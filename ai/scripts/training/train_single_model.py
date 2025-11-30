import os

os.environ['TF_CPP_MIN_LOG_LEVEL'] = '2'
import sys
import json
import numpy as np
import tensorflow as tf
import matplotlib.pyplot as plt
import seaborn as sns
from datetime import datetime
from sklearn.model_selection import train_test_split
from sklearn.metrics import f1_score, precision_score, recall_score, multilabel_confusion_matrix
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import GRU, Dense, Dropout, GaussianNoise, Conv1D, MaxPooling1D
from tensorflow.keras.optimizers import Adam
from tensorflow.keras.callbacks import EarlyStopping, ModelCheckpoint
from tensorflow.keras.losses import BinaryCrossentropy  # [수정] 라벨 스무딩을 위해 추가

# --- 1. 경로 설정 ---
try:
    BASE_DIR = os.path.dirname(os.path.abspath(__file__))
    PROJECT_ROOT = os.path.abspath(os.path.join(BASE_DIR, '..', '..', '..'))
except NameError:
    PROJECT_ROOT = os.path.abspath(os.path.join('.', '..'))

DATASET_DIR = os.path.join(PROJECT_ROOT, "ai", "data", "processed")
SAVED_MODELS_DIR = os.path.join(PROJECT_ROOT, "ai", "models", "saved_models")
TFLITE_DIR = os.path.join(PROJECT_ROOT, "ai", "models", "tflites")
PLOTS_DIR = os.path.join(PROJECT_ROOT, "ai", "models", "plots")
RESULTS_DIR = os.path.join(PROJECT_ROOT, "ai", "models", "results")


# --- 2. 모델 생성 (경량화 및 규제 강화) ---
def create_cnn_gru_model(input_shape, num_conditions):
    model = Sequential([
        # [수정] 입력 데이터 노이즈 증가 (0.02 -> 0.05) : 보간된 데이터의 일반화 성능 향상
        GaussianNoise(0.05, input_shape=input_shape),

        # [수정] 필터 수 감소 (64 -> 32) : 데이터가 단순하므로 복잡도 낮춤
        Conv1D(32, kernel_size=3, activation='relu', padding='same'),
        Conv1D(32, kernel_size=3, activation='relu', padding='same'),
        MaxPooling1D(pool_size=2),

        # [수정] Dropout 비율 상향 (0.2 -> 0.3) : 과적합 방지
        Dropout(0.3),

        # [수정] GRU 유닛 수 감소 (64 -> 32)
        GRU(32, return_sequences=True),
        Dropout(0.3),

        # [수정] GRU 유닛 수 감소 (32 -> 16)
        GRU(16),
        Dropout(0.3),

        Dense(16, activation='relu'),
        # 출력층
        Dense(num_conditions, activation='sigmoid')
    ])
    return model


EXERCISE_CONFIGS = {
    'default': {
        'model_builder': create_cnn_gru_model,
        'optimizer': Adam(learning_rate=0.0005),
        'epochs': 200,
        'batch_size': 16  # [수정] 데이터가 적으므로 배치를 줄여 가중치 업데이트 빈도 증가
    }
}


