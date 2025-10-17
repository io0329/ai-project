
import os
import json
import glob
from tqdm import tqdm

# --- 설정 ---
# 1. 원본 JSON 파일들이 들어있는 폴더 경로
SOURCE_JSON_DIRECTORY = "D:\GC\AI-project\dataset"

# 2. 결과물을 저장할 폴더 경로
OUTPUT_DIRECTORY = "D:\GC\image_extract\dataset_original"


# ---

def create_individual_json_files(source_folder, output_folder):
    """
    소스 폴더의 각 JSON 파일을 개별적으로 처리하여,
    '운동이름_번호.json' 형태의 결과 파일을 각각 생성합니다.
    """
    os.makedirs(output_folder, exist_ok=True)
    json_files = glob.glob(os.path.join(source_folder, '**', '*.json'), recursive=True)

    if not json_files:
        print(f"오류: '{source_folder}' 폴더에 JSON 파일이 없습니다.")
        return

    # 운동별 파일 이름 중복을 피하기 위해 카운트를 저장할 딕셔너리
    exercise_counter = {}

    print(f"총 {len(json_files)}개의 개별 JSON 파일을 생성합니다.")

    for json_path in tqdm(json_files, desc="JSON 파일 처리 중"):
        try:
            with open(json_path, 'r', encoding='utf-8') as f:
                data = json.load(f)

            # 메타데이터 추출
            type_info = data.get('type_info', {})
            exercise_name = type_info.get('exercise', 'unknown_exercise')

            # view3 폴더 경로 추출
            image_folder_path = None
            frames = data.get('frames', [])
            for frame in frames:
                view3_data = frame.get('view3')
                if view3_data and (img_key := view3_data.get('img_key')):
                    image_folder_path = os.path.dirname(img_key)
                    break

            if not image_folder_path:
                print(f"\n경고: '{json_path}' 파일에서 view3 이미지 경로를 찾을 수 없습니다. 건너뜁니다.")
                continue

            # 새로운 JSON 데이터 구조 생성
            output_data = {
                'exercise': exercise_name,
                'type': type_info.get('type', 'unknown'),
                'pose': type_info.get('pose', 'unknown'),
                'conditions': type_info.get('conditions', []),
                'image_folder_path': image_folder_path
            }

            # --- 파일명 중복 방지 로직 ---
            # 현재 운동 이름의 카운트를 1 증가시킴
            count = exercise_counter.get(exercise_name, 0) + 1
            exercise_counter[exercise_name] = count

            # 파일명 생성 (예: 스탠딩_사이드_크런치_1.json)
            safe_exercise_name = exercise_name.replace(' ', '_')
            output_filename = f"{safe_exercise_name}_{count}.json"
            output_path = os.path.join(output_folder, output_filename)

            # 새로운 JSON 파일로 저장
            with open(output_path, 'w', encoding='utf-8') as f:
                json.dump(output_data, f, indent=4, ensure_ascii=False)

        except Exception as e:
            print(f"\n오류: '{json_path}' 파일 처리 중 문제 발생 - {e}")

    print(f"\n✅ 작업 완료! '{output_folder}'에 {len(json_files)}개의 파일이 생성되었습니다.")


if __name__ == '__main__':
    create_individual_json_files(SOURCE_JSON_DIRECTORY, OUTPUT_DIRECTORY)