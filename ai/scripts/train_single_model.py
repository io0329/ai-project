import os
import sys
import json
import glob
import numpy as np
import tensorflow as tf
from datetime import datetime
import matplotlib.pyplot as plt
from sklearn.model_selection import train_test_split
from sklearn.metrics import f1_score
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import GRU, Dense, Dropout, GaussianNoise, Conv1D, MaxPooling1D
from tensorflow.keras.optimizers import Adam
from tensorflow.keras.callbacks import EarlyStopping, ModelCheckpoint, ReduceLROnPlateau

# --- 1. 경로 설정 ---
# 이 스크립트 파일의 위치를 기준으로 프로젝트 전체 경로를 동적으로 설정합니다.
try:
    BASE_DIR = os.path.dirname(os.path.abspath(__file__))
    # `scripts/training` 폴더 기준 상위 두 단계 -> 프로젝트 루트
    PROJECT_ROOT = os.path.abspath(os.path.join(BASE_DIR, '..', '..'))
except NameError:
    # 대화형 인터프리터 등에서 실행될 경우를 대비
    PROJECT_ROOT = os.path.abspath('.')

DATASET_DIR = os.path.join(PROJECT_ROOT, "npy_datasets")
SAVED_MODELS_DIR = os.path.join(PROJECT_ROOT, "models", "saved_models")
TFLITE_DIR = os.path.join(PROJECT_ROOT, "models", "tflites")
PLOTS_DIR = os.path.join(PROJECT_ROOT, "models", "plots")
MANIFEST_PATH = os.path.join(PROJECT_ROOT, "models", "model_manifest.json")


# --- 2. 모델 생성 함수들 ---
def create_cnn_gru_model(input_shape, num_conditions):
    """표준 CNN+GRU 모델"""
    model = Sequential([
        GaussianNoise(0.02, input_shape=input_shape),
        Conv1D(32, kernel_size=3, activation='relu'),
        MaxPooling1D(pool_size=2),
        Dropout(0.2),
        GRU(32),
        Dropout(0.3),
        Dense(16, activation='relu'),
        Dense(num_conditions, activation='sigmoid')
    ])
    return model


def create_deeper_gru_model(input_shape, num_conditions):
    """더 깊은 GRU 모델 (복잡한 동작용)"""
    model = Sequential([
        GaussianNoise(0.02, input_shape=input_shape),
        GRU(64, return_sequences=True),
        Dropout(0.3),
        GRU(32),
        Dropout(0.3),
        Dense(32, activation='relu'),
        Dense(num_conditions, activation='sigmoid')
    ])
    return model


# --- 3. 운동별 튜닝 설정 ---
EXERCISE_CONFIGS = {
    'default': {
        'model_builder': create_cnn_gru_model,
        'optimizer': Adam(learning_rate=0.0005),
        'epochs': 200,
        'batch_size': 32
    },
    '스쿼트': {
        'model_builder': create_deeper_gru_model,
        'optimizer': Adam(learning_rate=0.0005),
        'epochs': 200,
        'batch_size': 32
    },
}


# --- 4. 모델 명세서(Manifest) 업데이트 함수 ---
def update_manifest(exercise_name, version, metrics, paths):
    """훈련 결과를 model_manifest.json 파일에 기록합니다."""
    if os.path.exists(MANIFEST_PATH):
        with open(MANIFEST_PATH, 'r', encoding='utf-8') as f:
            manifest = json.load(f)
    else:
        manifest = {}

    new_model_info = {
        "version": version,
        "accuracy": round(metrics['accuracy'] * 100, 2),
        "loss": round(metrics['loss'], 4),
        "f1_score": round(metrics['f1_score'], 4),
        "trained_at": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        "is_active": False,
        "file_path": paths['h5'].replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/'),
        "tflite_path": paths['tflite'].replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/'),
        "plot_path": paths['plot'].replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/')
    }

    if exercise_name not in manifest:
        manifest[exercise_name] = []
    manifest[exercise_name].append(new_model_info)

    with open(MANIFEST_PATH, 'w', encoding='utf-8') as f:
        json.dump(manifest, f, indent=2, ensure_ascii=False)


