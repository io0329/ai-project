import os
import glob
import shutil

# --- 설정 ---
# JSON 파일들이 뭉쳐있는 폴더 경로를 지정합니다.
SOURCE_DIRECTORY = 'ai/data/features/'


# --- 설정 ---


def get_exercise_name(filename: str) -> str:
    """
    파일 이름에서 운동 이름을 추출합니다.
    예: 'squat_01.json' -> 'squat'
        'cross_lunge_data_82.json' -> 'cross_lunge_data'

    규칙: 마지막 밑줄(_) 앞부분을 운동 이름으로 간주합니다.
    만약 파일 이름 규칙이 다르다면 이 부분을 수정해야 합니다.
    """
    # '.json' 확장자 제거
    base_name = filename.rsplit('.', 1)[0]
    # 마지막 '_'를 기준으로 분리
    parts = base_name.rsplit('_', 1)

    # '_'가 포함된 경우 (예: squat_01)
    if len(parts) > 1:
        # 마지막 부분이 숫자인지 확인하여 더 정확하게 판단 (선택적)
        # 예: 'cross_lunge_82-1' -> 'cross_lunge'
        # if parts[-1].replace('-', '').isdigit():
        #     return parts[0]
        return parts[0]
    # '_'가 없는 경우 파일 이름 전체를 사용
    else:
        return base_name


def organize_json_files(source_dir: str):
    """
    지정된 폴더의 JSON 파일들을 운동별 하위 폴더로 자동 분류합니다.
    """
    # source_dir 경로가 존재하는지 확인
    if not os.path.isdir(source_dir):
        print(f"오류: '{source_dir}' 폴더를 찾을 수 없습니다. 경로를 확인해주세요.")
        return

    # 폴더 내의 모든 .json 파일 목록을 가져옴
    json_files = glob.glob(os.path.join(source_dir, '*.json'))

    if not json_files:
        print(f"'{source_dir}' 폴더에 분류할 .json 파일이 없습니다.")
        return

    print(f"총 {len(json_files)}개의 .json 파일을 발견했습니다. 분류를 시작합니다...")

    moved_count = 0
    for file_path in json_files:
        file_name = os.path.basename(file_path)

        # 파일 이름에서 운동 이름 추출
        exercise_name = get_exercise_name(file_name)

        if not exercise_name:
            print(f"경고: '{file_name}'에서 운동 이름을 추출할 수 없어 건너뜁니다.")
            continue

        # 목표 폴더 경로 생성
        destination_folder = os.path.join(source_dir, exercise_name)

        # 목표 폴더가 없으면 생성
        os.makedirs(destination_folder, exist_ok=True)

        # 최종 파일 경로 생성
        destination_path = os.path.join(destination_folder, file_name)

        # 파일 이동
        try:
            shutil.move(file_path, destination_path)
            print(f"  [이동] '{file_name}'  ->  './{destination_folder}/'")
            moved_count += 1
        except Exception as e:
            print(f"오류: '{file_name}' 이동 중 문제 발생 - {e}")

    print(f"\n총 {moved_count}개의 파일을 성공적으로 분류했습니다.")


if __name__ == '__main__':
    organize_json_files(SOURCE_DIRECTORY)