import os
import json
import glob
import numpy as np
import sys
from scipy.signal import find_peaks
from scipy.ndimage import uniform_filter1d
from tqdm import tqdm

# --- 1. 운동별 분석 프로필 정의 ---
EXERCISE_PROFILES = {
    '스탠딩 니업': {'analysis_type': 'dual_alternating', 'landmarks': [25, 26], 'axis': 'y', 'count_by': 'peaks',
               'prominence': 0.1, 'window_radius': 3},
    'Y - Exercise': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'peaks',
                     'prominence': 0.03, 'window_radius': 4},
    '니푸쉬업': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'valleys',
             'prominence': 0.06, 'window_radius': 4, 'smoothing_size': 1},
    '굿모닝': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'valleys',
            'prominence': 0.12, 'window_radius': 4},
    '푸시업': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'valleys',
            'prominence': 0.065, 'window_radius': 4},
    '힙쓰러스트': {'analysis_type': 'single_joint', 'landmarks': [23, 24], 'axis': 'y', 'count_by': 'peaks',
              'prominence': 0.03, 'window_radius': 4, 'smoothing_size': 1},
    '시저크로스': {'analysis_type': 'dual_alternating', 'landmarks': [27, 28], 'axis': 'y', 'count_by': 'peaks',
              'prominence': 0.04, 'window_radius': 3},
    '바이시클 크런치': {
        'analysis_type': 'dual_alternating',
        'landmarks': [25, 26],
        'axis': 'y',
        'count_by': 'peaks',
        'prominence': 0.009,
        'window_radius': 3
    },
    '크런치': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'peaks',
            'prominence': 0.0097, 'window_radius': 3,'smoothing_size' : 1,},
    '크로스 런지': {'analysis_type': 'single_joint', 'landmarks': [23, 24], 'axis': 'y', 'count_by': 'valleys',
               'prominence': 0.09, 'window_radius': 4},

    # 🔥 [사이드 런지 최신 튜닝 적용 완료]
    '사이드 런지': {
        'analysis_type': 'dual_alternating',
        'landmarks': [23, 24],   # [왼쪽 엉덩이, 오른쪽 엉덩이] - 이미지 기준
        'axis': 'y',             # 높낮이 변화
        'count_by': 'valleys',   # 그래프가 아래로(숫자가 커지는 쪽) 내려가므로 valleys

        # 🔥 [수정 1] 0.1 -> 0.05 (실제 깊이 0.14의 약 35% 수준으로 여유 있게 설정)
        'prominence': 0.05,

        # 🔥 [수정 2] 동작 간격이 좁으므로(6프레임) 섞이지 않게 3으로 축소
        'window_radius': 3,
             # 그래프를 부드럽게 다듬기
    },

    '스텝 백워드 다이나믹 런지': {
        'analysis_type': 'single_joint',
        'landmarks': [23, 24],
        'axis': 'y',
        'count_by': 'valleys',
        'prominence': 0.075,
        'window_radius': 4
    },
    '스텝 포워드 다이나믹 런지': {'analysis_type': 'single_joint', 'landmarks': [23, 24], 'axis': 'y', 'count_by': 'valleys',
                       'prominence': 0.1, 'window_radius': 4},
    '스탠딩 사이드 크런치': {'analysis_type': 'dual_alternating', 'landmarks': [25, 26], 'axis': 'y', 'count_by': 'peaks',
                    'prominence': 0.1, 'window_radius': 3},
    '라잉 레그 레이즈': {'analysis_type': 'single_joint', 'landmarks': [27, 28], 'axis': 'y', 'count_by': 'peaks',
                  'prominence': 0.2, 'window_radius': 4},
}

# --- 2. 설정 ---
SOURCE_JSON_DIRECTORY = "../../data/raw"
OUTPUT_DIRECTORY = "../../data/features"


def calculate_angle(a, b, c):
    """세 점(a, b, c) 사이의 각도를 계산 (angle 분석용)"""
    a = np.array(a)
    b = np.array(b)
    c = np.array(c)
    radians = np.arctan2(c[1] - b[1], c[0] - b[0]) - np.arctan2(a[1] - b[1], a[0] - b[0])
    angle = np.abs(radians * 180.0 / np.pi)
    if angle > 180.0:
        angle = 360 - angle
    return angle


