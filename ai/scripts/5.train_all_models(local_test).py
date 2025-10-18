import os
import glob
import numpy as np
import tensorflow as tf
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import GRU, Dense, Dropout, GaussianNoise, Conv1D, MaxPooling1D
from tensorflow.keras.optimizers import Adam
from sklearn.model_selection import train_test_split
from tensorflow.keras.callbacks import EarlyStopping, ModelCheckpoint, ReduceLROnPlateau
import matplotlib.pyplot as plt
from datetime import datetime  # <--- 추가된 부분: 날짜와 시간 기록을 위해 임포트

# --- 1. 설정 ---
DATASET_DIRECTORY = "../data/processed/"
MODELS_DIRECTORY = "../models/saved_models/"
LOG_FILE = "training_log.txt"  # <--- 추가된 부분: 훈련 결과를 저장할 로그 파일 이름


# --- 2. 모델 생성 함수들 ---
# (기존 코드와 동일)
def create_cnn_gru_model(input_shape, num_conditions):
    """표준 CNN+GRU 모델 (대부분의 운동에 적합)"""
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
    """더 깊은 GRU 모델 (런지처럼 복잡한 동작에 시도해볼 수 있음)"""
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


# --- 3. 운동별 튜닝을 위한 설정 ---
# (기존 코드와 동일)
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


