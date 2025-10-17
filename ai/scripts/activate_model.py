import sys
import json
MANIFEST_PATH = "models/model_manifest.json"

# 인자로 운동이름과 버전을 받음 (예: python activate_model.py 스쿼트 2)
exercise_name = sys.argv[1]
version_to_activate = int(sys.argv[2])

with open(MANIFEST_PATH, 'r', encoding='utf-8') as f:
    manifest = json.load(f)

# 해당 운동의 모든 모델을 비활성 처리 후, 지정된 버전만 활성화
for model in manifest.get(exercise_name, []):
    model['is_active'] = (model['version'] == version_to_activate)

with open(MANIFEST_PATH, 'w', encoding='utf-8') as f:
    json.dump(manifest, f, indent=2, ensure_ascii=False)

print(json.dumps({"status": "success", "message": f"'{exercise_name}' v{version_to_activate} 모델이 활성화되었습니다."}))