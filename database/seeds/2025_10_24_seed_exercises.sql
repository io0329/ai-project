INSERT INTO exercises (name, category, description, price_mileage, sample_video_url)
VALUES
(
    '스탠딩 니업 (Standing Knee Up)', 
    'STAND', 
    '중요부위: 무릎 (Landmarks: 25, 26)\n인식방법: 양쪽 무릎의 Y축(상하) 움직임을 추적하여, 번갈아 올라오는 무릎의 가장 높은 지점(peak)을 1회로 인식합니다.', 
    NULL, 
    'https://example.com/videos/standing_knee_up.mp4'),

(
    'Y - Exercise', 
    'LIE', 
    '중요부위: 어깨 (Landmarks: 11, 12)\n인식방법: 양쪽 어깨 중심점의 Y축(상하) 움직임을 추적하여, 팔을 들어 올렸을 때 어깨가 가장 높은 지점(peak)에 도달하는 순간을 1회로 인식합니다.', 
    150, 
    'https://example.com/videos/y_exercise.mp4'),

(
    '니푸쉬업 (Knee Push-up)', 
    'LIE', 
    '중요부위: 어깨 (Landmarks: 11, 12)\n인식방법: 양쪽 어깨 중심점의 Y축(상하) 움직임을 추적하여, 상체가 바닥으로 가장 가까워지는 가장 낮은 지점(valley)을 1회로 인식합니다.', 
    100, 
    'https://example.com/videos/knee_pushup.mp4'),

(
    '굿모닝', 
    'STAND', 
    '중요부위: 어깨 (Landmarks: 11, 12)\n인식방법: 양쪽 어깨 중심점의 Y축(상하) 움직임을 추적하여, 상체를 숙였을 때 가장 낮은 지점(valley)에 도달하는 순간을 1회로 인식합니다.', 
    100, 
    'https://example.com/videos/good_morning.mp4'),

(
    '푸시업 (Push-up)', 
    'LIE', 
    '중요부위: 어깨 (Landmarks: 11, 12)\n인식방법: 양쪽 어깨 중심점의 Y축(상하) 움직임을 추적하여, 상체가 가장 낮아지는 지점(valley)을 1회로 인식합니다.', 
    200, 'https://example.com/videos/pushup.mp4'),

(
    '힙쓰러스트 (Hip Thrust)', 
    'LIE', 
    '중요부위: 골반 (Landmarks: 23, 24)\n인식방법: 양쪽 골반 중심점의 Y축(상하) 움직임을 추적하여, 엉덩이를 가장 높이 들어 올렸을 때의 정점(peak)을 1회로 인식합니다.', 
    100, 'https://example.com/videos/hip_thrust.mp4'),

(
    '시저크로스 (Scissor Cross)', 
    'LIE', 
    '중요부위: 발목 (Landmarks: 27, 28)\n인식방법: 양쪽 발목의 Y축(상하) 움직임을 추적하여, 다리가 번갈아 올라올 때 각각의 가장 높은 지점(peak)을 1회로 인식합니다.', 
    150, 
    'https://example.com/videos/scissor_cross.mp4'),

(
    '바이시클 크런치 (Bicycle Crunch)', 
    'LIE', 
    '중요부위: 무릎 (Landmarks: 25, 26)\n인식방법: 양쪽 무릎의 Y축(상하) 움직임을 추적하여, 무릎을 가슴 쪽으로 당겼을 때의 가장 높은 지점(peak)을 1회로 인식합니다.', 
    200, 
    'https://example.com/videos/bicycle_crunch.mp4'),

(
    '크런치 (Crunch)', 
    'LIE', 
    '중요부위: 어깨 (Landmarks: 11, 12)\n인식방법: 양쪽 어깨 중심점의 Y축(상하) 움직임을 추적하여, 상체를 들어 올렸을 때의 가장 높은 지점(peak)을 1회로 인식합니다.', 
    NULL, 
    'https://example.com/videos/crunch.mp4'),

(
    '크로스 런지 (Cross Lunge)', 
    'STAND', 
    '중요부위: 골반 (Landmarks: 23, 24)\n인식방법: 양쪽 골반 중심점의 Y축(상하) 움직임을 추적하여, 몸을 낮췄을 때의 가장 낮은 지점(valley)을 1회로 인식합니다.', 
    150, 
    'https://example.com/videos/cross_lunge.mp4'),
    
(
    '사이드 런지 (Side Lunge)', 
    'STAND', 
    '중요부위: 골반 (Landmarks: 23, 24)\n인식방법: 양쪽 골반 중심점의 Y축(상하) 움직임을 추적하여, 몸을 옆으로 낮췄을 때의 가장 낮은 지점(valley)을 1회로 인식합니다.', 
    150, 
    'https://example.com/videos/side_lunge.mp4'),
    
(
    '스텝 백워드 다이나믹 런지 (Step Backward Dynamic Lunge)', 
    'STAND', 
    '중요부위: 골반 (Landmarks: 23, 24)\n인식방법: 양쪽 골반 중심점의 Y축(상하) 움직임을 추적하여, 몸을 낮췄을 때의 가장 낮은 지점(valley)을 1회로 인식합니다.', 
    200, 
    'https://example.com/videos/step_backward_lunge.mp4'),

(
    '스텝 포워드 다이나믹 런지 (Step Forward Dynamic Lunge)', 
    'STAND', 
    '중요부위: 골반 (Landmarks: 23, 24)\n인식방법: 양쪽 골반 중심점의 Y축(상하) 움직임을 추적하여, 몸을 낮췄을 때의 가장 낮은 지점(valley)을 1회로 인식합니다.', 
    200, 
    'https://example.com/videos/step_forward_lunge.mp4'),

(
    '스탠딩 사이드 크런치 (Standing Side Crunch)', 
    'STAND', 
    '중요부위: 무릎 (Landmarks: 25, 26)\n인식방법: 양쪽 무릎의 Y축(상하) 움직임을 추적하여, 옆구리를 수축하며 무릎을 들어 올렸을 때의 가장 높은 지점(peak)을 1회로 인식합니다.', 
    100, 
    'https://example.com/videos/standing_side_crunch.mp4'),

(
    '라잉 레그 레이즈 (Lying Leg Raise)', 
    'LIE', 
    '중요부위: 발목 (Landmarks: 27, 28)\n인식방법: 양쪽 발목 중심점의 Y축(상하) 움직임을 추적하여, 다리를 들어 올렸을 때의 가장 높은 지점(peak)을 1회로 인식합니다.', 
    150, 
    'https://example.com/videos/lying_leg_raise.mp4')
;
