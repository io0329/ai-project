import os
import sys
import json
import glob
import numpy as np
import tensorflow as tf
import matplotlib.pyplot as plt
import seaborn as sns
from sklearn.model_selection import train_test_split
from sklearn.metrics import classification_report, multilabel_confusion_matrix, accuracy_score, hamming_loss


# ==============================================================================
# 🛠️ [Smart System Patch] 똑똑한 호환성 패치
# 설명: 일반 레이어에서는 호환되지 않는 설정을 '삭제'하지만,
#       InputLayer에서는 설정을 '변환'하여 전달합니다.
# ==============================================================================

# 1. 일반 레이어용 패치 (삭제 위주)
def generic_safe_from_config(cls, config):
    config = config.copy()
    # 삭제할 키 목록
    DELETE_KEYS = ['batch_input_shape', 'time_major']
    for key in DELETE_KEYS:
        if key in config:
            config.pop(key)
    return cls(**config)


# 2. InputLayer용 전용 패치 (변환 위주)
def input_safe_from_config(cls, config):
    config = config.copy()
    # Keras 2('batch_input_shape') -> Keras 3('batch_shape')로 이름 변경
    if 'batch_input_shape' in config:
        config['batch_shape'] = config.pop('batch_input_shape')

    # 불필요한 인자는 삭제
    for key in ['sparse', 'ragged']:
        if key in config:
            config.pop(key)
    return cls(**config)


# 3. 패치 적용
# (1) 일반 연산 레이어들
GENERIC_LAYERS = [
    tf.keras.layers.GaussianNoise,
    tf.keras.layers.GRU,
    tf.keras.layers.Conv1D,
    tf.keras.layers.MaxPooling1D,
    tf.keras.layers.Dense,
    tf.keras.layers.Dropout
]

# (2) 입력 레이어
INPUT_LAYER = tf.keras.layers.InputLayer

print("\n" + "=" * 60)
print("🛡️ [Smart Patch] 레이어별 맞춤형 패치를 적용합니다.")

# 일반 레이어 패치 적용
for layer_cls in GENERIC_LAYERS:
    layer_cls.from_config = classmethod(generic_safe_from_config(layer_cls))
    print(f"   - [General] {layer_cls.__name__} 패치 완료")

# InputLayer 패치 적용 (가장 중요!)
INPUT_LAYER.from_config = classmethod(input_safe_from_config(INPUT_LAYER))
print(f"   - [Input] {INPUT_LAYER.__name__} 패치 완료 (Shape 변환 적용)")

print("=" * 60 + "\n")
# ==============================================================================


# --- 설정 ---
DATASET_DIR = "../../ai/data/processed"
SAVED_MODELS_DIR = "../../ai/models/saved_models"
EVAL_RESULT_DIR = "../../ai/models/evaluation_results"
RAW_DATA_DIR = "../../data/features"


def load_condition_names(exercise_name):
    safe_name = exercise_name.replace(' ', '_')
    search_pattern = os.path.join(RAW_DATA_DIR, exercise_name, "*.json")
    files = glob.glob(search_pattern)

    if not files:
        search_pattern = os.path.join(RAW_DATA_DIR, safe_name, "*.json")
        files = glob.glob(search_pattern)

    if not files:
        return None

    try:
        with open(files[0], 'r', encoding='utf-8') as f:
            data = json.load(f)
            conditions = data.get("conditions", [])
            names = [c.get("condition", f"Condition {i + 1}") for i, c in enumerate(conditions)]
            return names
    except Exception:
        return None


