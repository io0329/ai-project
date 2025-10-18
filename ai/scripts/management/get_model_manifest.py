import os
import sys
import json

# --- 1. 경로 설정 ---
# 이 스크립트 파일의 위치를 기준으로 프로젝트 전체 경로를 동적으로 설정합니다.
try:
    # 'scripts/management' 폴더에 있을 경우, 상위 폴더로 두 번 이동하여 프로젝트 루트를 찾습니다.
    BASE_DIR = os.path.dirname(os.path.abspath(__file__))
    PROJECT_ROOT = os.path.abspath(os.path.join(BASE_DIR, '..', '..'))
except NameError:
    # 대화형 인터프리터 등에서 실행될 경우를 대비
    PROJECT_ROOT = os.path.abspath('.')

# 중앙 모델 명세서 파일의 전체 경로
MANIFEST_PATH = os.path.join(PROJECT_ROOT, "models", "model_manifest.json")

# --- 2. 메인 로직 ---
def get_manifest():
    """
    model_manifest.json 파일의 내용을 읽어 표준 출력(print)으로 내보냅니다.
    이 출력은 Spring Boot 백엔드로 전달됩니다.
    """
    try:
        # 1. 명세서 파일이 존재하는지 확인
        if os.path.exists(MANIFEST_PATH):
            # 파일이 있으면, 내용을 그대로 읽어서 출력
            with open(MANIFEST_PATH, 'r', encoding='utf-8') as f:
                # f.read()를 직접 print하면 Spring에서 한 줄로 된 문자열로 받게 됩니다.
                print(f.read())
        else:
            # 2. 파일이 없으면, 빈 JSON 객체 '{}'를 출력
            print("{}")

    except Exception as e:
        # 3. 파일을 읽는 중 오류가 발생하면, 에러 메시지를 JSON 형태로 출력
        error_result = {
            "status": "error",
            "message": f"명세서 파일을 읽는 중 오류 발생: {str(e)}"
        }
        print(json.dumps(error_result, ensure_ascii=False))
        sys.exit(1)

if __name__ == '__main__':
    get_manifest()