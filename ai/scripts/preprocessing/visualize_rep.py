import os
import json
import cv2
import numpy as np

# --- 1. 설정: 확인하고 싶은 '운동 1회' JSON 파일 경로 ---
# 3번 코드가 생성한 'features' 폴더 안의 파일 중 하나를 선택하세요.
# 예: "../data/features/사이드_런지/사이드_런지_1-1.json"
TARGET_REP_JSON = "../../data/features/사이드_런지/사이드_런지_1-1.json"

# --- 2. MediaPipe 랜드마크 연결 정보 (스켈레톤 그리기용) ---
CONNECTIONS = [
    (11, 12), (12, 14), (14, 16), (16, 18), (16, 20), (16, 22), (18, 20),
    (11, 13), (13, 15), (15, 17), (15, 19), (15, 21), (17, 19),
    (11, 23), (12, 24), (23, 24),
    (23, 25), (25, 27), (27, 29), (27, 31), (29, 31),
    (24, 26), (26, 28), (28, 30), (28, 32), (30, 32)
]


def draw_landmarks(image, landmarks_list):
    """
    검은색 이미지(image) 위에 랜드마크(landmarks_list)를 그립니다.
    """
    h, w, _ = image.shape

    # 랜드마크가 없으면(빈 프레임) 그냥 반환
    if not landmarks_list or len(landmarks_list) < 33:
        return image

    # 1. 점 그리기 (관절)
    points = []
    for lm in landmarks_list:
        # MediaPipe 좌표(0~1)를 이미지 픽셀 좌표(0~w, 0~h)로 변환
        # z값은 무시하고 x, y만 사용
        x, y = int(lm['x'] * w), int(lm['y'] * h)
        points.append((x, y))
        cv2.circle(image, (x, y), 3, (0, 255, 0), -1)  # 녹색 점

    # 2. 선 그리기 (뼈대)
    for conn in CONNECTIONS:
        start_idx, end_idx = conn
        if start_idx < len(points) and end_idx < len(points):
            cv2.line(image, points[start_idx], points[end_idx], (255, 0, 0), 1)  # 파란색 선

    return image


def visualize_rep_animation(json_path):
    if not os.path.exists(json_path):
        print(f"오류: 파일을 찾을 수 없습니다. {json_path}")
        print("TARGET_REP_JSON 경로를 수정해주세요.")
        return

    with open(json_path, 'r', encoding='utf-8') as f:
        data = json.load(f)

    # 3번 코드의 출력물에서 'pose_landmarks' 리스트를 가져옴
    rep_landmarks_frames = data.get("pose_landmarks", [])

    if not rep_landmarks_frames:
        print("오류: 'pose_landmarks' 데이터가 없습니다.")
        return

    print(f"운동: {data.get('exercise')}")
    print(f"총 프레임 수: {len(rep_landmarks_frames)} (window_radius * 2 + 1)")
    print("애니메이션을 시작합니다. (ESC 키를 누르면 종료)")

    frame_idx = 0
    while True:
        # 1. 검은색 배경(캔버스) 생성
        canvas = np.zeros((500, 500, 3), dtype=np.uint8)

        # 2. 현재 프레임의 랜드마크 가져오기
        current_frame_landmarks = rep_landmarks_frames[frame_idx]

        # 3. 캔버스에 스켈레톤 그리기
        draw_landmarks(canvas, current_frame_landmarks)

        # 4. 프레임 번호 표시
        cv2.putText(canvas, f"Frame: {frame_idx + 1} / {len(rep_landmarks_frames)}",
                    (10, 30), cv2.FONT_HERSHEY_SIMPLEX, 0.7, (255, 255, 255), 1)

        # 5. 화면에 표시
        cv2.imshow("Rep Animation", canvas)

        # 6. 다음 프레임으로 이동 (루프)
        frame_idx = (frame_idx + 1) % len(rep_landmarks_frames)

        # 7. 키 입력 대기 (100ms = 0.1초 딜레이)
        key = cv2.waitKey(100)
        if key == 27:  # ESC 키
            break

    cv2.destroyAllWindows()


if __name__ == '__main__':
    visualize_rep_animation(TARGET_REP_JSON)