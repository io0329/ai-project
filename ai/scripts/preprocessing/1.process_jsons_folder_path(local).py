import os  # 운영체제(OS) 기능 사용 (폴더 생성, 경로 합치기 등)
import json  # JSON 데이터 읽기/쓰기
import glob  # 파일 목록을 패턴으로 찾기 (*.json 등)
from tqdm import tqdm  # 긴 작업의 진행률(프로그레스 바)을 보여주는 도구

# --- 설정 영역 (Global Configuration) ---
# 자주 바뀌는 경로는 코드 상단에 변수로 빼두는 것이 '국룰'입니다.
# 나중에 폴더가 바뀌면 여기만 수정하면 되기 때문입니다.

# 1. 원본 JSON 파일들이 들어있는 최상위 폴더
SOURCE_JSON_DIRECTORY = "../data/raw"

# 2. 깔끔하게 정리된 파일들을 저장할 목적지 폴더
OUTPUT_DIRECTORY = "../data/processed_1"


# --- 핵심 함수 정의 ---

def create_individual_json_files(source_folder, output_folder):
    """
    복잡한 원본 폴더 구조(source_folder)를 탐색해서,
    필요한 정보만 추출한 뒤 '운동이름_번호.json' 형태로
    output_folder에 평탄화(Flatten)하여 저장하는 함수입니다.
    """

    # 1. 저장할 폴더가 없으면 자동으로 만들어줍니다.
    # exist_ok=True: 이미 폴더가 있어도 에러 내지 말고 넘어가라는 뜻 (안전장치)
    os.makedirs(output_folder, exist_ok=True)

    # 2. 원본 폴더 안의 모든 JSON 파일을 찾습니다.
    # os.path.join: 운영체제(Windows/Mac)에 맞게 경로 구분자(\, /)를 알아서 붙여줍니다.
    # '**': 하위 폴더를 포함한 모든 깊이를 탐색한다는 뜻입니다.
    # recursive=True: '**' 옵션을 켜서 깊숙한 곳의 파일까지 다 긁어옵니다.
    json_files = glob.glob(os.path.join(source_folder, '**', '*.json'), recursive=True)

    # 파일이 하나도 없으면 헛수고니 바로 함수를 끝냅니다.
    if not json_files:
        print(f"오류: '{source_folder}' 폴더에 JSON 파일이 없습니다.")
        return

    # 3. 파일명 중복을 막기 위한 카운터 (Dictionary)
    # 예: {'스쿼트': 1, '런지': 5} -> 스쿼트가 또 나오면 2번으로 저장하기 위함
    exercise_counter = {}

    print(f"총 {len(json_files)}개의 개별 JSON 파일을 생성합니다.")

    # 4. 파일 처리 루프 (tqdm으로 진행바 표시)
    # tqdm(리스트): 리스트를 감싸면 실행될 때 진행률 바가 나옵니다.
    for json_path in tqdm(json_files, desc="JSON 파일 처리 중"):
        try:
            # --- [Step A] 파일 읽기 ---
            # encoding='utf-8': 한글이 깨지지 않게 읽으려면 필수입니다.
            with open(json_path, 'r', encoding='utf-8') as f:
                data = json.load(f)  # JSON 파일을 파이썬 딕셔너리로 변환

            # --- [Step B] 필요한 데이터 추출 (Parsing) ---
            # .get('key', 기본값): 키가 없으면 에러 대신 기본값({})을 반환합니다. (안전한 코딩)
            type_info = data.get('type_info', {})

            # 운동 이름을 가져옵니다. 없으면 'unknown_exercise'라고 임시로 붙입니다.
            exercise_name = type_info.get('exercise', 'unknown_exercise')

            # --- [Step C] 이미지 경로 찾기 (복잡한 로직) ---
            # 데이터 구조가 복잡해서 frames -> view3 -> img_key 순서로 파고들어야 합니다.
            image_folder_path = None
            frames = data.get('frames', [])

            for frame in frames:
                # view3 데이터가 있는지 확인
                view3_data = frame.get('view3')

                # [고급 문법] Walrus Operator (:=)
                # view3_data 안에서 'img_key'를 가져와서 img_key 변수에 넣고,
                # 그 값이 존재하는지 동시에 검사합니다. (코드를 짧게 줄여줌)
                if view3_data and (img_key := view3_data.get('img_key')):
                    # os.path.dirname: 파일명(001.jpg)을 떼고 폴더 경로만 남깁니다.
                    image_folder_path = os.path.dirname(img_key)
                    break  # 경로 하나만 찾으면 되니까 루프 탈출!

            # 이미지 경로를 못 찾았으면, 이 데이터는 쓸모가 없으니 저장하지 않고 넘어갑니다(continue).
            if not image_folder_path:
                print(f"\n경고: '{json_path}' 파일에서 view3 이미지 경로를 찾을 수 없습니다. 건너뜁니다.")
                continue

            # --- [Step D] 새로운 데이터 구조 만들기 (Refining) ---
            # 원본은 너무 복잡하니, 내가 쓸 핵심 정보만 담은 딕셔너리를 새로 만듭니다.
            output_data = {
                'exercise': exercise_name,
                'type': type_info.get('type', 'unknown'),
                'pose': type_info.get('pose', 'unknown'),
                'conditions': type_info.get('conditions', []),  # 운동 성공/실패 조건
                'image_folder_path': image_folder_path  # 이미지가 있는 폴더 위치
            }

            # --- [Step E] 파일명 생성 및 저장 ---
            # 현재 운동 이름의 카운트를 조회하고 +1 합니다. (없으면 0부터 시작)
            count = exercise_counter.get(exercise_name, 0) + 1
            exercise_counter[exercise_name] = count

            # 파일명에 공백(' ')이 있으면 나중에 처리하기 힘드니 언더바('_')로 바꿉니다.
            safe_exercise_name = exercise_name.replace(' ', '_')

            # 최종 파일명: "스탠딩_사이드_크런치_1.json"
            output_filename = f"{safe_exercise_name}_{count}.json"
            output_path = os.path.join(output_folder, output_filename)

            # 저장하기 (Serialization)
            # indent=4: 들여쓰기를 4칸 해서 사람이 읽기 좋게 저장합니다.
            # ensure_ascii=False: 한글을 유니코드(\uAC00)로 깨지 않고 그대로 저장합니다. **중요**
            with open(output_path, 'w', encoding='utf-8') as f:
                json.dump(output_data, f, indent=4, ensure_ascii=False)

        except Exception as e:
            # 파일 하나가 에러 나도 전체 프로그램이 멈추지 않게 예외 처리
            print(f"\n오류: '{json_path}' 파일 처리 중 문제 발생 - {e}")

    print(f"\n✅ 작업 완료! '{output_folder}'에 {len(json_files)}개의 파일이 생성되었습니다.")


# --- 프로그램 실행 진입점 (Entry Point) ---
# 이 파일이 직접 실행될 때만 아래 코드가 작동합니다.
# (다른 파일에서 import 할 때는 실행되지 않음)
if __name__ == '__main__':
    create_individual_json_files(SOURCE_JSON_DIRECTORY, OUTPUT_DIRECTORY)