# --- 4. 메인 로직 ---
def interactive_training(dataset_folder, models_folder):
    os.makedirs(models_folder, exist_ok=True)

    try:
        plt.rc('font', family='Malgun Gothic')
        plt.rc('axes', unicode_minus=False)
    except Exception as e:
        print(f"경고: 한글 폰트('맑은 고딕')를 찾을 수 없습니다. 그래프의 한글이 깨질 수 있습니다. 에러: {e}")

    while True:
        x_files = glob.glob(os.path.join(dataset_folder, '*_X.npy'))
        if not x_files:
            print(f"오류: '{dataset_folder}' 폴더에 학습할 데이터셋이 없습니다.")
            return

        available_exercises = sorted([os.path.basename(f).replace('_X.npy', '') for f in x_files])

        print("\n" + "=" * 50)
        print("훈련할 모델의 번호를 입력하세요. (0 또는 q 입력 시 종료)")
        for i, name in enumerate(available_exercises, 1):
            print(f"  {i}. {name}")
        print("=" * 50)

        choice = input("번호 선택 > ")
        if choice.lower() in ['0', 'q']:
            print("프로그램을 종료합니다.")
            break

        try:
            choice_idx = int(choice) - 1
            if not 0 <= choice_idx < len(available_exercises):
                raise ValueError

            exercise_name = available_exercises[choice_idx]

            print("\n" + "=" * 50)
            print(f"🚀 '{exercise_name}' 모델 훈련 시작...")

            config = EXERCISE_CONFIGS.get(exercise_name, EXERCISE_CONFIGS['default'])

            x_path = os.path.join(dataset_folder, f"{exercise_name}_X.npy")
            y_path = os.path.join(dataset_folder, f"{exercise_name}_Y.npy")
            X_data = np.load(x_path)
            y_data = np.load(y_path)
            X_data = X_data.reshape(X_data.shape[0], X_data.shape[1], -1)

            X_train, X_temp, y_train, y_temp = train_test_split(
                X_data, y_data, test_size=0.2, random_state=42
            )
            X_val, X_test, y_val, y_test = train_test_split(
                X_temp, y_temp, test_size=0.5, random_state=42
            )
            print("\n데이터를 훈련(80%)/검증(10%)/테스트(10%)로 분할 완료.")
            print(f"  - 훈련 데이터 수: {len(X_train)}개")
            print(f"  - 검증 데이터 수: {len(X_val)}개")
            print(f"  - 테스트 데이터 수: {len(X_test)}개")

            model = config['model_builder'](input_shape=X_train.shape[1:], num_conditions=y_train.shape[1])
            model.compile(optimizer=config['optimizer'], loss='binary_crossentropy', metrics=['binary_accuracy'])
            model.summary()

            model_save_path = os.path.join(models_folder, f"{exercise_name}_model.h5")
            callbacks = [
                EarlyStopping(monitor='val_loss', patience=20, verbose=1, restore_best_weights=True),
                ModelCheckpoint(model_save_path, monitor='val_loss', save_best_only=True, verbose=0),
                ReduceLROnPlateau(monitor='val_loss', factor=0.2, patience=5, min_lr=0.00001)
            ]

            history = model.fit(
                X_train, y_train,
                epochs=config['epochs'],
                batch_size=config['batch_size'],
                validation_data=(X_val, y_val),
                callbacks=callbacks,
                verbose=2
            )

            print(f"\n✅ '{exercise_name}' 훈련 완료! 최종 성능을 평가합니다.")

            val_loss, val_accuracy = model.evaluate(X_val, y_val, verbose=0)
            print(f"  - 검증(Validation) 데이터 정확도: {val_accuracy * 100:.2f}%")

            test_loss, test_accuracy = model.evaluate(X_test, y_test, verbose=0)
            print(f"  - 테스트(Test) 데이터 정확도: {test_accuracy * 100:.2f}%")

            model.save(model_save_path)
            print(f"  - 가장 성능이 좋았던 모델이 '{model_save_path}'에 저장되었습니다.")

            # --- ▼▼▼▼▼ 결과 기록 로직 (추가된 부분) ▼▼▼▼▼ ---
            try:
                # 현재 시간을 YYYY-MM-DD HH:MM:SS 형식으로 가져오기
                now = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

                # 로그 파일에 기록할 메시지 형식 만들기
                log_message = (
                    f"========================================\n"
                    f"훈련 날짜/시간: {now}\n"
                    f"운동 이름: {exercise_name}\n"
                    f"검증 정확도: {val_accuracy * 100:.2f}%\n"
                    f"테스트 정확도: {test_accuracy * 100:.2f}%\n"
                    f"========================================\n\n"
                )

                # 파일을 이어쓰기('a') 모드로 열고, 인코딩은 'utf-8'로 설정 (한글 깨짐 방지)
                with open(LOG_FILE, 'a', encoding='utf-8') as f:
                    f.write(log_message)

                print(f"  - 훈련 결과가 '{LOG_FILE}'에 성공적으로 기록되었습니다.")

            except Exception as e:
                print(f"  - ❗️ 로그 파일 작성 중 오류 발생: {e}")
            # --- ▲▲▲▲▲ 결과 기록 로직 (추가된 부분) ▲▲▲▲▲ ---

            plt.figure(figsize=(12, 5))
            plt.suptitle(f"'{exercise_name}' Model Training History")
            plt.subplot(1, 2, 1)
            plt.plot(history.history['binary_accuracy'], label='훈련 정확도')
            plt.plot(history.history['val_binary_accuracy'], label='검증 정확도')
            plt.title('정확도(Accuracy)')
            plt.xlabel('Epoch');
            plt.ylabel('Accuracy');
            plt.legend();
            plt.grid(True)

            plt.subplot(1, 2, 2)
            plt.plot(history.history['loss'], label='훈련 손실')
            plt.plot(history.history['val_loss'], label='검증 손실')
            plt.title('손실(Loss)')
            plt.xlabel('Epoch');
            plt.ylabel('Loss');
            plt.legend();
            plt.grid(True)

            plt.show()

        except (ValueError, IndexError):
            print("잘못된 번호입니다. 다시 입력해주세요.")
        except FileNotFoundError:
            print(f"오류: '{y_path}' 또는 '{x_path}' 파일을 찾을 수 없습니다.")
        except Exception as e:
            print(f"훈련 중 오류가 발생했습니다: {e}")


if __name__ == '__main__':
    interactive_training(DATASET_DIRECTORY, MODELS_DIRECTORY)