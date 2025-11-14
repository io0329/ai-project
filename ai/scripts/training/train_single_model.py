import os

os.environ['TF_CPP_MIN_LOG_LEVEL'] = '2'
import sys
import json
import glob
import numpy as np
import tensorflow as tf
import matplotlib.pyplot as plt
from datetime import datetime
from sklearn.model_selection import train_test_split
from sklearn.metrics import f1_score
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import GRU, Dense, Dropout, GaussianNoise, Conv1D, MaxPooling1D
from tensorflow.keras.optimizers import Adam
from tensorflow.keras.callbacks import EarlyStopping, ModelCheckpoint, ReduceLROnPlateau

# --- 1. 경로 설정 (이전 방식으로 복구) ---
# 스크립트 파일 위치 기준으로 PROJECT_ROOT 계산
try:
    BASE_DIR = os.path.dirname(os.path.abspath(__file__))  #
    PROJECT_ROOT = os.path.abspath(os.path.join(BASE_DIR, '..', '..', '..'))  #
except NameError:  # 스크립트로 직접 실행되지 않을 경우 대비 (예: Jupyter notebook)
    PROJECT_ROOT = os.path.abspath(os.path.join('.', '..'))  #

# PROJECT_ROOT 기준으로 경로 설정
DATASET_DIR = os.path.join(PROJECT_ROOT, "ai", "data", "processed")  #
SAVED_MODELS_DIR = os.path.join(PROJECT_ROOT, "ai", "models", "saved_models")  #
TFLITE_DIR = os.path.join(PROJECT_ROOT, "ai", "models", "tflites")  #
PLOTS_DIR = os.path.join(PROJECT_ROOT, "ai", "models", "plots")  #


# --- 2. 모델 생성 및 튜닝 설정 ---
def create_cnn_gru_model(input_shape, num_conditions):
    model = Sequential([
        GaussianNoise(0.02, input_shape=input_shape),

        # 1. CNN 층을 2개로 늘려 더 디테일하게 특징 추출
        Conv1D(64, kernel_size=3, activation='relu', padding='same'),  # 32 -> 64
        Conv1D(64, kernel_size=3, activation='relu', padding='same'),
        MaxPooling1D(pool_size=2),
        Dropout(0.2),

        # 2. GRU 층을 2개로 쌓음 (Stacked GRU) -> 더 복잡한 시간 흐름 이해
        # return_sequences=True를 해야 다음 GRU 층으로 연결됨
        GRU(64, return_sequences=True),
        Dropout(0.3),
        GRU(32),  # 마지막 GRU
        Dropout(0.3),

        # 3. 분류기 강화
        Dense(32, activation='relu'),  # 16 -> 32
        Dense(num_conditions, activation='sigmoid')
    ])  #
    return model


EXERCISE_CONFIGS = {
    'default': {'model_builder': create_cnn_gru_model, 'optimizer': Adam(learning_rate=0.0005), 'epochs': 200,
                'batch_size': 32}}  #


