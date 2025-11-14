package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.PoseLandmark
import kotlin.math.abs
import kotlin.math.atan2

object AngleUtils {
    fun getAngle(p1: PoseLandmark, p2: PoseLandmark, p3: PoseLandmark): Double {
        // 🔥 [수정] .position -> .position3D
        val p1x = p1.position3D.x.toDouble()
        val p1y = p1.position3D.y.toDouble()
        val p2x = p2.position3D.x.toDouble()
        val p2y = p2.position3D.y.toDouble()
        val p3x = p3.position3D.x.toDouble()
        val p3y = p3.position3D.y.toDouble()
        // Z값(p1.position3D.z)은 각도 계산에 사용되지 않으므로 2D 각도 계산은 동일합니다.

        val angleRad = atan2(p1y - p2y, p1x - p2x) - atan2(p3y - p2y, p3x - p2x)
        var angleDeg = Math.toDegrees(angleRad)

        angleDeg = abs(angleDeg)
        if (angleDeg > 180) {
            angleDeg = 360 - angleDeg
        }
        return angleDeg
    }
}