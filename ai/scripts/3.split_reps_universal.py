import os
import json
import glob
import numpy as np
from scipy.signal import find_peaks
from scipy.ndimage import uniform_filter1d
from tqdm import tqdm

# --- 1. 운동별 분석 프로필 정의 (최종 튜닝 완료 버전) ---
EXERCISE_PROFILES = {
    '스탠딩 니업': {'analysis_type': 'dual_alternating', 'landmarks': [25, 26], 'axis': 'y', 'count_by': 'peaks',
               'prominence': 0.1, 'window_radius': 3},

    'Y - Exercise': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'peaks',
                     'prominence': 0.03, 'window_radius': 4},
    '니푸쉬업': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'valleys',
             'prominence': 0.06, 'window_radius': 4,'smoothing_size': 1},
    '굿모닝': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'valleys',
            'prominence': 0.12, 'window_radius': 4},
    '푸시업': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'valleys',
            'prominence': 0.065, 'window_radius': 4},
    '힙쓰러스트': {'analysis_type': 'single_joint', 'landmarks': [23, 24], 'axis': 'y', 'count_by': 'peaks', 'prominence': 0.03, 'window_radius': 4, 'smoothing_size': 1},
    '시저크로스': {'analysis_type': 'dual_alternating', 'landmarks': [27, 28], 'axis': 'y', 'count_by': 'peaks',
              'prominence': 0.04, 'window_radius': 3},
    # '팔꿈치' 기반의 대체 프로필

    '바이시클 크런치': {
        'analysis_type': 'dual_alternating',
        # 🔥 변경점: 팔꿈치(13, 14) 대신 무릎(25, 26)을 기준으로 변경
        'landmarks': [25, 26],
        # 🔥 변경점: x축(좌우) 대신 y축(상하) 움직임을 분석
        'axis': 'y',
        'count_by': 'peaks', # y축 peak는 무릎이 가장 높이 올라온 지점
        'prominence': 0.009,  # 기준이 바뀌었으므로 prominence 값 재조정 필요
        'window_radius': 3
    },
    '크런치': {'analysis_type': 'single_joint', 'landmarks': [11, 12], 'axis': 'y', 'count_by': 'peaks',
            'prominence': 0.07, 'window_radius': 3},
    '크로스 런지': {'analysis_type': 'single_joint', 'landmarks': [23, 24], 'axis': 'y', 'count_by': 'valleys',
               'prominence': 0.09, 'window_radius': 4},
    '사이드 런지': {'analysis_type': 'single_joint', 'landmarks': [23, 24], 'axis': 'y', 'count_by': 'valleys',
               'prominence': 0.1, 'window_radius': 4},
    '스텝 백워드 다이나믹 런지': {
    'analysis_type': 'single_joint',
    'landmarks': [23, 24],
    'axis': 'y',
    'count_by': 'valleys',  # 🔥 수정된 부분: 다시 'valleys'로 원상 복구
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
SOURCE_JSON_DIRECTORY = "../data/raw"
OUTPUT_DIRECTORY = "../data/features"


def split_all_reps_by_profile(source_folder, output_folder):
    os.makedirs(output_folder, exist_ok=True)
    json_files = glob.glob(os.path.join(source_folder, '**', '*.json'), recursive=True)

    if not json_files:
        print(f"오류: '{source_folder}' 폴더에 JSON 파일이 없습니다.")
        return

    print(f"총 {len(json_files)}개의 JSON 파일을 처리하여 '운동 1회' 단위로 분할합니다.")

    for json_path in tqdm(json_files, desc="전체 파일 진행률"):
        try:
            with open(json_path, 'r', encoding='utf-8') as f:
                data = json.load(f)

            exercise_name = data.get("exercise")
            if not exercise_name: continue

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
            if analysis_type == 'dual_alternating':
                signal1 = np.array(
                    [f[landmark_indices[0]][axis] for f in landmarks_data if f and len(f) > landmark_indices[0]])
                signal2 = np.array(
                    [f[landmark_indices[1]][axis] for f in landmarks_data if f and len(f) > landmark_indices[1]])
                signals.append(signal1);
                signals.append(signal2)
            elif analysis_type == 'single_joint':
                signal1 = np.array(
                    [f[landmark_indices[0]][axis] for f in landmarks_data if f and len(f) > landmark_indices[0]])
                signal2 = np.array(
                    [f[landmark_indices[1]][axis] for f in landmarks_data if f and len(f) > landmark_indices[1]])
                min_len = min(len(signal1), len(signal2))
                if min_len > 0:
                    avg_signal = (signal1[:min_len] + signal2[:min_len]) / 2
                    signals.append(avg_signal)

            for signal in signals:
                if signal.size == 0: continue

                smoothed_signal = uniform_filter1d(signal, size=smoothing_size)

                # ▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼
                # [수정된 핵심 로직] 좌표계와 동작(peak/valley)에 따라 신호 처리
                # find_peaks는 항상 '최대값(봉우리)'을 찾음
                # 따라서, 최소값을 찾아야 하는 경우에만 신호를 뒤집어줌 (-1 곱하기)

                # 최소값을 찾아야 하는 경우:
                # 1. y축에서 peak = 물리적으로 가장 높은 지점 = y 좌표값이 가장 작은 지점
                # 2. x축에서 valley = 물리적으로 가장 왼쪽 지점 = x 좌표값이 가장 작은 지점
                if (axis == 'y' and profile['count_by'] == 'peaks') or \
                        (axis == 'x' and profile['count_by'] == 'valleys'):
                    signal_to_analyze = -smoothed_signal  # 신호 반전으로 최소값을 찾음
                else:
                    # 최대값을 찾아야 하는 경우 (신호를 그대로 사용):
                    # 1. y축에서 valley = 물리적으로 가장 낮은 지점 = y 좌표값이 가장 큰 지점
                    # 2. x축에서 peak = 물리적으로 가장 오른쪽 지점 = x 좌표값이 가장 큰 지점
                    signal_to_analyze = smoothed_signal
                # ▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲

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
                    output_data = {
                        "exercise": exercise_name, "type": data.get("type"), "pose": data.get("pose"),
                        "conditions": data.get("conditions"), "original_source_file": json_path,
                        "original_peak_frame": int(event_frame), "pose_landmarks": segment_landmarks
                    }
                    output_filename = f"{base_filename}-{rep_counter}.json"
                    output_path = os.path.join(output_folder, output_filename)
                    with open(output_path, 'w', encoding='utf-8') as f:
                        json.dump(output_data, f, indent=4, ensure_ascii=False)
                    rep_counter += 1

        except Exception as e:
            print(f"\n오류: '{json_path}' 파일 처리 중 문제 발생 - {e}")

    print(f"\n✅ 작업 완료! '{output_folder}' 폴더에 분할된 JSON 파일들이 저장되었습니다.")


if __name__ == '__main__':
    split_all_reps_by_profile(SOURCE_JSON_DIRECTORY, OUTPUT_DIRECTORY)