def evaluate_exercise_model(exercise_name, job_id):
    tf.keras.backend.clear_session()
    os.makedirs(EVAL_RESULT_DIR, exist_ok=True)

    print(f"🔍 [{exercise_name}] 모델 평가를 시작합니다 (Smart Patch Mode)...")

    # 1. 데이터 로드
    safe_exercise_name = exercise_name.replace(' ', '_')
    x_path = os.path.join(DATASET_DIR, f"{safe_exercise_name}_X.npy")
    y_path = os.path.join(DATASET_DIR, f"{safe_exercise_name}_Y.npy")

    if not os.path.exists(x_path):
        x_path_alt = os.path.join(DATASET_DIR, f"{exercise_name}_X.npy")
        y_path_alt = os.path.join(DATASET_DIR, f"{exercise_name}_Y.npy")
        if os.path.exists(x_path_alt):
            x_path, y_path = x_path_alt, y_path_alt
        else:
            print(f"❌ 데이터 파일을 찾을 수 없습니다: {x_path}")
            return

    X_data = np.load(x_path)
    y_data = np.load(y_path)
    X_data = X_data.reshape(X_data.shape[0], X_data.shape[1], -1)

    # 2. 데이터 분할
    X_train, X_temp, y_train, y_temp = train_test_split(X_data, y_data, test_size=0.2, random_state=42)
    X_val, X_test, y_val, y_test = train_test_split(X_temp, y_temp, test_size=0.5, random_state=42)
    print(f"   - 테스트 데이터셋 크기: {X_test.shape[0]}개")

    # 3. 모델 로드 (패치 적용됨)
    model_filename = f"{exercise_name}_{job_id}.keras"
    model_path = os.path.join(SAVED_MODELS_DIR, model_filename)

    if not os.path.exists(model_path):
        model_filename_safe = f"{safe_exercise_name}_{job_id}.keras"
        model_path_safe = os.path.join(SAVED_MODELS_DIR, model_filename_safe)
        if os.path.exists(model_path_safe):
            model_path = model_path_safe
        else:
            print(f"❌ 모델 파일을 찾을 수 없습니다: {model_path}")
            return

    try:
        model = tf.keras.models.load_model(model_path)
        print("   ✅ 모델 로드 성공!")

    except Exception as e:
        print(f"❌ 모델 로드 실패: {e}")
        return

    # 4. 예측 수행
    try:
        y_pred_prob = model.predict(X_test, verbose=0)
        y_pred = (y_pred_prob > 0.5).astype(int)
    except Exception as e:
        print(f"❌ 예측 실행 중 오류 발생: {e}")
        return

    # 5. 리포트
    condition_names = load_condition_names(exercise_name)
    if condition_names is None or len(condition_names) != y_test.shape[1]:
        condition_names = [f"Condition {i + 1}" for i in range(y_test.shape[1])]

    print("\n📊 [상세 평가 리포트]")
    print("-" * 60)

    acc = accuracy_score(y_test, y_pred)
    h_loss = hamming_loss(y_test, y_pred)

    print(f"👉 완전 일치 정확도 (Exact Match Accuracy): {acc:.4f}")
    print(f"👉 해밍 손실 (Hamming Loss): {h_loss:.4f}")
    print("-" * 60)
    print(classification_report(y_test, y_pred, target_names=condition_names, zero_division=0))

    # 6. 시각화
    try:
        mcm = multilabel_confusion_matrix(y_test, y_pred)
        plt.rc('font', family='Malgun Gothic')
        plt.rc('axes', unicode_minus=False)

        num_conditions = len(condition_names)
        cols = 2
        rows = (num_conditions + 1) // 2

        plt.figure(figsize=(12, 4 * rows))
        plt.suptitle(f"'{exercise_name}' 조건별 성능 평가", fontsize=16)

        for i, (matrix, name) in enumerate(zip(mcm, condition_names)):
            plt.subplot(rows, cols, i + 1)
            sns.heatmap(matrix, annot=True, fmt='d', cmap='Blues', cbar=False,
                        xticklabels=['Pass(0)', 'Fail(1)'],
                        yticklabels=['True Pass', 'True Fail'])
            plt.title(f"조건: {name}")
            plt.ylabel('Actual')
            plt.xlabel('Predicted')

            tn, fp, fn, tp = matrix.ravel()
            if (tp + tn + fp + fn) > 0:
                cond_acc = (tp + tn) / (tp + tn + fp + fn)
                plt.text(0.5, -0.1, f"Acc: {cond_acc:.2f}", ha='center', transform=plt.gca().transAxes, color='red')

        plt.tight_layout()
        save_path = os.path.join(EVAL_RESULT_DIR, f"{safe_exercise_name}_{job_id}_evaluation.png")
        plt.savefig(save_path)
        plt.close()
        print(f"📈 평가 결과 그래프 저장됨: {save_path}")
    except Exception as e:
        print(f"⚠️ 시각화 저장 중 오류 (평가는 완료됨): {e}")
    print("=" * 60)


if __name__ == "__main__":
    if len(sys.argv) < 3:
        ex_name = input("운동 이름을 입력하세요: ").strip()
        j_id = input("Job ID를 입력하세요: ").strip()
        if ex_name and j_id:
            evaluate_exercise_model(ex_name, j_id)
    else:
        evaluate_exercise_model(sys.argv[1], sys.argv[2])