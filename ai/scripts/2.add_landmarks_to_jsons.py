import os
import json
import glob
import cv2
import mediapipe as mp
from tqdm import tqdm

# --- 설정 ---
# 1. 이전 단계에서 생성된 JSON 파일들이 들어있는 폴더 경로
# (이 폴더의 파일들을 읽고, 이 파일들에 데이터를 추가하여 덮어쓸 것입니다)
TARGET_JSON_DIRECTORY = "./dataset_original"

# 2. 원본 이미지 데이터의 최상위 폴더 경로
# JSON 안의 "Day05_..." 같은 상대 경로와 조합될 기본 경로입니다.
# 예를 들어, "D:/AI_Hub_Data/" 폴더 안에 "Day05_..." 폴더가 있다면 아래와 같이 설정합니다.
BASE_IMAGE_DIRECTORY = "./original"


# ---

def add_landmarks_to_json_files(target_folder, base_image_path):
    """
    target_folder 안의 각 JSON 파일을 읽고, image_folder_path를 참조하여
    실제 이미지들에서 MediaPipe 좌표를 추출한 뒤,
    'pose_landmarks' 키를 추가하여 다시 저장합니다.
    """
    # MediaPipe Pose 설정
    mp_pose = mp.solutions.pose
    pose = mp_pose.Pose(static_image_mode=True, model_complexity=2)

    json_files = glob.glob(os.path.join(target_folder, '*.json'))
    if not json_files:
        print(f"오류: '{target_folder}' 폴더에 처리할 JSON 파일이 없습니다.")
        return

    print(f"총 {len(json_files)}개의 JSON 파일에 랜드마크 데이터를 추가합니다.")

    # 각 JSON 파일을 처리
    for json_path in tqdm(json_files, desc="전체 JSON 파일 진행률"):
        try:
            # 1. JSON 파일 읽기
            with open(json_path, 'r', encoding='utf-8') as f:
                data = json.load(f)

            image_folder_path = data.get('image_folder_path')
            if not image_folder_path:
                print(f"\n경고: '{json_path}'에 'image_folder_path'가 없습니다. 건너뜁니다.")
                continue

            # 2. 실제 이미지 폴더 경로 조합 및 이미지 파일 목록 가져오기
            full_image_folder_path = os.path.join(base_image_path, image_folder_path)

            if not os.path.isdir(full_image_folder_path):
                print(f"\n경고: 이미지 폴더를 찾을 수 없습니다: '{full_image_folder_path}'. 건너뜁니다.")
                continue

            image_files = sorted(glob.glob(os.path.join(full_image_folder_path, '*.jpg')))

            # 3. 이미지에서 랜드마크 추출
            all_pose_landmarks = []
            for image_path in tqdm(image_files, desc=f"{os.path.basename(json_path)} 처리 중", leave=False):
                image = cv2.imread(image_path)
                image_rgb = cv2.cvtColor(image, cv2.COLOR_BGR2RGB)
                results = pose.process(image_rgb)

                frame_landmarks = []
                if results.pose_landmarks:
                    for lm in results.pose_landmarks.landmark:
                        frame_landmarks.append({
                            'x': lm.x,
                            'y': lm.y,
                            'z': lm.z,
                            'visibility': lm.visibility
                        })
                all_pose_landmarks.append(frame_landmarks)

            # 4. 기존 데이터에 'pose_landmarks' 키와 데이터 추가
            data['pose_landmarks'] = all_pose_landmarks

            # 5. 수정된 데이터로 원본 JSON 파일 덮어쓰기
            with open(json_path, 'w', encoding='utf-8') as f:
                json.dump(data, f, indent=4, ensure_ascii=False)

        except Exception as e:
            print(f"\n오류: '{json_path}' 파일 처리 중 문제 발생 - {e}")

    pose.close()
    print(f"\n✅ 작업 완료! {len(json_files)}개의 파일이 업데이트되었습니다.")


if __name__ == '__main__':
    add_landmarks_to_json_files(TARGET_JSON_DIRECTORY, BASE_IMAGE_DIRECTORY)