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


# --- 2. 모델 생성 및 튜닝 설정 ---
# (이전 답변의 create_cnn_gru_model, EXERCISE_CONFIGS 등과 동일한 코드)
def create_cnn_gru_model(input_shape, num_conditions):
    model = Sequential([
        GaussianNoise(0.02, input_shape=input_shape), Conv1D(32, kernel_size=3, activation='relu'),
        MaxPooling1D(pool_size=2), Dropout(0.2), GRU(32), Dropout(0.3),
        Dense(16, activation='relu'), Dense(num_conditions, activation='sigmoid')
    ])
    return model


EXERCISE_CONFIGS = {
    'default': {'model_builder': create_cnn_gru_model, 'optimizer': Adam(learning_rate=0.0005), 'epochs': 200,
                'batch_size': 32}}


# --- 3. 메인 훈련 함수 ---
def train_model(exercise_name, job_id):
    try:
        config = EXERCISE_CONFIGS.get(exercise_name, EXERCISE_CONFIGS['default'])

        x_path = os.path.join(DATASET_DIR, f"{exercise_name}_X.npy")
        y_path = os.path.join(DATASET_DIR, f"{exercise_name}_Y.npy")
        if not os.path.exists(x_path):
            raise FileNotFoundError(f"'{exercise_name}' 데이터셋(.npy)을 찾을 수 없습니다.")

        X_data = np.load(x_path);
        y_data = np.load(y_path)
        X_data = X_data.reshape(X_data.shape[0], X_data.shape[1], -1)
        X_train, X_temp, y_train, y_temp = train_test_split(X_data, y_data, test_size=0.2, random_state=42)
        X_val, X_test, y_val, y_test = train_test_split(X_temp, y_temp, test_size=0.5, random_state=42)

        os.makedirs(SAVED_MODELS_DIR, exist_ok=True);
        os.makedirs(TFLITE_DIR, exist_ok=True);
        os.makedirs(PLOTS_DIR, exist_ok=True)

        base_filename = f"{exercise_name}_{job_id}"
        h5_path = os.path.join(SAVED_MODELS_DIR, f"{base_filename}.keras")
        tflite_path = os.path.join(TFLITE_DIR, f"{base_filename}.tflite")
        plot_path = os.path.join(PLOTS_DIR, f"{base_filename}_history.png")

        model = config['model_builder'](input_shape=X_train.shape[1:], num_conditions=y_train.shape[1])
        model.compile(optimizer=config['optimizer'], loss='binary_crossentropy', metrics=['binary_accuracy'])
        callbacks = [EarlyStopping(monitor='val_loss', patience=20, restore_best_weights=True),
                     ModelCheckpoint(h5_path, monitor='val_loss', save_best_only=True)]

        history = model.fit(X_train, y_train, epochs=config['epochs'], batch_size=config['batch_size'],
                            validation_data=(X_val, y_val), callbacks=callbacks, verbose=0)

        test_loss, test_accuracy = model.evaluate(X_test, y_test, verbose=0)
        y_pred = (model.predict(X_test, verbose=0) > 0.5).astype(int)
        test_f1 = f1_score(y_test, y_pred, average='macro', zero_division=0)

        converter = tf.lite.TFLiteConverter.from_keras_model(model)

        # --- ▼▼▼ 오류 해결을 위해 추가된 3줄 ▼▼▼ ---
        converter.target_spec.supported_ops = [
            tf.lite.OpsSet.TFLITE_BUILTINS,  # TFLite 기본 연산자 세트
            tf.lite.OpsSet.SELECT_TF_OPS  # TensorFlow 연산자 세트 (호환성 옵션)
        ]
        # --- ▲▲▲ ---

        converter.optimizations = [tf.lite.Optimize.DEFAULT]
        with open(tflite_path, 'wb') as f:
            f.write(converter.convert())
        try:
            plt.rc('font', family='Malgun Gothic')
            plt.rc('axes', unicode_minus=False)  # 마이너스 기호 깨짐 방지
        except Exception as e:
            # 폰트가 없어도 오류 없이 그냥 넘어감
            print(f"경고: 한글 폰트 설정에 실패했습니다. {e}")

        plt.figure(figsize=(12, 5));
        plt.suptitle(f"'{exercise_name}' Training History (Job: {job_id})")
        plt.subplot(1, 2, 1);
        plt.plot(history.history['binary_accuracy'], label='Train Acc');
        plt.plot(history.history['val_binary_accuracy'], label='Val Acc');
        plt.title('Accuracy');
        plt.legend();
        plt.grid(True)
        plt.subplot(1, 2, 2);
        plt.plot(history.history['loss'], label='Train Loss');
        plt.plot(history.history['val_loss'], label='Val Loss');
        plt.title('Loss');
        plt.legend();
        plt.grid(True)
        plt.savefig(plot_path);
        plt.close()

        result = {
            "status": "success",
            "metrics": {"accuracy": test_accuracy, "loss": test_loss, "f1_score": test_f1},
            "paths": {
                "h5": h5_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/'),
                "tflite": tflite_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/'),
                "plot": plot_path.replace(PROJECT_ROOT, '').replace('\\', '/').lstrip('/')
            }
        }
        print(json.dumps(result, ensure_ascii=False))

    except Exception as e:
        print(json.dumps({"status": "error", "message": str(e)}, ensure_ascii=False))
        sys.exit(1)


if __name__ == '__main__':
    if len(sys.argv) != 3: sys.exit(1)
    train_model(sys.argv[1], sys.argv[2])