def split_all_reps_by_profile(source_folder, output_folder, target_exercises=None):
    os.makedirs(output_folder, exist_ok=True)

    # 1. 모든 파일을 일단 목록화
    all_files = glob.glob(os.path.join(source_folder, '**', '*.json'), recursive=True)

    if not all_files:
        print(f"오류: '{source_folder}' 폴더에 JSON 파일이 없습니다.")
        return

    # 2. 파일 필터링 (속도 최적화)
    # 선택된 운동이 있다면, 파일명에 해당 운동 이름이 포함된 것만 골라냅니다.
    target_files = []

    if target_exercises is None:
        target_files = all_files
        print(f"📂 [전체 모드] 총 {len(target_files)}개 파일을 처리합니다.")
    else:
        print(f"🔍 [선택 모드] '{target_exercises}' 관련 파일을 검색 중...")

        # 파일명 규칙(운동이름_번호.json)에 따라, 공백을 언더바(_)로 바꾼 이름으로 검색
        search_keywords = [name.replace(' ', '_') for name in target_exercises]

        for fpath in all_files:
            filename = os.path.basename(fpath)
            # 파일명에 키워드 중 하나라도 포함되어 있으면 추가
            if any(keyword in filename for keyword in search_keywords):
                target_files.append(fpath)

        print(f"   -> 전체 {len(all_files)}개 중 {len(target_files)}개의 파일을 찾았습니다.")

    if not target_files:
        print("⚠️ 경고: 선택한 운동에 해당하는 파일을 찾지 못했습니다.")
        return

    processed_count = 0

    # 3. 필터링된 파일들만 처리
    for json_path in tqdm(target_files, desc="운동 데이터 처리 중"):
        try:
            with open(json_path, 'r', encoding='utf-8') as f:
                data = json.load(f)

            exercise_name = data.get("exercise")
            if not exercise_name: continue

            # (안전장치) 파일명으로 1차 거르고, 실제 데이터 내부 이름으로 2차 확인
            if target_exercises and exercise_name not in target_exercises:
                continue

            profile = EXERCISE_PROFILES.get(exercise_name)
            if not profile: continue

            landmarks_data = data.get("pose_landmarks", [])
            if not landmarks_data: continue

            all_events = []
            analysis_type = profile['analysis_type']
            landmark_indices = profile['landmarks']
            axis = profile['axis']
            prominence = profile.get('prominence', 0.05)
            smoothing_size = profile.get('smoothing_size', 1)

            signals = []

            # --- 신호 추출 로직 ---
            if analysis_type == 'angle':
                # 각도 기반 분석
                idx = landmark_indices
                angles = []
                for f in landmarks_data:
                    if not f:
                        angles.append(180)
                        continue
                    p1 = [f[idx[0]]['x'], f[idx[0]]['y']]
                    p2 = [f[idx[1]]['x'], f[idx[1]]['y']]
                    p3 = [f[idx[2]]['x'], f[idx[2]]['y']]
                    angles.append(calculate_angle(p1, p2, p3))
                signals.append(np.array(angles))

            elif analysis_type == 'dual_alternating':
                # 양쪽 관절 교차 분석
                signal1 = np.array(
                    [f[landmark_indices[0]][axis] for f in landmarks_data if f and len(f) > landmark_indices[0]])
                signal2 = np.array(
                    [f[landmark_indices[1]][axis] for f in landmarks_data if f and len(f) > landmark_indices[1]])
                signals.append(signal1)
                signals.append(signal2)

            elif analysis_type == 'single_joint':
                # 단일 관절(또는 두 관절 평균) 분석
                signal1 = np.array(
                    [f[landmark_indices[0]][axis] for f in landmarks_data if f and len(f) > landmark_indices[0]])
                signal2 = np.array(
                    [f[landmark_indices[1]][axis] for f in landmarks_data if f and len(f) > landmark_indices[1]])
                min_len = min(len(signal1), len(signal2))
                if min_len > 0:
                    avg_signal = (signal1[:min_len] + signal2[:min_len]) / 2
                    signals.append(avg_signal)

            # --- 신호 처리 및 분할 ---
            for signal in signals:
                if signal.size == 0: continue

                # 🔥 [안전장치] 데이터 길이가 스무딩 크기보다 작으면 에러 방지를 위해 스무딩 끔
                if len(signal) < smoothing_size:
                    current_smoothing = 1
                else:
                    current_smoothing = smoothing_size

                smoothed_signal = uniform_filter1d(signal, size=current_smoothing)

                # 방향 반전 로직
                if (axis == 'y' and profile['count_by'] == 'peaks') or \
                        (axis == 'x' and profile['count_by'] == 'valleys') or \
                        (analysis_type == 'angle' and profile['count_by'] == 'valleys'):
                    signal_to_analyze = -smoothed_signal
                else:
                    signal_to_analyze = smoothed_signal

                events, _ = find_peaks(signal_to_analyze, prominence=prominence)
                all_events.extend(events.tolist())

            all_events.sort()
            if not all_events: continue

            base_filename = os.path.splitext(os.path.basename(json_path))[0]
            rep_counter = 1
            window_radius = profile.get('window_radius', 3)

            for event_frame in all_events:
                start_frame = event_frame - window_radius
                end_frame = event_frame + window_radius + 1

                if start_frame >= 0 and end_frame <= len(landmarks_data):
                    segment_landmarks = landmarks_data[start_frame:end_frame]

                    # --- 저장 로직 ---
                    output_data = {
                        "exercise": exercise_name, "type": data.get("type"), "pose": data.get("pose"),
                        "conditions": data.get("conditions"), "original_source_file": json_path,
                        "original_peak_frame": int(event_frame), "pose_landmarks": segment_landmarks
                    }

                    # 1. 공백을 언더바(_)로 변환하여 폴더명 생성
                    safe_folder_name = exercise_name.replace(' ', '_')

                    # 2. 하위 폴더 경로 생성 (예: ../features/사이드_런지/)
                    exercise_specific_folder = os.path.join(output_folder, safe_folder_name)
                    os.makedirs(exercise_specific_folder, exist_ok=True)

                    # 3. 파일 저장
                    output_filename = f"{base_filename}-{rep_counter}.json"
                    output_path = os.path.join(exercise_specific_folder, output_filename)

                    with open(output_path, 'w', encoding='utf-8') as f:
                        json.dump(output_data, f, indent=4, ensure_ascii=False)
                    rep_counter += 1

            processed_count += 1

        except Exception as e:
            print(f"\n❌ 오류: '{json_path}' 처리 중 - {e}")

    print(f"\n✅ 작업 완료! 총 {processed_count}개의 파일에서 데이터를 추출했습니다.")


