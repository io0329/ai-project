import os
import subprocess # 다른 Python 스크립트를 실행하기 위한 모듈

# --- 설정 ---
RAW_DATA_DIR = "data/raw_jsons"
EXERCISE_NAME = "스쿼트" # 예시: 나중에는 이 값을 인자로 받도록 수정

def run_command(command):
    """주어진 명령어를 실행하고 성공 여부를 반환합니다."""
    print(f"\n--- 실행 중: {command} ---\n")
    result = subprocess.run(command, shell=True, check=True)
    if result.returncode != 0:
        raise Exception(f"'{command}' 명령어 실행 실패!")

if __name__ == '__main__':
    try:
        # 1단계: 원본 JSON 정리
        run_command(f"python scripts/preprocessing/process_jsons_folder_path.py")

        # 2단계: 랜드마크 추출
        run_command(f"python scripts/preprocessing/add_landmarks_to_jsons.py")

        # 3단계: Rep 단위로 분할
        run_command(f"python scripts/preprocessing/split_reps_universal.py")

        # 4단계: Numpy 데이터셋 생성
        run_command(f"python scripts/preprocessing/create_dataset_by_exercise.py")

        # 5단계: 특정 운동 모델 훈련
        run_command(f"python scripts/training/train_single_model.py {EXERCISE_NAME}")

        print("\n✅✅✅ 모든 파이프라인이 성공적으로 완료되었습니다! ✅✅✅")

    except Exception as e:
        print(f"\n🔥🔥🔥 파이프라인 실행 중 오류 발생: {e} 🔥🔥🔥")