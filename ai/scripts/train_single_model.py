import os
import sys
import json
import glob
import numpy as np
import tensorflow as tf
from datetime import datetime
from sklearn.model_selection import train_test_split
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import GRU, Dense, Dropout, GaussianNoise, Conv1D, MaxPooling1D
from tensorflow.keras.optimizers import Adam
from tensorflow.keras.callbacks import EarlyStopping, ModelCheckpoint, ReduceLROnPlateau

# --- 1. 설정 ---
# 이 스크립트가 실행되는 위치를 기준으로 상대 경로 설정
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_ROOT = os.path.abspath(os.path.join(BASE_DIR, '..'))  # scripts 폴더의 상위 폴더

DATASET_DIR = os.path.join(PROJECT_ROOT, "npy_datasets")
MODELS_DIR = os.path.join(PROJECT_ROOT, "models", "saved_models")
MANIFEST_PATH = os.path.join(PROJECT_ROOT, "models", "model_manifest.json")


# --- 2. 모델 생성 함수들 ---
# (train_all_models.py 와 동일)
def create_cnn_gru_model(input_shape, num_conditions):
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
# (train_all_models.py 와 동일)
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
def update_manifest(exercise_name, version, accuracy, model_path):
    """훈련 결과를 model_manifest.json 파일에 기록합니다."""
    if os.path.exists(MANIFEST_PATH):
        with open(MANIFEST_PATH, 'r', encoding='utf-8') as f:
            manifest = json.load(f)
    else:
        manifest = {}

    new_model_info = {
        "version": version,
        "file_path": model_path.replace('\\', '/'),  # 경로 구분자를 '/'로 통일
        "accuracy": round(accuracy * 100, 2),
        "trained_at": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        "is_active": False
    }

    if exercise_name not in manifest:
        manifest[exercise_name] = []
    manifest[exercise_name].append(new_model_info)

    with open(MANIFEST_PATH, 'w', encoding='utf-8') as f:
        json.dump(manifest, f, indent=2, ensure_ascii=False)
    print(f"✅ '{MANIFEST_PATH}'에 새 모델 정보 기록 완료.")


# --- 5. 메인 훈련 함수 ---
def train_model(exercise_name):
    """API 호출을 통해 지정된 운동 모델 하나를 훈련하는 함수"""
    try:
        config = EXERCISE_CONFIGS.get(exercise_name, EXERCISE_CONFIGS['default'])

        # 1. 데이터 로드
        x_path = os.path.join(DATASET_DIR, f"{exercise_name}_X.npy")
        y_path = os.path.join(DATASET_DIR, f"{exercise_name}_Y.npy")
        X_data = np.load(x_path)
        y_data = np.load(y_path)
        X_data = X_data.reshape(X_data.shape[0], X_data.shape[1], -1)

        # 2. 데이터 분할
        X_train, X_temp, y_train, y_temp = train_test_split(X_data, y_data, test_size=0.2, random_state=42)
        X_val, X_test, y_val, y_test = train_test_split(X_temp, y_temp, test_size=0.5, random_state=42)

        # 3. 버전 관리 및 모델 저장 경로 설정
        os.makedirs(MODELS_DIR, exist_ok=True)
        existing_models = glob.glob(os.path.join(MODELS_DIR, f"{exercise_name}_v*.h5"))
        new_version = len(existing_models) + 1
        model_save_path = os.path.join(MODELS_DIR, f"{exercise_name}_v{new_version}.h5")

        # 4. 모델 생성 및 컴파일
        model = config['model_builder'](input_shape=X_train.shape[1:], num_conditions=y_train.shape[1])
        model.compile(optimizer=config['optimizer'], loss='binary_crossentropy', metrics=['binary_accuracy'])

        callbacks = [
            EarlyStopping(monitor='val_loss', patience=20, restore_best_weights=True),
            ModelCheckpoint(model_save_path, monitor='val_loss', save_best_only=True),
            ReduceLROnPlateau(monitor='val_loss', factor=0.2, patience=5)
        ]

        # 5. 모델 훈련
        model.fit(
            X_train, y_train,
            epochs=config['epochs'],
            batch_size=config['batch_size'],
            validation_data=(X_val, y_val),
            callbacks=callbacks,
            verbose=0  # API로 실행될 때는 터미널 출력을 최소화
        )

        # 6. 성능 평가 및 모델 저장
        test_loss, test_accuracy = model.evaluate(X_test, y_test, verbose=0)

        # 7. 명세서 업데이트
        update_manifest(exercise_name, new_version, test_accuracy, model_save_path)

        # 8. 백엔드에 전달할 최종 결과 print (JSON 형식)
        result = {
            "status": "success",
            "exercise": exercise_name,
            "version": new_version,
            "accuracy": round(test_accuracy * 100, 2),
            "model_path": model_save_path.replace('\\', '/')
        }
        print(json.dumps(result, ensure_ascii=False))

    except Exception as e:
        # 오류 발생 시 백엔드에 에러 메시지 전달
        result = {"status": "error", "message": str(e)}
        print(json.dumps(result, ensure_ascii=False))
        sys.exit(1)


if __name__ == '__main__':
    # 명령줄에서 인자를 받음 (예: python train_single_model.py 스쿼트)
    if len(sys.argv) != 2:
        error_msg = {"status": "error", "message": "운동 이름을 인자로 전달해야 합니다."}
        print(json.dumps(error_msg, ensure_ascii=False))
        sys.exit(1)

    target_exercise = sys.argv[1]
    train_model(target_exercise)