import json
MANIFEST_PATH = "models/model_manifest.json"
try:
    with open(MANIFEST_PATH, 'r', encoding='utf-8') as f:
        print(f.read()) # 파일 내용 그대로 출력
except FileNotFoundError:
    print("{}") # 파일이 없으면 빈 객체 출력