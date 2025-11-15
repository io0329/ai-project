import os
import json
import cv2
import numpy as np
import matplotlib.pyplot as plt
# --- 1. 설정: 확인하고 싶은 '운동 1회' JSON 파일 경로 ---
# 3번 코드가 생성한 'features' 폴더 안의 파일 중 하나를 선택하세요.
# 예: "../data/features/사이드_런지/사이드_런지_1-1.json"
TARGET_REP_JSON = "../../data/raw/사이드_런지/사이드_런지_1.json"

# --- 2. 분석할 관절 설정 (사이드 런지용) ---
# 왼쪽 다리: [23(엉덩이), 25(무릎), 27(발목)]
# 오른쪽 다리: [24, 26, 28]
TARGET_LANDMARKS = [23, 25, 27]


def calculate_angle(a, b, c):
    """세 점 사이의 각도 계산"""
    a = np.array(a)
    b = np.array(b)
    c = np.array(c)
    radians = np.arctan2(c[1] - b[1], c[0] - b[0]) - np.arctan2(a[1] - b[1], a[0] - b[0])
    angle = np.abs(radians * 180.0 / np.pi)
    if angle > 180.0: angle = 360 - angle
    return angle


def analyze_rep():
    with open(TARGET_REP_JSON, 'r', encoding='utf-8') as f:
        data = json.load(f)

    landmarks_data = data.get("pose_landmarks", [])
    if not landmarks_data:
        print("데이터가 비어있습니다.")
        return

    exercise_name = data.get('exercise', 'Unknown')
    print(f"분석 대상: {exercise_name} (총 {len(landmarks_data)} 프레임)")

    # 데이터 추출
    x_movements = []  # 엉덩이의 X좌표 변화
    y_movements = []  # 엉덩이의 Y좌표 변화
    angles = []  # 무릎 각도 변화

    hip_idx, knee_idx, ankle_idx = TARGET_LANDMARKS

    for frame in landmarks_data:
        # 1. 좌표 추출 (엉덩이 기준)
        hip = frame[hip_idx]
        knee = frame[knee_idx]
        ankle = frame[ankle_idx]

        x_movements.append(hip['x'])
        y_movements.append(hip['y'])

        # 2. 각도 계산
        p1 = [hip['x'], hip['y']]
        p2 = [knee['x'], knee['y']]
        p3 = [ankle['x'], ankle['y']]
        angles.append(calculate_angle(p1, p2, p3))

    # --- 그래프 그리기 ---
    fig, ax1 = plt.subplots(figsize=(10, 6))

    # X축 (프레임 시간)
    frames = range(len(landmarks_data))

    # 그래프 1: 각도 (빨간색 실선) - 왼쪽 Y축 사용
    color = 'tab:red'
    ax1.set_xlabel('Frame Index (Time)')
    ax1.set_ylabel('Knee Angle (Degree)', color=color)
    ax1.plot(frames, angles, color=color, marker='o', label='Knee Angle')
    ax1.tick_params(axis='y', labelcolor=color)
    ax1.grid(True)

    # 그래프 2: X좌표 이동 (파란색 점선) - 오른쪽 Y축 사용
    ax2 = ax1.twinx()
    color = 'tab:blue'
    ax2.set_ylabel('Hip X Position', color=color)
    ax2.plot(frames, x_movements, color=color, linestyle='--', label='Hip X-Axis')
    ax2.tick_params(axis='y', labelcolor=color)

    # 중앙선 표시 (여기가 Peak/Valley 지점)
    center_frame = len(frames) // 2
    plt.axvline(x=center_frame, color='green', linestyle=':', label='Detected Center')

    plt.title(f"Analysis: {exercise_name}\n(File: {TARGET_REP_JSON.split('/')[-1]})")
    fig.tight_layout()
    plt.show()


if __name__ == '__main__':
    analyze_rep()