# --- 5. 메인 훈련 함수 ---
def train_model(exercise_name):
    """API 호출을 통해 지정된 운동 모델 하나를 훈련하는 함수"""
    try:
        config = EXERCISE_CONFIGS.get(exercise_name, EXERCISE_CONFIGS['default'])

        # 1. 데이터 로드
        x_path = os.path.join(DATASET_DIR, f"{exercise_name}_X.npy")
        y_path = os.path.join(DATASET_DIR, f"{exercise_name}_Y.npy")
        if not os.path.exists(x_path) or not os.path.exists(y_path):
            raise FileNotFoundError(f"'{exercise_name}'에 대한 데이터셋(.npy)을 찾을 수 없습니다.")

        X_data = np.load(x_path)
        y_data = np.load(y_path)
        X_data = X_data.reshape(X_data.shape[0], X_data.shape[1], -1)

        # 2. 데이터 분할 (8:1:1)
        X_train, X_temp, y_train, y_temp = train_test_split(X_data, y_data, test_size=0.2, random_state=42)
        X_val, X_test, y_val, y_test = train_test_split(X_temp, y_temp, test_size=0.5, random_state=42)

        # 3. 버전 관리 및 파일 경로 설정
        os.makedirs(SAVED_MODELS_DIR, exist_ok=True)
        os.makedirs(TFLITE_DIR, exist_ok=True)
        os.makedirs(PLOTS_DIR, exist_ok=True)

        existing_models = glob.glob(os.path.join(SAVED_MODELS_DIR, f"{exercise_name}_v*.h5"))
        new_version = len(existing_models) + 1

        h5_path = os.path.join(SAVED_MODELS_DIR, f"{exercise_name}_v{new_version}.h5")
        tflite_path = os.path.join(TFLITE_DIR, f"{exercise_name}_v{new_version}.tflite")
        plot_path = os.path.join(PLOTS_DIR, f"{exercise_name}_v{new_version}_history.png")

        # 4. 모델 생성 및 컴파일
        model = config['model_builder'](input_shape=X_train.shape[1:], num_conditions=y_train.shape[1])
        model.compile(optimizer=config['optimizer'], loss='binary_crossentropy', metrics=['binary_accuracy'])

        callbacks = [
            EarlyStopping(monitor='val_loss', patience=20, verbose=0, restore_best_weights=True),
            ModelCheckpoint(h5_path, monitor='val_loss', save_best_only=True, verbose=0),
            ReduceLROnPlateau(monitor='val_loss', factor=0.2, patience=5, verbose=0)
        ]

        # 5. 모델 훈련
        history = model.fit(
            X_train, y_train,
            epochs=config['epochs'],
            batch_size=config['batch_size'],
            validation_data=(X_val, y_val),
            callbacks=callbacks,
            verbose=0
        )

        # 6. 성능 평가
        test_loss, test_accuracy = model.evaluate(X_test, y_test, verbose=0)
        y_pred_probs = model.predict(X_test, verbose=0)
        y_pred = (y_pred_probs > 0.5).astype(int)
        test_f1 = f1_score(y_test, y_pred, average='macro', zero_division=0)

        # 7. TFLite 변환
        converter = tf.lite.TFLiteConverter.from_keras_model(model)
        converter.optimizations = [tf.lite.Optimize.DEFAULT]
        tflite_model = converter.convert()
        with open(tflite_path, 'wb') as f:
            f.write(tflite_model)

        # 8. 훈련 과정 그래프 저장
        try:
            plt.rc('font', family='Malgun Gothic')
        except:
            pass
        plt.figure(figsize=(12, 5))
        plt.suptitle(f"'{exercise_name}' v{new_version} Training History")
        plt.subplot(1, 2, 1);
        plt.plot(history.history['binary_accuracy'], label='Train Accuracy');
        plt.plot(history.history['val_binary_accuracy'], label='Validation Accuracy');
        plt.title('Accuracy');
        plt.xlabel('Epoch');
        plt.ylabel('Accuracy');
        plt.legend();
        plt.grid(True)
        plt.subplot(1, 2, 2);
        plt.plot(history.history['loss'], label='Train Loss');
        plt.plot(history.history['val_loss'], label='Validation Loss');
        plt.title('Loss');
        plt.xlabel('Epoch');
        plt.ylabel('Loss');
        plt.legend();
        plt.grid(True)
        plt.savefig(plot_path);
        plt.close()

        # 9. 명세서(Manifest) 업데이트
        metrics = {'accuracy': test_accuracy, 'loss': test_loss, 'f1_score': test_f1}
        paths = {'h5': h5_path, 'tflite': tflite_path, 'plot': plot_path}
        update_manifest(exercise_name, new_version, metrics, paths)

        # 10. 백엔드에 전달할 최종 결과 print
        result = {
            "status": "success", "exercise": exercise_name, "version": new_version,
            "accuracy": round(test_accuracy * 100, 2), "f1_score": round(test_f1, 4),
            "model_path": h5_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/')
        }
        print(json.dumps(result, ensure_ascii=False))

    except Exception as e:
        result = {"status": "error", "message": str(e)}
        print(json.dumps(result, ensure_ascii=False))
        sys.exit(1)


# --- 6. 스크립트 실행 부분 ---
if __name__ == '__main__':
    if len(sys.argv) != 2:
        error_msg = {"status": "error", "message": "운동 이름을 인자로 전달해야 합니다."}
        print(json.dumps(error_msg, ensure_ascii=False))
        sys.exit(1)

    target_exercise = sys.argv[1]
    train_model(target_exercise)