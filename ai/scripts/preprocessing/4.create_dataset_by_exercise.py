import os
import json
import glob
import numpy as np
from scipy.interpolate import interp1d
from tqdm import tqdm

# --- 설정 ---
# 1. 분할된 '운동 1회' JSON 파일들이 들어있는 폴더
REPS_JSON_DIRECTORY = "../../data/features/스탠딩_니업"

# 2. 최종 데이터셋(.npy)을 저장할 폴더
OUTPUT_DIRECTORY = "../../data/processed"

# 3. 데이터 처리 설정
TARGET_LENGTH = 20


# --- 정규화 함수 ---
def normalize_pose_landmarks(landmarks_input):
    """몸의 중심을 원점으로 맞추고, 어깨너비로 크기를 정규화합니다."""
    landmarks = np.array(landmarks_input)
    if landmarks.shape[0] == 0: return np.array([])

    # MediaPipe 33개 랜드마크 기준 인덱스
    left_hip_idx, right_hip_idx = 23, 24
    left_shoulder_idx, right_shoulder_idx = 11, 12

    left_hip = landmarks[left_hip_idx]
    right_hip = landmarks[right_hip_idx]
    hip_center = (left_hip + right_hip) / 2

    left_shoulder = landmarks[left_shoulder_idx]
    right_shoulder = landmarks[right_shoulder_idx]
    shoulder_dist = np.linalg.norm(left_shoulder - right_shoulder)

    if shoulder_dist < 1e-6:
        return landmarks - hip_center

    normalized_landmarks = (landmarks - hip_center) / shoulder_dist
    return normalized_landmarks


def create_final_datasets(reps_folder, output_folder):
    os.makedirs(output_folder, exist_ok=True)
    json_files = glob.glob(os.path.join(reps_folder, '**', '*.json'), recursive=True)

    if not json_files:
        print(f"오류: '{reps_folder}' 폴더에 처리할 JSON 파일이 없습니다.")
        return

    data_by_exercise = {}
    print(f"총 {len(json_files)}개의 '운동 1회' 파일을 읽어 운동별로 그룹화합니다.")

    for json_path in tqdm(json_files, desc="파일 처리 중"):
        with open(json_path, 'r', encoding='utf-8') as f:
            data = json.load(f)

        exercise_name = data.get("exercise")
        if not exercise_name: continue

        if exercise_name not in data_by_exercise:
            data_by_exercise[exercise_name] = {'X': [], 'y': []}

        rep_landmarks_list = data.get("pose_landmarks", [])
        original_len = len(rep_landmarks_list)
        if original_len <= 1: continue

        # --- 데이터 전처리 파이프라인 ---
        # 1. 딕셔너리에서 x, y 좌표만 추출하여 NumPy 배열로 변환
        processed_frames = []
        for frame in rep_landmarks_list:
            if not frame or len(frame) < 25:  # 데이터가 없거나 랜드마크 수가 부족한 경우
                processed_frames.append(np.zeros((33, 2)))
            else:
                # MediaPipe의 33개 랜드마크 순서와 JSON의 이름이 다를 수 있으므로,
                # 여기서는 JSON에 있는 모든 키포인트의 x, y를 순서대로 사용합니다.
                # (주의: 만약 키포인트 개수가 33개가 아니라면 모델 구조도 변경 필요)
                frame_xy = np.array([[lm['x'], lm['y']] for lm in frame])
                # 만약 키포인트 개수가 33개가 아니라면 아래 라인 활성화
                # if frame_xy.shape[0] != 33: frame_xy = np.zeros((33, 2))
                processed_frames.append(frame_xy)

        rep_xy_values = np.array(processed_frames)

        # 2. 크기 정규화
        normalized_size_rep = np.array([normalize_pose_landmarks(frame) for frame in rep_xy_values])

        # 3. 길이 표준화 (보간법)
        rep_flat = normalized_size_rep.reshape(original_len, -1)
        original_x = np.linspace(0, 1, original_len)
        target_x = np.linspace(0, 1, TARGET_LENGTH)
        interpolator = interp1d(original_x, rep_flat, axis=0, kind='cubic')
        normalized_len_rep_flat = interpolator(target_x)
        final_rep = normalized_len_rep_flat.reshape(TARGET_LENGTH, rep_xy_values.shape[1], 2)

        conditions = data.get("conditions", [])
        label = [0 if c.get("value", True) else 1 for c in conditions]

        # 4. 그룹에 맞는 데이터 추가
        data_by_exercise[exercise_name]['X'].append(final_rep)
        data_by_exercise[exercise_name]['y'].append(label)

    # --- 파일 저장 로직 ---
    print("\n" + "=" * 50)
    print("✅ 그룹화된 데이터를 운동별 .npy 파일로 저장합니다.")
    for exercise_name, datasets in data_by_exercise.items():
        if not datasets['X']: continue
        X_train = np.array(datasets['X'])
        y_train = np.array(datasets['y'])

        safe_exercise_name = exercise_name.replace(' ', '_').replace('-', '_')
        output_path_x = os.path.join(output_folder, f"{safe_exercise_name}_X.npy")
        output_path_y = os.path.join(output_folder, f"{safe_exercise_name}_Y.npy")

        np.save(output_path_x, X_train);
        np.save(output_path_y, y_train)
        print(f"  - {exercise_name}:")
        print(f"    - X 데이터: {X_train.shape} -> {output_path_x}")
        print(f"    - y 데이터: {y_train.shape} -> {output_path_y}")
    print("=" * 50)


if __name__ == '__main__':
    create_final_datasets(REPS_JSON_DIRECTORY, OUTPUT_DIRECTORY)