# --- 3. 메인 훈련 함수 ---
# 인자는 exercise_name, job_id 만 사용 (ai_project_root 인자 제거)
def train_model(exercise_name, job_id):
    try:
        config = EXERCISE_CONFIGS.get(exercise_name, EXERCISE_CONFIGS['default'])  #

        # 복구된 경로 변수 사용
        x_path = os.path.join(DATASET_DIR, f"{exercise_name}_X.npy")  #
        y_path = os.path.join(DATASET_DIR, f"{exercise_name}_Y.npy")  #
        if not os.path.exists(x_path):
            raise FileNotFoundError(f"'{exercise_name}' 데이터셋(.npy)을 찾을 수 없습니다. 경로: {x_path}")  #

        X_data = np.load(x_path)  #
        y_data = np.load(y_path)  #
        X_data = X_data.reshape(X_data.shape[0], X_data.shape[1], -1)  #
        X_train, X_temp, y_train, y_temp = train_test_split(X_data, y_data, test_size=0.2, random_state=42)  #
        X_val, X_test, y_val, y_test = train_test_split(X_temp, y_temp, test_size=0.5, random_state=42)  #

        os.makedirs(SAVED_MODELS_DIR, exist_ok=True)  #
        os.makedirs(TFLITE_DIR, exist_ok=True)  #
        os.makedirs(PLOTS_DIR, exist_ok=True)  #

        base_filename = f"{exercise_name}_{job_id}"  #
        # 복구된 경로 변수 사용
        h5_path = os.path.join(SAVED_MODELS_DIR, f"{base_filename}.keras")  #
        tflite_path = os.path.join(TFLITE_DIR, f"{base_filename}.tflite")  #
        plot_path = os.path.join(PLOTS_DIR, f"{base_filename}_history.png")  #

        model = config['model_builder'](input_shape=X_train.shape[1:], num_conditions=y_train.shape[1])  #
        model.compile(optimizer=config['optimizer'], loss='binary_crossentropy', metrics=['binary_accuracy'])  #
        callbacks = [EarlyStopping(monitor='val_loss', patience=20, restore_best_weights=True),  #
                     ModelCheckpoint(h5_path, monitor='val_loss', save_best_only=True)]  #

        history = model.fit(X_train, y_train, epochs=config['epochs'], batch_size=config['batch_size'],
                            validation_data=(X_val, y_val), callbacks=callbacks, verbose=0)  #

        test_loss, test_accuracy = model.evaluate(X_test, y_test, verbose=0)  #
        y_pred = (model.predict(X_test, verbose=0) > 0.5).astype(int)  #
        test_f1 = f1_score(y_test, y_pred, average='macro', zero_division=0)  #

        converter = tf.lite.TFLiteConverter.from_keras_model(model)  #

        # TFLite 호환성 옵션
        converter.target_spec.supported_ops = [  #
            tf.lite.OpsSet.TFLITE_BUILTINS,  # TFLite 기본 연산자 세트 #
            tf.lite.OpsSet.SELECT_TF_OPS  # TensorFlow 연산자 세트 (호환성 옵션) #
        ]  #

        converter.optimizations = [tf.lite.Optimize.DEFAULT]  #
        with open(tflite_path, 'wb') as f:  #
            f.write(converter.convert())  #

        # Matplotlib 한글 폰트 설정 (오류 시 경고만 출력)
        try:
            plt.rc('font', family='Malgun Gothic')  #
            plt.rc('axes', unicode_minus=False)  # 마이너스 기호 깨짐 방지 #
        except Exception as e:
            print(f"경고: 한글 폰트 설정에 실패했습니다. {e}")  #

        # 그래프 생성 및 저장
        plt.figure(figsize=(12, 5))  #
        plt.suptitle(f"'{exercise_name}' Training History (Job: {job_id})")  #
        plt.subplot(1, 2, 1)  #
        plt.plot(history.history['binary_accuracy'], label='Train Acc')  #
        plt.plot(history.history['val_binary_accuracy'], label='Val Acc')  #
        plt.title('Accuracy')  #
        plt.legend()  #
        plt.grid(True)  #
        plt.subplot(1, 2, 2)  #
        plt.plot(history.history['loss'], label='Train Loss')  #
        plt.plot(history.history['val_loss'], label='Val Loss')  #
        plt.title('Loss')  #
        plt.legend()  #
        plt.grid(True)  #
        plt.savefig(plot_path)  #
        plt.close()  #

        # 결과 JSON 생성 (이전 방식으로 복구) - PROJECT_ROOT 기준 상대 경로 반환
        result = {
            "status": "success",  #
            "metrics": {"accuracy": test_accuracy, "loss": test_loss, "f1_score": test_f1},  #
            "paths": {
                # PROJECT_ROOT 부분을 제거하고 상대 경로 생성
                "h5": h5_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/'),  #
                "tflite": tflite_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/'),  #
                "plot": plot_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/')  #
            }
        }
        print(json.dumps(result, ensure_ascii=False))  #

    except Exception as e:
        # 오류 발생 시 오류 메시지를 JSON으로 출력하고 종료
        print(json.dumps({"status": "error", "message": str(e)}, ensure_ascii=False))  #
        sys.exit(1)  #


if __name__ == '__main__':
    # Java에서 넘겨주는 인자 (운동이름, JobID) + 추가 인자(ai_project_root)를 받음
    # 하지만 train_model 함수는 앞의 2개만 사용
    if len(sys.argv) < 3:  # 최소 3개 (스크립트, 운동이름, JobID)는 있어야 함
        print(json.dumps({"status": "error", "message": f"잘못된 인자 개수: {len(sys.argv)}개가 전달되었습니다. 운동이름과 JobID는 필수입니다."},
                         ensure_ascii=False))  # 메시지 수정
        sys.exit(1)
    # Java가 3번째 인자(ai_project_root)를 넘겨줘도 오류 없이 실행되도록 >= 3 으로 변경 가능
    # if len(sys.argv) < 3: ...

    exercise_name_arg = sys.argv[1]  #
    job_id_arg = sys.argv[2]  #
    # 세 번째 인자(ai_project_root)는 받지만 사용하지 않음
    train_model(exercise_name_arg, job_id_arg)  # (인자 2개만 전달)