# --- 3. 메인 훈련 함수 ---
def train_model(exercise_name, job_id):
    try:
        config = EXERCISE_CONFIGS.get(exercise_name, EXERCISE_CONFIGS['default'])

        x_path = os.path.join(DATASET_DIR, f"{exercise_name}_X.npy")
        y_path = os.path.join(DATASET_DIR, f"{exercise_name}_Y.npy")

        if not os.path.exists(x_path):
            raise FileNotFoundError(f"'{exercise_name}' 데이터셋(.npy)을 찾을 수 없습니다. 경로: {x_path}")

        X_data = np.load(x_path)
        y_data = np.load(y_path)
        X_data = X_data.reshape(X_data.shape[0], X_data.shape[1], -1)

        X_train, X_temp, y_train, y_temp = train_test_split(X_data, y_data, test_size=0.2, random_state=42)
        X_val, X_test, y_val, y_test = train_test_split(X_temp, y_temp, test_size=0.5, random_state=42)

        # 폴더 생성
        os.makedirs(SAVED_MODELS_DIR, exist_ok=True)
        os.makedirs(TFLITE_DIR, exist_ok=True)
        os.makedirs(PLOTS_DIR, exist_ok=True)
        os.makedirs(RESULTS_DIR, exist_ok=True)

        base_filename = f"{exercise_name}_{job_id}"
        h5_path = os.path.join(SAVED_MODELS_DIR, f"{base_filename}.keras")
        tflite_path = os.path.join(TFLITE_DIR, f"{base_filename}.tflite")
        history_plot_path = os.path.join(PLOTS_DIR, f"{base_filename}_history.png")
        confusion_plot_path = os.path.join(PLOTS_DIR, f"{base_filename}_confusion.png")
        result_file_path = os.path.join(RESULTS_DIR, f"{base_filename}_result.json")

        # -------------------------------------------------------------------
        # 🔥 [핵심 수정 1] Label Smoothing 적용
        # 0.0과 1.0 대신 0.1, 0.9 타겟을 사용하여 모델의 과도한 확신(1.00) 방지
        # -------------------------------------------------------------------
        loss_fn = BinaryCrossentropy(label_smoothing=0.1)

        model = config['model_builder'](input_shape=X_train.shape[1:], num_conditions=y_train.shape[1])
        model.compile(optimizer=config['optimizer'], loss=loss_fn, metrics=['binary_accuracy'])

        callbacks = [
            EarlyStopping(monitor='val_loss', patience=20, restore_best_weights=True),
            ModelCheckpoint(h5_path, monitor='val_loss', save_best_only=True)
        ]

        # -------------------------------------------------------------------
        # 🔥 [핵심 수정 2] 자동 가중치 클리핑 (Weight Clipping)
        # 데이터가 불균형하더라도 가중치가 폭주(20배 등)하지 않도록 3배로 제한
        # -------------------------------------------------------------------

        # 1. 각 조건별 불량(1) 개수 카운트
        fail_counts = np.sum(y_train, axis=0)
        total_samples = len(y_train)

        # 2. 비율 계산
        col_weights = total_samples / (fail_counts + 1e-5)

        # 🔴 [중요] 최대 가중치를 3.0으로 제한 (기존 20.0 -> 3.0)
        # 이 조치가 "무조건 불량(1.00)"이라고 판단하는 현상을 막아줍니다.
        col_weights = np.clip(col_weights, 1.0, 3.0)

        # 3. 샘플별 가중치 적용
        sample_weights = np.ones(len(y_train))
        for i, row in enumerate(y_train):
            if np.any(row == 1):
                failed_indices = np.where(row == 1)[0]
                # 해당 샘플의 실패 조건 중 가장 높은 가중치 적용
                sample_weights[i] = np.max(col_weights[failed_indices])

        # (디버깅용) 계산된 가중치 출력
        # print(f"⚖️ 안정화된 조건별 가중치: {col_weights}")

        history = model.fit(
            X_train, y_train,
            epochs=config['epochs'],
            batch_size=config['batch_size'],
            validation_data=(X_val, y_val),
            callbacks=callbacks,
            verbose=0,
            sample_weight=sample_weights  # 계산된 가중치 적용
        )

        # 평가
        test_loss, test_accuracy = model.evaluate(X_test, y_test, verbose=0)
        y_pred_prob = model.predict(X_test, verbose=0)
        y_pred = (y_pred_prob > 0.5).astype(int)

        test_f1 = f1_score(y_test, y_pred, average='macro', zero_division=0)
        test_precision = precision_score(y_test, y_pred, average='macro', zero_division=0)
        test_recall = recall_score(y_test, y_pred, average='macro', zero_division=0)

        # TFLite 변환
        converter = tf.lite.TFLiteConverter.from_keras_model(model)
        converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS, tf.lite.OpsSet.SELECT_TF_OPS]
        converter.optimizations = [tf.lite.Optimize.DEFAULT]
        with open(tflite_path, 'wb') as f:
            f.write(converter.convert())

        # 시각화 (한글 폰트 예외처리 포함)
        try:
            plt.rc('font', family='Malgun Gothic')
            plt.rc('axes', unicode_minus=False)
        except:
            pass

        plt.figure(figsize=(12, 5))
        plt.suptitle(f"'{exercise_name}' Training History")
        plt.subplot(1, 2, 1)
        plt.plot(history.history['binary_accuracy'])
        plt.plot(history.history['val_binary_accuracy'])
        plt.title('Accuracy')
        plt.subplot(1, 2, 2)
        plt.plot(history.history['loss'])
        plt.plot(history.history['val_loss'])
        plt.title('Loss')
        plt.savefig(history_plot_path)
        plt.close()

        num_conditions = y_test.shape[1]
        mcm = multilabel_confusion_matrix(y_test, y_pred)
        cols = 3
        rows = (num_conditions + cols - 1) // cols
        plt.figure(figsize=(5 * cols, 4 * rows))
        plt.suptitle(f"'{exercise_name}' Confusion Matrix")
        for i in range(num_conditions):
            plt.subplot(rows, cols, i + 1)
            sns.heatmap(mcm[i], annot=True, fmt='d', cmap='Blues', cbar=False, xticklabels=['Pass', 'Fail'],
                        yticklabels=['True Pass', 'True Fail'])
            plt.title(f"Condition {i + 1}")
        plt.tight_layout()
        plt.savefig(confusion_plot_path)
        plt.close()

        # 결과 저장
        legacy_result = {
            "status": "success",
            "metrics": {"accuracy": test_accuracy, "loss": test_loss, "f1_score": test_f1},
            "paths": {
                "h5": h5_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/'),
                "tflite": tflite_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/'),
                "plot": history_plot_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/')
            }
        }

        detailed_result = legacy_result.copy()
        detailed_result['metrics'].update({"precision": round(test_precision, 4), "recall": round(test_recall, 4)})
        detailed_result['paths']['plot_confusion'] = confusion_plot_path.replace(PROJECT_ROOT, '').replace('\\',
                                                                                                           '/').lstrip(
            '/')
        detailed_result['created_at'] = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

        with open(result_file_path, 'w', encoding='utf-8') as f:
            json.dump(detailed_result, f, indent=4, ensure_ascii=False)

        print(json.dumps(legacy_result, ensure_ascii=False))

    except Exception as e:
        print(json.dumps({"status": "error", "message": str(e)}, ensure_ascii=False))
        # 에러 발생 시 파일로도 기록
        if 'result_file_path' in locals():
            with open(result_file_path.replace('.json', '_error.json'), 'w', encoding='utf-8') as f:
                json.dump({"status": "error", "message": str(e)}, f, indent=4, ensure_ascii=False)
        sys.exit(1)


if __name__ == '__main__':
    if len(sys.argv) < 3: sys.exit(1)
    train_model(sys.argv[1], sys.argv[2])