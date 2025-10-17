import os
import tensorflow as tf
from tqdm import tqdm

# --- 1. 설정 ---
# 훈련된 .h5 모델이 저장된 폴더
SOURCE_MODEL_DIR = "models/saved_models/"

# 변환된 .tflite 파일을 저장할 폴더
OUTPUT_TFLITE_DIR = "models/tflites/"


def convert_all_models_to_tflite(source_dir, output_dir):
    """
    소스 폴더에 있는 모든 .h5 모델을 TFLite 형식으로 변환하여
    출력 폴더에 저장합니다.
    """
    # 1. 출력 폴더가 없으면 생성
    os.makedirs(output_dir, exist_ok=True)

    # 2. 소스 폴더에서 .h5 파일 목록 가져오기
    h5_files = [f for f in os.listdir(source_dir) if f.endswith('.h5')]

    if not h5_files:
        print(f"오류: '{source_dir}' 폴더에 변환할 .h5 모델 파일이 없습니다.")
        return

    print(f"총 {len(h5_files)}개의 모델을 TFLite로 변환합니다.")

    # 3. 각 모델 파일을 순회하며 변환 작업 수행
    for model_filename in tqdm(h5_files, desc="TFLite 변환 진행률"):
        try:
            # 입출력 경로 설정
            h5_model_path = os.path.join(source_dir, model_filename)
            tflite_model_name = model_filename.replace('.h5', '.tflite')
            tflite_model_path = os.path.join(output_dir, tflite_model_name)

            # Keras 모델(.h5) 불러오기
            model = tf.keras.models.load_model(h5_model_path)

            # TFLite 변환기 생성
            converter = tf.lite.TFLiteConverter.from_keras_model(model)

            # (선택 사항) 모델 최적화 (양자화): 파일 크기를 줄이고 속도를 향상시킵니다.
            # 모바일 배포 시 권장되는 설정입니다.
            converter.optimizations = [tf.lite.Optimize.DEFAULT]

            # 모델 변환 실행
            tflite_model = converter.convert()

            # .tflite 파일로 저장
            with open(tflite_model_path, 'wb') as f:
                f.write(tflite_model)

        except Exception as e:
            print(f"\n오류: '{model_filename}' 파일 변환 중 문제 발생 - {e}")

    print(f"\n✅ 작업 완료! '{output_dir}' 폴더에 변환된 모델들이 저장되었습니다.")


if __name__ == '__main__':
    convert_all_models_to_tflite(SOURCE_MODEL_DIR, OUTPUT_TFLITE_DIR)