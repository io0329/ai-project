package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.PoseLandmark
import kotlin.math.abs
import kotlin.math.atan2

object AngleUtils {
    fun getAngle(p1: PoseLandmark, p2: PoseLandmark, p3: PoseLandmark): Double {
        // 🔥 [수정] position3D -> position (2D 좌표 사용)
        // 카메라 화면에 보이는 그대로 각도를 계산합니다.
        val p1x = p1.position.x.toDouble()
        val p1y = p1.position.y.toDouble()
        val p2x = p2.position.x.toDouble()
        val p2y = p2.position.y.toDouble()
        val p3x = p3.position.x.toDouble()
        val p3y = p3.position.y.toDouble()

        val angleRad = atan2(p3y - p2y, p3x - p2x) - atan2(p1y - p2y, p1x - p2x)
        var angleDeg = Math.toDegrees(angleRad)

        angleDeg = abs(angleDeg)
        if (angleDeg > 180) {
            angleDeg = 360 - angleDeg
        }
        return angleDeg
    }
}