import os
import sys
import subprocess
import json

# --- 경로 설정 ---
try:
    BASE_DIR = os.path.dirname(os.path.abspath(__file__))
    PROJECT_ROOT = os.path.abspath(os.path.join(BASE_DIR, '..'))
except NameError:
    PROJECT_ROOT = os.path.abspath('.')

SPLIT_SCRIPT_PATH = os.path.join(PROJECT_ROOT, "scripts", "preprocessing", "3.split_reps_universal.py")
CREATE_DATASET_SCRIPT_PATH = os.path.join(PROJECT_ROOT, "scripts", "preprocessing", "4.create_dataset_by_exercise.py")


def run_command(command):
    """주어진 명령어를 실행하고 오류 발생 시 예외를 발생시킵니다."""
    process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, encoding='utf-8')
    stdout, stderr = process.communicate()
    if process.returncode != 0:
        raise subprocess.CalledProcessError(process.returncode, command, output=stdout, stderr=stderr)
    print(stdout)


def main():
    """서버용 데이터 전처리 파이프라인 (3, 4단계)"""
    try:
        # 3단계: 랜드마크 JSON을 운동 1회(rep) 단위로 분할
        run_command(["python", SPLIT_SCRIPT_PATH])

        # 4단계: 분할된 JSON들을 .npy 데이터셋으로 변환
        run_command(["python", CREATE_DATASET_SCRIPT_PATH])

        print(json.dumps({"status": "success", "message": ".npy 데이터셋 생성이 완료되었습니다."}, ensure_ascii=False))

    except subprocess.CalledProcessError as e:
        error_result = {
            "status": "error",
            "message": f"스크립트 실행 중 오류 발생: {os.path.basename(e.cmd[1])}",
            "log": e.stderr.strip()
        }
        print(json.dumps(error_result, ensure_ascii=False))
        sys.exit(1)


if __name__ == '__main__':
    main()