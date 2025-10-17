# 🤖 Models Directory

이 폴더는 AI 훈련 스크립트를 통해 최종적으로 생성된 모델 파일(`.h5`, `.tflite` 등)을 저장하는 공간입니다.

**⚠️ 중요: 이 폴더에 저장되는 모델 파일들은 용량이 크므로 Git으로 관리하지 않습니다.**

## 모델 생성 방법

모델 파일은 `../scripts/training/` 경로에 있는 훈련 스크립트(예: `train_single_model.py`)를 실행하면 자동으로 생성되어 이 폴더에 저장됩니다.

-   **`.h5` 파일**: TensorFlow/Keras 훈련 결과물입니다.
-   **`.tflite` 파일**: `convert_to_tflite.py` 스크립트를 통해 생성되며, 모바일 앱에 탑재하기 위한 경량 모델 파일입니다.c