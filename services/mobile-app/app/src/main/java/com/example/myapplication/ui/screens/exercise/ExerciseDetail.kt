package com.example.myapplication.data

import androidx.annotation.DrawableRes
import com.example.myapplication.R
data class ExerciseDetail(
    val name: String,
    val englishName: String,
    val category: String,
    val targetMuscles: List<String>,
    val description: String,
    val benefits: List<String>,
    val instructions: List<String>,
    val cautions: List<String>,
    val aiRecognition: AIRecognitionInfo,
    @DrawableRes val imageResId: Int? = null  // ✅ 이미지 리소스 ID 추가
)

data class AIRecognitionInfo(
    val keyLandmarks: String,
    val landmarkNumbers: String,
    val recognitionMethod: String,
    val detectionType: String // "peak" or "valley"
)

object ExerciseDetailRepository {
    private val exerciseDetails = mapOf(
        "스탠딩 니업" to ExerciseDetail(
            name = "스탠딩 니업",
            englishName = "Standing Knee Up",
            category = "선 자세",
            targetMuscles = listOf("대퇴사두근", "고관절 굴곡근", "복근", "코어"),
            description = "서서 무릎을 번갈아 가슴 높이까지 올리는 운동으로, 하체 근력과 심폐 지구력을 동시에 향상시키는 유산소 운동입니다.",
            benefits = listOf(
                "하체 근력 강화 (특히 대퇴사두근)",
                "고관절 유연성 향상",
                "코어 안정성 증가",
                "심폐 지구력 향상",
                "균형 감각 개선"
            ),
            instructions = listOf(
                "똑바로 서서 발을 어깨 너비로 벌립니다",
                "코어에 힘을 주고 가슴을 펴고 시선은 정면을 향합니다",
                "한쪽 무릎을 가슴 높이까지 들어 올립니다",
                "무릎이 90도 각도가 되도록 합니다",
                "천천히 발을 내려 시작 자세로 돌아갑니다",
                "반대쪽 무릎도 같은 방법으로 올립니다"
            ),
            cautions = listOf(
                "상체가 앞으로 기울어지지 않도록 주의하세요",
                "무릎을 올릴 때 반동을 사용하지 마세요",
                "허리나 무릎에 통증이 있다면 높이를 낮춰서 실시하세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "무릎",
                landmarkNumbers = "25, 26",
                recognitionMethod = "양쪽 무릎의 Y축 움직임을 추적하여, 번갈아 올라오는 무릎의 가장 높은 지점을 1회로 인식",
                detectionType = "peak"
            ),
            imageResId = R.drawable.exercise_standing_knee_up  // ✅ 이미지 추가
        ),

        "Y - Exercise" to ExerciseDetail(
            name = "Y - Exercise",
            englishName = "Y - Exercise",
            category = "엎드린 자세",
            targetMuscles = listOf("승모근 하부", "어깨 후면", "등 전체"),
            description = "엎드려서 팔을 Y자 형태로 들어 올리는 운동으로, 등 상부와 어깨 후면 근육을 강화하여 자세를 교정하는 운동입니다.",
            benefits = listOf(
                "등 상부 근력 강화",
                "어깨 안정성 향상",
                "거북목 및 라운드 숄더 개선",
                "자세 교정 효과"
            ),
            instructions = listOf(
                "바닥에 엎드려 양팔을 Y자 형태로 뻗습니다",
                "날개뼈를 등 중앙으로 모으면서 양팔을 들어 올립니다",
                "최고점에서 1-2초간 정지합니다",
                "천천히 팔을 내려 시작 자세로 돌아갑니다"
            ),
            cautions = listOf(
                "팔을 너무 높이 들어 올리려 하지 마세요",
                "목에 힘이 들어가지 않도록 주의하세요",
                "허리가 과도하게 꺾이지 않도록 코어에 힘을 유지하세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "어깨",
                landmarkNumbers = "11, 12",
                recognitionMethod = "양쪽 어깨 중심점의 Y축 움직임을 추적하여, 팔을 들어 올렸을 때 가장 높은 지점을 1회로 인식",
                detectionType = "peak"
            ),
            imageResId = R.drawable.exercise_y_exercise  // ✅ 이미지 추가
        ),

        "니푸쉬업" to ExerciseDetail(
            name = "니푸쉬업",
            englishName = "Knee Push-up",
            category = "엎드린 자세",
            targetMuscles = listOf("가슴 근육", "삼두근", "전면 어깨", "코어"),
            description = "무릎을 바닥에 대고 실시하는 변형 푸시업으로, 일반 푸시업보다 부담이 적어 초보자에게 적합한 상체 운동입니다.",
            benefits = listOf(
                "상체 근력 강화 (가슴, 팔, 어깨)",
                "푸시업을 위한 기초 체력 향상",
                "코어 안정성 증가"
            ),
            instructions = listOf(
                "무릎을 바닥에 대고 손은 어깨보다 약간 넓게 바닥에 댑니다",
                "무릎부터 머리까지 일직선을 유지합니다",
                "팔꿈치를 구부려 가슴이 바닥에 가까워질 때까지 내려갑니다",
                "가슴과 삼두근에 힘을 주며 몸을 밀어 올립니다"
            ),
            cautions = listOf(
                "엉덩이가 너무 올라가거나 처지지 않도록 일직선을 유지하세요",
                "목이 앞으로 나오지 않도록 중립 자세를 유지하세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "어깨",
                landmarkNumbers = "11, 12",
                recognitionMethod = "양쪽 어깨 중심점의 Y축 움직임을 추적하여, 상체가 가장 낮아지는 지점을 1회로 인식",
                detectionType = "valley"
            ),
            imageResId = R.drawable.exercise_knee_pushup
        ),

        "굿모닝" to ExerciseDetail(
            name = "굿모닝",
            englishName = "Good Morning",
            category = "선 자세",
            targetMuscles = listOf("햄스트링", "둔근", "척추 기립근", "코어"),
            description = "인사하듯 상체를 숙이는 동작으로, 후면 사슬(햄스트링, 둔근, 허리)을 강화하는 운동입니다.",
            benefits = listOf(
                "햄스트링 강화 및 유연성 향상",
                "둔근 강화",
                "허리 주변 근육 강화",
                "자세 개선"
            ),
            instructions = listOf(
                "발을 어깨 너비로 벌리고 똑바로 섭니다",
                "무릎을 약간 구부린 상태를 유지합니다",
                "엉덩이를 뒤로 빼면서 상체를 앞으로 숙입니다",
                "둔근과 햄스트링에 힘을 주며 상체를 들어 올립니다"
            ),
            cautions = listOf(
                "등이 굽거나 둥글게 말리지 않도록 주의하세요",
                "허리만 굽히지 말고 엉덩이를 뒤로 빼는 동작으로 실시하세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "어깨",
                landmarkNumbers = "11, 12",
                recognitionMethod = "양쪽 어깨 중심점의 Y축 움직임을 추적하여, 상체를 숙였을 때 가장 낮은 지점을 1회로 인식",
                detectionType = "valley"
            ),
            imageResId = R.drawable.exercise_good_morning
        ),

        "푸시업" to ExerciseDetail(
            name = "푸시업",
            englishName = "Push-up",
            category = "엎드린 자세",
            targetMuscles = listOf("가슴 근육", "삼두근", "전면 어깨", "코어"),
            description = "가장 기본적이고 효과적인 상체 근력 운동으로, 체중을 이용하여 가슴, 팔, 어깨를 강화하는 복합 운동입니다.",
            benefits = listOf(
                "상체 전반적인 근력 강화",
                "가슴 근육 발달",
                "코어 안정성 증가",
                "장비 없이 어디서나 가능"
            ),
            instructions = listOf(
                "플랭크 자세로 시작합니다",
                "손은 어깨보다 약간 넓게 바닥에 댑니다",
                "팔꿈치를 구부려 가슴이 바닥에 거의 닿을 때까지 내려갑니다",
                "가슴과 팔에 힘을 주며 폭발적으로 밀어 올립니다"
            ),
            cautions = listOf(
                "엉덩이가 처지거나 들리지 않도록 코어에 힘을 유지하세요",
                "목이 앞으로 빠지지 않도록 중립 자세를 유지하세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "어깨",
                landmarkNumbers = "11, 12",
                recognitionMethod = "양쪽 어깨 중심점의 Y축 움직임을 추적하여, 상체가 가장 낮아지는 지점을 1회로 인식",
                detectionType = "valley"
            ),
            imageResId = R.drawable.exercise_pushup
        ),

        "힙쓰러스트" to ExerciseDetail(
            name = "힙쓰러스트",
            englishName = "Hip Thrust",
            category = "누운 자세",
            targetMuscles = listOf("대둔근", "중둔근", "햄스트링", "코어"),
            description = "바닥에 누워 골반을 들어 올리는 운동으로, 둔근을 집중적으로 강화하는 가장 효과적인 하체 운동 중 하나입니다.",
            benefits = listOf(
                "둔근 강화 (힙업 효과)",
                "하체 근력 향상",
                "허리 통증 완화",
                "자세 개선"
            ),
            instructions = listOf(
                "바닥에 누워 무릎을 구부리고 발을 엉덩이 너비로 벌립니다",
                "둔근에 힘을 주며 골반을 천장을 향해 들어 올립니다",
                "어깨부터 무릎까지 일직선을 만듭니다",
                "천천히 골반을 내려 시작 자세로 돌아갑니다"
            ),
            cautions = listOf(
                "허리를 과도하게 젖히지 마세요",
                "무릎이 안쪽으로 모이지 않도록 주의하세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "골반",
                landmarkNumbers = "23, 24",
                recognitionMethod = "양쪽 골반 중심점의 Y축 움직임을 추적하여, 엉덩이를 가장 높이 들어 올렸을 때를 1회로 인식",
                detectionType = "peak"
            ),
            imageResId = R.drawable.exercise_hip_thrust
        ),

        "시저크로스" to ExerciseDetail(
            name = "시저크로스",
            englishName = "Scissor Cross",
            category = "누운 자세",
            targetMuscles = listOf("하복부", "장요근", "대퇴사두근", "코어"),
            description = "누워서 다리를 가위질하듯 교차하는 동작으로, 하복부와 고관절 굴곡근을 강화하는 복부 운동입니다.",
            benefits = listOf(
                "하복부 집중 강화",
                "고관절 굴곡근 강화",
                "코어 안정성 향상",
                "다리 근지구력 향상"
            ),
            instructions = listOf(
                "바닥에 누워 손은 엉덩이 옆이나 아래에 둡니다",
                "허리를 바닥에 밀착시킵니다",
                "양다리를 바닥에서 들어 올립니다 (30-45도)",
                "다리를 벌렸다가 교차하는 가위 동작을 반복합니다"
            ),
            cautions = listOf(
                "허리가 바닥에서 들리지 않도록 코어에 힘을 유지하세요",
                "다리를 너무 낮게 유지하면 허리에 무리가 갑니다"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "발목",
                landmarkNumbers = "27, 28",
                recognitionMethod = "양쪽 발목의 Y축 움직임을 추적하여, 다리가 번갈아 올라올 때 각각의 가장 높은 지점을 1회로 인식",
                detectionType = "peak"
            ),
            imageResId = R.drawable.exercise_scissor_cross
        ),

        "바이시클 크런치" to ExerciseDetail(
            name = "바이시클 크런치",
            englishName = "Bicycle Crunch",
            category = "누운 자세",
            targetMuscles = listOf("복직근", "복사근", "고관절 굴곡근", "코어"),
            description = "자전거 페달을 밟듯 다리와 상체를 동시에 움직이는 복부 운동으로, 복직근과 복사근을 동시에 자극하는 효과적인 운동입니다.",
            benefits = listOf(
                "복부 전체 근육 강화",
                "복사근(옆구리) 발달",
                "코어 회전 능력 향상",
                "칼로리 소모 효과"
            ),
            instructions = listOf(
                "바닥에 누워 손을 머리 뒤에 둡니다",
                "무릎을 90도로 구부려 들어 올립니다",
                "한쪽 다리를 펴면서 반대쪽 팔꿈치를 구부러진 무릎 쪽으로 돌립니다",
                "자전거 페달을 밟듯 리듬감 있게 교대로 실시합니다"
            ),
            cautions = listOf(
                "손으로 목을 당기지 마세요 (목 부상 위험)",
                "동작이 너무 빠르면 효과가 떨어집니다",
                "허리가 바닥에서 들리지 않도록 주의하세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "무릎",
                landmarkNumbers = "25, 26",
                recognitionMethod = "양쪽 무릎의 Y축 움직임을 추적하여, 무릎을 가슴 쪽으로 당겼을 때 가장 높은 지점을 1회로 인식",
                detectionType = "peak"
            ),
            imageResId = R.drawable.exercise_bicycle_crunch
        ),

        "크런치" to ExerciseDetail(
            name = "크런치",
            englishName = "Crunch",
            category = "누운 자세",
            targetMuscles = listOf("복직근", "상복부", "코어"),
            description = "가장 기본적인 복부 운동으로, 상체를 말아 올리는 동작을 통해 복직근을 집중적으로 자극하는 운동입니다.",
            benefits = listOf(
                "복직근 강화",
                "복부 근육 발달",
                "코어 안정성 향상",
                "자세 개선"
            ),
            instructions = listOf(
                "바닥에 누워 무릎을 구부리고 발을 바닥에 댑니다",
                "손은 가슴 앞에서 교차하거나 머리 뒤에 둡니다",
                "복부에 힘을 주며 상체를 천천히 들어 올립니다",
                "최고점에서 1초간 수축한 후 천천히 내려옵니다"
            ),
            cautions = listOf(
                "목을 손으로 당기지 마세요",
                "완전히 일어나지 말고 상체만 말아 올리세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "어깨",
                landmarkNumbers = "11, 12",
                recognitionMethod = "양쪽 어깨 중심점의 Y축 움직임을 추적하여, 상체를 들어 올렸을 때 가장 높은 지점을 1회로 인식",
                detectionType = "peak"
            ),
            imageResId = R.drawable.exercise_crunch
        ),

        "크로스 런지" to ExerciseDetail(
            name = "크로스 런지",
            englishName = "Cross Lunge",
            category = "선 자세",
            targetMuscles = listOf("대둔근", "중둔근", "대퇴사두근", "햄스트링"),
            description = "한쪽 다리를 대각선 뒤로 교차하여 내려가는 런지 변형 동작으로, 둔근과 허벅지 외측을 강화하는 운동입니다.",
            benefits = listOf(
                "둔근 강화 (특히 중둔근)",
                "허벅지 전체 근육 발달",
                "균형 능력 향상",
                "고관절 안정성 증가"
            ),
            instructions = listOf(
                "발을 어깨 너비로 벌리고 똑바로 섭니다",
                "한쪽 다리를 반대편 뒤 대각선으로 크게 내딛습니다",
                "양쪽 무릎을 구부려 몸을 낮춥니다",
                "앞발 뒤꿈치로 밀며 시작 자세로 돌아갑니다"
            ),
            cautions = listOf(
                "앞쪽 무릎이 발끝을 넘어가지 않도록 주의하세요",
                "상체를 곧게 펴고 앞으로 기울지 마세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "골반",
                landmarkNumbers = "23, 24",
                recognitionMethod = "양쪽 골반 중심점의 Y축 움직임을 추적하여, 몸을 낮췄을 때 가장 낮은 지점을 1회로 인식",
                detectionType = "valley"
            ),
            imageResId = R.drawable.exercise_cross_lunge
        ),

        "사이드 런지" to ExerciseDetail(
            name = "사이드 런지",
            englishName = "Side Lunge",
            category = "선 자세",
            targetMuscles = listOf("대둔근", "중둔근", "내전근", "대퇴사두근"),
            description = "옆으로 넓게 발을 내딛어 몸을 낮추는 운동으로, 하체 측면 근육과 고관절 유연성을 향상시키는 운동입니다.",
            benefits = listOf(
                "고관절 가동 범위 향상",
                "내전근(허벅지 안쪽) 강화",
                "둔근 발달",
                "측면 움직임 능력 향상"
            ),
            instructions = listOf(
                "발을 어깨 너비로 벌리고 섭니다",
                "한쪽 다리를 옆으로 크게 내딛습니다",
                "체중을 내딛은 다리로 옮기며 무릎을 구부립니다",
                "구부린 다리의 발뒤꿈치로 밀며 시작 자세로 돌아갑니다"
            ),
            cautions = listOf(
                "무릎이 발끝과 같은 방향을 향하도록 하세요",
                "상체를 곧게 유지하고 가슴을 펴세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "골반",
                landmarkNumbers = "23, 24",
                recognitionMethod = "양쪽 골반 중심점의 Y축 움직임을 추적하여, 몸을 옆으로 낮췄을 때 가장 낮은 지점을 1회로 인식",
                detectionType = "valley"
            ),
            imageResId = R.drawable.exercise_side_lunge
        ),

        "스텝 백워드 다이나믹 런지" to ExerciseDetail(
            name = "스텝 백워드 다이나믹 런지",
            englishName = "Step Backward Dynamic Lunge",
            category = "선 자세",
            targetMuscles = listOf("대퇴사두근", "대둔근", "햄스트링", "종아리"),
            description = "뒤로 발을 내딛었다가 다시 돌아오는 동적인 런지 운동으로, 하체 근력과 균형 능력을 동시에 향상시키는 운동입니다.",
            benefits = listOf(
                "하체 전체 근력 강화",
                "균형 및 안정성 향상",
                "기능적 움직임 패턴 개선",
                "심폐 지구력 향상"
            ),
            instructions = listOf(
                "발을 어깨 너비로 벌리고 똑바로 섭니다",
                "한쪽 다리를 뒤로 크게 내딛습니다",
                "양쪽 무릎을 구부려 몸을 낮춥니다",
                "앞발로 밀어내며 뒷다리를 들어 올려 시작 자세로 돌아갑니다"
            ),
            cautions = listOf(
                "앞쪽 무릎이 발끝을 넘지 않도록 주의하세요",
                "상체를 곧게 유지하고 앞으로 숙이지 마세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "골반",
                landmarkNumbers = "23, 24",
                recognitionMethod = "양쪽 골반 중심점의 Y축 움직임을 추적하여, 몸을 낮췄을 때 가장 낮은 지점을 1회로 인식",
                detectionType = "valley"
            ),
            imageResId = R.drawable.exercise_step_backward_lunge
        ),

        "스텝 포워드 다이나믹 런지" to ExerciseDetail(
            name = "스텝 포워드 다이나믹 런지",
            englishName = "Step Forward Dynamic Lunge",
            category = "선 자세",
            targetMuscles = listOf("대퇴사두근", "대둔근", "햄스트링", "종아리"),
            description = "앞으로 발을 내딛었다가 다시 돌아오는 동적인 런지 운동으로, 하체 근력과 폭발력을 향상시키는 운동입니다.",
            benefits = listOf(
                "하체 폭발력 향상",
                "대퇴사두근 집중 강화",
                "균형 능력 개선",
                "기능적 운동 능력 향상"
            ),
            instructions = listOf(
                "발을 어깨 너비로 벌리고 똑바로 섭니다",
                "한쪽 다리를 앞으로 크게 내딛습니다",
                "양쪽 무릎을 구부려 몸을 낮춥니다",
                "앞발로 강하게 밀어내며 시작 자세로 돌아갑니다"
            ),
            cautions = listOf(
                "앞쪽 무릎이 발끝을 넘어가지 않도록 주의하세요",
                "착지 시 무릎에 충격이 가지 않도록 부드럽게 내려오세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "골반",
                landmarkNumbers = "23, 24",
                recognitionMethod = "양쪽 골반 중심점의 Y축 움직임을 추적하여, 몸을 낮췄을 때 가장 낮은 지점을 1회로 인식",
                detectionType = "valley"
            ),
            imageResId = R.drawable.exercise_step_forward_lunge
        ),

        "스탠딩 사이드 크런치" to ExerciseDetail(
            name = "스탠딩 사이드 크런치",
            englishName = "Standing Side Crunch",
            category = "선 자세",
            targetMuscles = listOf("복사근", "복직근", "고관절 굴곡근", "중둔근"),
            description = "서서 한쪽 무릎과 팔꿈치를 옆으로 당겨 모으는 운동으로, 복사근(옆구리)을 강화하는 운동입니다.",
            benefits = listOf(
                "복사근(옆구리) 강화",
                "허리 라인 개선",
                "균형 능력 향상",
                "코어 회전 능력 개선"
            ),
            instructions = listOf(
                "발을 어깨 너비로 벌리고 섭니다",
                "손을 머리 뒤에 두거나 옆구리에 댑니다",
                "한쪽 무릎을 옆으로 들어 올립니다",
                "동시에 같은 쪽 팔꿈치를 무릎 쪽으로 내립니다"
            ),
            cautions = listOf(
                "상체가 앞으로 기울지 않도록 주의하세요",
                "반동을 사용하지 말고 복사근의 힘으로 움직이세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "무릎",
                landmarkNumbers = "25, 26",
                recognitionMethod = "양쪽 무릎의 Y축 움직임을 추적하여, 옆구리를 수축하며 무릎을 들어 올렸을 때 가장 높은 지점을 1회로 인식",
                detectionType = "peak"
            ),
            imageResId = R.drawable.exercise_standing_side_crunch
        ),

        "라잉 레그 레이즈" to ExerciseDetail(
            name = "라잉 레그 레이즈",
            englishName = "Lying Leg Raise",
            category = "누운 자세",
            targetMuscles = listOf("하복부", "장요근", "대퇴사두근", "코어"),
            description = "누워서 다리를 들어 올리는 운동으로, 하복부를 집중적으로 자극하는 고급 복부 운동입니다.",
            benefits = listOf(
                "하복부 집중 강화",
                "코어 전체 안정성 향상",
                "고관절 굴곡근 강화",
                "허리 안정성 증가"
            ),
            instructions = listOf(
                "바닥에 누워 다리를 쭉 펴고 손은 엉덩이 옆에 둡니다",
                "허리를 바닥에 밀착시킵니다",
                "복부에 힘을 주며 양다리를 천천히 들어 올립니다",
                "천천히 조절하며 다리를 내려 시작 자세로 돌아갑니다"
            ),
            cautions = listOf(
                "허리가 바닥에서 들리지 않도록 코어에 힘을 유지하세요",
                "다리를 내릴 때 너무 빠르게 떨어뜨리지 마세요"
            ),
            aiRecognition = AIRecognitionInfo(
                keyLandmarks = "발목",
                landmarkNumbers = "27, 28",
                recognitionMethod = "양쪽 발목 중심점의 Y축 움직임을 추적하여, 다리를 들어 올렸을 때 가장 높은 지점을 1회로 인식",
                detectionType = "peak"
            ),
            imageResId = R.drawable.exercise_lying_leg_raise
        )
    )

    fun getExerciseDetail(exerciseName: String): ExerciseDetail? {
        // 1차: 정확히 일치하는 이름 검색
        exerciseDetails[exerciseName]?.let { return it }

        // 2차: 괄호 제거 후 검색
        val normalizedName = exerciseName
            .replace(Regex("\\s*\\(.*?\\)"), "") // 괄호와 내용 제거
            .trim()

        exerciseDetails[normalizedName]?.let { return it }

        // 3차: 대소문자 무시하고 검색
        exerciseDetails.entries.find {
            it.key.equals(exerciseName, ignoreCase = true) ||
                    it.key.equals(normalizedName, ignoreCase = true)
        }?.value?.let { return it }

        // 4차: 부분 매칭 (공백 제거 후)
        val simplifiedName = normalizedName.replace(" ", "").lowercase()
        exerciseDetails.entries.find {
            it.key.replace(" ", "").lowercase() == simplifiedName
        }?.value?.let { return it }

        return null
    }
}