import os
import sys
import subprocess
import json

# --- 1. 경로 설정 ---
# 이 스크립트의 위치를 기준으로 프로젝트 전체 경로를 동적으로 설정합니다.
try:
    BASE_DIR = os.path.dirname(os.path.abspath(__file__))
    PROJECT_ROOT = os.path.abspath(os.path.join(BASE_DIR, '..'))  # /scripts 폴더의 상위 폴더
except NameError:
    PROJECT_ROOT = os.path.abspath('.')

# 각 스크립트의 정확한 경로 정의
SPLIT_SCRIPT_PATH = os.path.join(PROJECT_ROOT, "scripts", "preprocessing", "3.split_reps_universal.py")
CREATE_DATASET_SCRIPT_PATH = os.path.join(PROJECT_ROOT, "scripts", "preprocessing", "4.create_dataset_by_exercise.py")
TRAIN_SCRIPT_PATH = os.path.join(PROJECT_ROOT, "scripts", "training", "train_single_model.py")


# --- 2. 헬퍼 함수 ---
def run_command(command):
    """주어진 명령어를 실행하고, 실시간 출력을 스트리밍하며, 오류 발생 시 예외를 발생시킵니다."""
    print(f"\n{'=' * 20}\n[실행]: {' '.join(command)}\n{'=' * 20}")

    # shell=False가 더 안전하지만, python 경로 문제 발생 시 True로 변경
    process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, encoding='utf-8')

    # 실시간 출력 스트리밍
    while True:
        output = process.stdout.readline()
        if output == '' and process.poll() is not None:
            break
        if output:
            print(output.strip())

    # 에러 출력 처리
    stderr = process.communicate()[1]
    if process.returncode != 0:
        raise subprocess.CalledProcessError(process.returncode, command, stderr=stderr)


# --- 3. 메인 로직 ---
def main(exercise_name):
    """서버용 AI 파이프라인 (3단계부터 시작)"""
    try:
        # 3단계: 랜드마크 JSON을 운동 1회(rep) 단위로 분할
        # 이 스크립트는 폴더 내 모든 JSON을 처리하므로 별도 인자가 필요 없습니다.
        run_command(["python", SPLIT_SCRIPT_PATH])

        # 4단계: 분할된 JSON들을 .npy 데이터셋으로 변환
        # 이 스크립트도 폴더 내 모든 rep JSON을 처리하므로 별도 인자가 필요 없습니다.
        run_command(["python", CREATE_DATASET_SCRIPT_PATH])

        # 5단계: 생성된 .npy 데이터셋으로 특정 운동 모델 훈련
        run_command(["python", TRAIN_SCRIPT_PATH, exercise_name])

        print(f"\n✅✅✅ '{exercise_name}' 모델에 대한 서버 파이프라인이 성공적으로 완료되었습니다. ✅✅✅")

    except subprocess.CalledProcessError as e:
        # 백엔드에 전달할 에러 메시지
        error_result = {
            "status": "error",
            "message": f"파이프라인 실행 중 오류 발생 (스크립트: {os.path.basename(e.cmd[1])})",
            "log": e.stderr.strip()
        }
        print(json.dumps(error_result, ensure_ascii=False))
        sys.exit(1)
    except Exception as e:
        error_result = {"status": "error", "message": str(e)}
        print(json.dumps(error_result, ensure_ascii=False))
        sys.exit(1)


if __name__ == '__main__':
    # 명령줄에서 훈련할 운동 이름을 인자로 받습니다.
    if len(sys.argv) != 2:
        error_msg = {"status": "error", "message": "운동 이름을 인자로 전달해야 합니다."}
        print(json.dumps(error_msg, ensure_ascii=False))
        sys.exit(1)

    target_exercise = sys.argv[1]
    main(target_exercise)