# --- 메인 실행부 (메뉴 선택) ---
if __name__ == '__main__':
    print("=" * 40)
    print("   🏋️ 운동 데이터 자동 분할 시스템 🏋️")
    print("=" * 40)
    print("0. [전체 실행] 모든 운동 데이터 처리")
    print("1. [선택 실행] 특정 운동만 골라서 처리")
    print("=" * 40)

    user_choice = input("👉 메뉴 번호를 입력하세요 (0 또는 1): ").strip()

    if user_choice == '0':
        print("\n>> 모든 운동에 대해 처리를 시작합니다.")
        split_all_reps_by_profile(SOURCE_JSON_DIRECTORY, OUTPUT_DIRECTORY, None)

    elif user_choice == '1':
        print("\n📋 [지원되는 운동 목록]")
        exercise_keys = list(EXERCISE_PROFILES.keys())
        for idx, name in enumerate(exercise_keys):
            print(f"{idx + 1}. {name}")

        print("\n👉 처리할 운동의 번호를 입력하세요 (여러 개는 콤마로 구분, 예: 1, 3)")
        selections = input("번호 입력: ").split(',')

        selected_exercises = []
        try:
            for s in selections:
                idx = int(s.strip()) - 1
                if 0 <= idx < len(exercise_keys):
                    selected_exercises.append(exercise_keys[idx])

            if not selected_exercises:
                print("⚠️ 선택된 운동이 없습니다. 프로그램을 종료합니다.")
            else:
                print(f"\n>> 선택된 운동: {selected_exercises}")
                split_all_reps_by_profile(SOURCE_JSON_DIRECTORY, OUTPUT_DIRECTORY, selected_exercises)

        except ValueError:
            print("❌ 잘못된 입력입니다. 숫자를 정확히 입력해주세요.")

    else:
        print("❌ 잘못된 메뉴 선택입니다.")