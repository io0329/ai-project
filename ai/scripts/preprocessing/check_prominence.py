import json
import numpy as np
import matplotlib.pyplot as plt
from scipy.signal import find_peaks
from scipy.ndimage import uniform_filter1d

# --- 설정: 분석할 JSON 파일 경로 ---
# 3번 코드로 생성된 파일 중 하나를 넣으세요.
TARGET_JSON = "../../data/features/사이드_런지/사이드_런지_1-1.json"

# 분석할 관절 (왼쪽 다리: 엉덩이-무릎-발목)
LANDMARKS_IDX = [23, 25, 27]


def calculate_angle(a, b, c):
    """세 점 사이의 각도 계산"""
    a = np.array(a)
    b = np.array(b)
    c = np.array(c)
    radians = np.arctan2(c[1] - b[1], c[0] - b[0]) - np.arctan2(a[1] - b[1], a[0] - b[0])
    angle = np.abs(radians * 180.0 / np.pi)
    if angle > 180.0: angle = 360 - angle
    return angle


def analyze_prominence():
    if not str(TARGET_JSON).endswith('.json'):
        print("JSON 파일을 지정해주세요.")
        return

    with open(TARGET_JSON, 'r', encoding='utf-8') as f:
        data = json.load(f)

    landmarks_data = data.get("pose_landmarks", [])
    if not landmarks_data:
        print("데이터가 비어있습니다.")
        return

    print(f"📂 파일 분석 중: {TARGET_JSON.split('/')[-1]}")

    # 1. 각도 신호 생성
    angles = []
    idx = LANDMARKS_IDX
    for frame in landmarks_data:
        p1 = [frame[idx[0]]['x'], frame[idx[0]]['y']]
        p2 = [frame[idx[1]]['x'], frame[idx[1]]['y']]
        p3 = [frame[idx[2]]['x'], frame[idx[2]]['y']]
        angles.append(calculate_angle(p1, p2, p3))

    signal = np.array(angles)

    # 2. 노이즈 제거 (Smoothing)
    # 3번 코드와 동일한 조건으로 맞추기 위해 스무딩 적용
    smoothing_size = 3
    if len(signal) >= smoothing_size:
        smoothed_signal = uniform_filter1d(signal, size=smoothing_size)
    else:
        smoothed_signal = signal

    # 3. 통계 분석
    max_angle = np.max(smoothed_signal)  # 서 있을 때 (예: 175도)
    min_angle = np.min(smoothed_signal)  # 앉았을 때 (예: 100도)
    dynamic_range = max_angle - min_angle  # 동작의 깊이 (예: 75도)

    print("-" * 40)
    print(f"📊 신호 분석 결과")
    print(f"  - 최대 각도 (Stand): {max_angle:.2f}도")
    print(f"  - 최소 각도 (Lunge): {min_angle:.2f}도")
    print(f"  - 동작 깊이 (Range): {dynamic_range:.2f}도")
    print("-" * 40)

    # 4. 추천값 계산
    # 동작 깊이의 40% ~ 50% 정도를 기준으로 잡으면 안전합니다.
    # 너무 낮으면(10%) 노이즈를 잡고, 너무 높으면(80%) 동작을 놓칩니다.
    recommend_low = dynamic_range * 0.4
    recommend_high = dynamic_range * 0.5

    print(f"✅ 추천 Prominence 설정값: {int(recommend_low)} ~ {int(recommend_high)}")
    print(f"   (현재 데이터 기준, {int(recommend_low)} 이상 움직여야 1회로 인정됨)")
    print("-" * 40)

    # 5. 시각화
    plt.figure(figsize=(10, 5))
    plt.plot(smoothed_signal, label='Smoothed Angle', color='red')
    plt.axhline(y=max_angle, color='gray', linestyle='--', alpha=0.5, label='Max')
    plt.axhline(y=min_angle, color='gray', linestyle='--', alpha=0.5, label='Min')
    plt.title(f"Signal Range Analysis\nDepth: {dynamic_range:.1f} deg -> Recommended Prominence: {int(recommend_low)}")
    plt.legend()
    plt.grid(True)
    plt.show()


if __name__ == '__main__':
    analyze_prominence()