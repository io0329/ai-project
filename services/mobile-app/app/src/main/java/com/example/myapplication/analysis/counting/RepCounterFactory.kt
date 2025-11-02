package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.PoseLandmark

object RepCounterFactory {

    fun create(exerciseName: String): RepCounter {
        val L_SHOULDER = PoseLandmark.LEFT_SHOULDER
        val R_SHOULDER = PoseLandmark.RIGHT_SHOULDER
        val L_ELBOW = PoseLandmark.LEFT_ELBOW
        val R_ELBOW = PoseLandmark.RIGHT_ELBOW
        val L_WRIST = PoseLandmark.LEFT_WRIST
        val R_WRIST = PoseLandmark.RIGHT_WRIST
        val L_HIP = PoseLandmark.LEFT_HIP
        val R_HIP = PoseLandmark.RIGHT_HIP
        val L_KNEE = PoseLandmark.LEFT_KNEE
        val R_KNEE = PoseLandmark.RIGHT_KNEE
        val L_ANKLE = PoseLandmark.LEFT_ANKLE
        val R_ANKLE = PoseLandmark.RIGHT_ANKLE

        // 15개 운동의 각도 기준 정의
        // (참고: LEFT/RIGHT는 한쪽만 추적하거나, 나중에 양쪽을 모두 추적하도록 로직 추가 가능)
        // (임계값(160, 90)은 테스트하며 조정 필요)
        return when (exerciseName) {

            // --- 굴곡(Flexion) 카운터 ---

            "푸시업", "니푸쉬업" -> // 팔꿈치 각도
                FlexionRepCounter(L_SHOULDER, L_ELBOW, L_WRIST, 160.0, 90.0)

            "굿모닝" -> // 엉덩이 각도 (상체 숙이기)
                FlexionRepCounter(L_SHOULDER, L_HIP, L_KNEE, 170.0, 100.0)

            "크런치" -> // 복부 각도 (어깨-엉덩이-무릎)
                FlexionRepCounter(L_SHOULDER, L_HIP, L_KNEE, 170.0, 140.0)

            "크로스 런지", "사이드 런지", "스텝 백워드 다이나믹 런지", "스텝 포워드 다이나믹 런지" -> // 무릎 각도
                FlexionRepCounter(L_HIP, L_KNEE, L_ANKLE, 160.0, 100.0)

            "라잉 레그 레이즈" -> // 엉덩이 각도 (다리 들기)
                FlexionRepCounter(L_SHOULDER, L_HIP, L_ANKLE, 170.0, 90.0)

            "스탠딩 니업", "바이시클 크런치", "스탠딩 사이드 크런치" ->
                AlternatingFlexionCounter(
                    lHip = L_HIP, lKnee = L_KNEE, lAnkle = L_ANKLE, // Left
                    rHip = R_HIP, rKnee = R_KNEE, rAnkle = R_ANKLE, // Right
                    startAngle = 170.0, // 폄
                    midAngle = 60.0     // 굽힘
                )
            "시저 크로스" -> // (이 운동은 두 다리가 교차하므로 별도 로직 필요, 일단 레그레이즈와 동일하게)
                FlexionRepCounter(L_SHOULDER, L_HIP, L_ANKLE, 170.0, 130.0)

            // --- 신전(Extension) 카운터 ---

            "Y - Exercise" -> // 어깨 각도 (팔 들기)
                ExtensionRepCounter(L_ELBOW, L_SHOULDER, L_HIP, 30.0, 70.0) // (시작 30도, 최대 70도 가정)

            "힙 쓰러스트" -> // 엉덩이 각도 (엉덩이 들기)
                ExtensionRepCounter(L_KNEE, L_HIP, L_SHOULDER, 120.0, 160.0) // (시작 120도, 최대 160도)


            else -> throw IllegalArgumentException("Unknown exercise name: $exerciseName")
        }
    }
}