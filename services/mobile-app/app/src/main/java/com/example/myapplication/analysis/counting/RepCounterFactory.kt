package com.example.myapplication.analysis.counting
import com.google.mlkit.vision.pose.PoseLandmark

object RepCounterFactory {

    fun create(exerciseName: String): RepCounter {
        // 랜드마크 ID 정의 (가독성)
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

        // --- 새로운 기준 적용 ---
        // 1. Symmetrical: 양쪽 평균 각도 사용 (푸시업, 굿모닝, 힙쓰러스트 등)
        // 2. Alternating: 양쪽 교차 감지 (니업, 런지, 바이시클 크런치 등)

        return when (exerciseName) {

            // --- 1. Symmetrical - Flexion (대칭 굴곡) ---

            "푸시업", "니푸쉬업" -> // 팔꿈치 각도
                SymmetricalFlexionCounter(
                    L_SHOULDER, L_ELBOW, L_WRIST, // Left
                    R_SHOULDER, R_ELBOW, R_WRIST, // Right
                    160.0, 90.0) // 폄(Start), 굽힘(Mid)

            "굿모닝" -> // 엉덩이 각도 (상체 숙이기)
                SymmetricalFlexionCounter(
                    L_SHOULDER, L_HIP, L_KNEE, // Left
                    R_SHOULDER, R_HIP, R_KNEE, // Right
                    170.0, 100.0)

            "크런치" -> // 복부 각도 (어깨-엉덩이-무릎)
                SymmetricalFlexionCounter(
                    L_SHOULDER, L_HIP, L_KNEE, // Left
                    R_SHOULDER, R_HIP, R_KNEE, // Right
                    170.0, 130.0) // 140.0 -> 130.0 (좀 더 깊게)

            "라잉 레그 레이즈" -> // 엉덩이 각도 (다리 들기)
                SymmetricalFlexionCounter(
                    L_SHOULDER, L_HIP, L_ANKLE, // Left
                    R_SHOULDER, R_HIP, R_ANKLE, // Right
                    170.0, 90.0) // 170(누움) -> 90(다리 듦)


            // --- 2. Symmetrical - Extension (대칭 신전) ---

            "Y - Exercise" -> // 어깨 각도 (팔 들기)
                SymmetricalExtensionCounter(
                    L_ELBOW, L_SHOULDER, L_HIP, // Left
                    R_ELBOW, R_SHOULDER, R_HIP, // Right
                    30.0, 70.0) // 30(내림) -> 70(듦)

            "힙 쓰러스트" -> // 엉덩이 각도 (엉덩이 들기)
                SymmetricalExtensionCounter(
                    L_KNEE, L_HIP, L_SHOULDER, // Left
                    R_KNEE, R_HIP, R_SHOULDER, // Right
                    120.0, 160.0) // 120(앉음) -> 160(폄)


            // --- 3. Alternating - Flexion (교차 굴곡) ---

            "스탠딩 니업", "바이시클 크런치", "스탠딩 사이드 크런치" ->
                AlternatingFlexionCounter(
                    L_HIP, L_KNEE, L_ANKLE, // Left
                    R_HIP, R_KNEE, R_ANKLE, // Right
                    170.0, 60.0) // 폄(Start), 굽힘(Mid)

            // [수정] 런지 계열은 모두 교차 운동(Alternating)으로 변경
            "크로스 런지", "사이드 런지", "스텝 백워드 다이나믹 런지", "스텝 포워드 다이나믹 런지" ->
                AlternatingFlexionCounter(
                    L_HIP, L_KNEE, L_ANKLE, // Left
                    R_HIP, R_KNEE, R_ANKLE, // Right
                    160.0, 100.0) // 폄(Start), 굽힘(Mid)

            // [수정] 시저 크로스는 교차 레그레이즈와 유사하게 변경
            "시저 크로스" ->
                AlternatingFlexionCounter(
                    L_SHOULDER, L_HIP, L_ANKLE, // Left
                    R_SHOULDER, R_HIP, R_ANKLE, // Right
                    160.0, 140.0) // 160(내림) -> 140(살짝 듦)

            else -> throw IllegalArgumentException("Unknown exercise name: $exerciseName")
        }
    }
}