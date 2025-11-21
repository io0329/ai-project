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

        return when (exerciseName) {

            // --- 1. Symmetrical - Flexion ---

            "푸시업", "니푸쉬업" ->
                SymmetricalFlexionCounter(
                    L_SHOULDER, L_ELBOW, L_WRIST,
                    R_SHOULDER, R_ELBOW, R_WRIST,
                    150.0, 100.0) // 160/90 -> 150/100 (덜 펴고 덜 굽혀도 인정)

            "굿모닝" ->
                SymmetricalFlexionCounter(
                    L_SHOULDER, L_HIP, L_KNEE,
                    R_SHOULDER, R_HIP, R_KNEE,
                    160.0, 120.0) // 170/100 -> 160/120

            "크런치" ->
                SymmetricalFlexionCounter(
                    L_SHOULDER, L_HIP, L_KNEE,
                    R_SHOULDER, R_HIP, R_KNEE,
                    160.0, 135.0) // 170/130 -> 160/135

            "라잉 레그 레이즈" ->
                SymmetricalFlexionCounter(
                    L_SHOULDER, L_HIP, L_ANKLE,
                    R_SHOULDER, R_HIP, R_ANKLE,
                    150.0, 110.0) // 170/90 -> 150/110 (다리 덜 내려도/덜 들어도 됨)


            // --- 2. Symmetrical - Extension ---

            "Y - Exercise" ->
                SymmetricalExtensionCounter(
                    L_ELBOW, L_SHOULDER, L_HIP,
                    R_ELBOW, R_SHOULDER, R_HIP,
                    40.0, 60.0) // 30/70 -> 40/60 (범위 축소로 인식률 상승)

            "힙쓰러스트" ->
                SymmetricalExtensionCounter(
                    L_KNEE, L_HIP, L_SHOULDER,
                    R_KNEE, R_HIP, R_SHOULDER,
                    130.0, 150.0) // 120/160 -> 130/150


            // --- 3. Alternating - Flexion ---

            // ⭐️ [핵심 수정] 스탠딩 니업 기준 대폭 완화
            "스탠딩 니업", "바이시클 크런치", "스탠딩 사이드 크런치" ->
                AlternatingFlexionCounter(
                    L_HIP, L_KNEE, L_ANKLE,
                    R_HIP, R_KNEE, R_ANKLE,
                    155.0, 90.0) // Start: 155(대충 펴도 됨), Mid: 90(골반 높이까지만)

            "크로스 런지", "사이드 런지", "스텝 백워드 다이나믹 런지", "스텝 포워드 다이나믹 런지" ->
                AlternatingFlexionCounter(
                    L_HIP, L_KNEE, L_ANKLE,
                    R_HIP, R_KNEE, R_ANKLE,
                    155.0, 110.0) // 160/100 -> 155/110 (살짝만 앉아도 인정)

            "시저 크로스" ->
                AlternatingFlexionCounter(
                    L_SHOULDER, L_HIP, L_ANKLE,
                    R_SHOULDER, R_HIP, R_ANKLE,
                    150.0, 130.0) // 160/140 -> 150/130

            else -> throw IllegalArgumentException("Unknown exercise name: $exerciseName")
        }
    }
}