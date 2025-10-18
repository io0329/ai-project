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

# --- 1. 경로 설정 (서버 스크립트와 동일하게 동적 설정) ---
try:
    BASE_DIR = os.path.dirname(os.path.abspath(__file__))
    PROJECT_ROOT = os.path.abspath(os.path.join(BASE_DIR, '..', '..'))
except NameError:
    PROJECT_ROOT = os.path.abspath('.')

DATASET_DIR = os.path.join(PROJECT_ROOT, "data" , "processed")
SAVED_MODELS_DIR = os.path.join(PROJECT_ROOT, "models", "saved_models")
TFLITE_DIR = os.path.join(PROJECT_ROOT, "models", "tflites")
PLOTS_DIR = os.path.join(PROJECT_ROOT, "models", "plots")
MANIFEST_PATH = os.path.join(PROJECT_ROOT, "models", "model_manifest.json")


# --- 2. 모델 생성 및 튜닝 설정 (기존과 동일) ---
def create_cnn_gru_model(input_shape, num_conditions):
    model = Sequential([
        GaussianNoise(0.02, input_shape=input_shape), Conv1D(32, kernel_size=3, activation='relu'),
        MaxPooling1D(pool_size=2), Dropout(0.2), GRU(32), Dropout(0.3),
        Dense(16, activation='relu'), Dense(num_conditions, activation='sigmoid')
    ])
    return model


EXERCISE_CONFIGS = {
    'default': {'model_builder': create_cnn_gru_model, 'optimizer': Adam(learning_rate=0.0005), 'epochs': 200,
                'batch_size': 32}
}


# --- 3. 모델 명세서(Manifest) 업데이트 함수 (서버 스크립트와 동일) ---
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


# --- 4. 메인 로직 (수정됨) ---
def interactive_training(dataset_folder):
    os.makedirs(SAVED_MODELS_DIR, exist_ok=True)
    os.makedirs(TFLITE_DIR, exist_ok=True)
    os.makedirs(PLOTS_DIR, exist_ok=True)

    try:
        plt.rc('font', family='Malgun Gothic')
    except:
        print("경고: '맑은 고딕' 폰트를 찾을 수 없습니다. 그래프의 한글이 깨질 수 있습니다.")

    while True:
        # (기존 운동 선택 로직과 동일)
        x_files = glob.glob(os.path.join(dataset_folder, '*_X.npy'))
        available_exercises = sorted([os.path.basename(f).replace('_X.npy', '') for f in x_files])
        print("\n" + "=" * 50 + "\n훈련할 모델의 번호를 입력하세요. (0 또는 q 입력 시 종료)")
        for i, name in enumerate(available_exercises, 1): print(f"  {i}. {name}")
        choice = input("번호 선택 > ")
        if choice.lower() in ['0', 'q']: break

        try:
            exercise_name = available_exercises[int(choice) - 1]
            print(f"\n🚀 '{exercise_name}' 모델 훈련 시작...")

            # (데이터 로드 및 분할 로직은 기존과 동일)
            X_data = np.load(os.path.join(dataset_folder, f"{exercise_name}_X.npy"))
            y_data = np.load(os.path.join(dataset_folder, f"{exercise_name}_Y.npy"))
            X_data = X_data.reshape(X_data.shape[0], X_data.shape[1], -1)
            X_train, X_temp, y_train, y_temp = train_test_split(X_data, y_data, test_size=0.2, random_state=42)
            X_val, X_test, y_val, y_test = train_test_split(X_temp, y_temp, test_size=0.5, random_state=42)

            # --- ▼▼▼ 버전 관리 및 파일 경로 설정 (서버 스크립트와 동일) ▼▼▼ ---
            existing_models = glob.glob(os.path.join(SAVED_MODELS_DIR, f"{exercise_name}_v*.h5"))
            new_version = len(existing_models) + 1
            h5_path = os.path.join(SAVED_MODELS_DIR, f"{exercise_name}_v{new_version}.h5")
            tflite_path = os.path.join(TFLITE_DIR, f"{exercise_name}_v{new_version}.tflite")
            plot_path = os.path.join(PLOTS_DIR, f"{exercise_name}_v{new_version}_history.png")

            # (모델 생성, 컴파일, 콜백, 훈련 로직은 기존과 동일)
            config = EXERCISE_CONFIGS.get(exercise_name, EXERCISE_CONFIGS['default'])
            model = config['model_builder'](input_shape=X_train.shape[1:], num_conditions=y_train.shape[1])
            model.compile(optimizer=config['optimizer'], loss='binary_crossentropy', metrics=['binary_accuracy'])
            callbacks = [EarlyStopping(patience=20, restore_best_weights=True),
                         ModelCheckpoint(h5_path, save_best_only=True)]
            history = model.fit(X_train, y_train, epochs=config['epochs'], batch_size=config['batch_size'],
                                validation_data=(X_val, y_val), callbacks=callbacks, verbose=2)

            # --- ▼▼▼ 평가, 변환, 저장 로직 (서버 스크립트와 동일) ▼▼▼ ---
            print("\n✅ 훈련 완료! 최종 성능을 평가하고 결과물을 저장합니다.")

            # 1. 성능 평가 (F1-Score 추가)
            test_loss, test_accuracy = model.evaluate(X_test, y_test, verbose=0)
            y_pred = (model.predict(X_test, verbose=0) > 0.5).astype(int)
            test_f1 = f1_score(y_test, y_pred, average='macro', zero_division=0)
            print(f"  - 테스트 정확도: {test_accuracy * 100:.2f}%")
            print(f"  - 테스트 F1-Score: {test_f1:.4f}")

            # 2. TFLite 변환
            converter = tf.lite.TFLiteConverter.from_keras_model(model)
            converter.optimizations = [tf.lite.Optimize.DEFAULT]
            with open(tflite_path, 'wb') as f:
                f.write(converter.convert())
            print(f"  - TFLite 모델 저장 완료: {tflite_path}")

            # 3. 그래프 파일로 저장하고 화면에도 보여주기
            plt.figure(figsize=(12, 5));
            plt.suptitle(f"'{exercise_name}' v{new_version} Training History")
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
            plt.savefig(plot_path)
            print(f"  - 그래프 이미지 저장 완료: {plot_path}")
            plt.show()  # 로컬 테스트이므로 화면에 그래프를 직접 보여줌

            # 4. 명세서(Manifest) 업데이트
            metrics = {'accuracy': test_accuracy, 'loss': test_loss, 'f1_score': test_f1}
            paths = {'h5': h5_path, 'tflite': tflite_path, 'plot': plot_path}
            update_manifest(exercise_name, new_version, metrics, paths)
            print(f"  - '{MANIFEST_PATH}'에 훈련 결과 기록 완료.")

        except Exception as e:
            print(f"\n❗️ 훈련 중 오류 발생: {e}")


if __name__ == '__main__':
    interactive_training(DATASET_DIR)