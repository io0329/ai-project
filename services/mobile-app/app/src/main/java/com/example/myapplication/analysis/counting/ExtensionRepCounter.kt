// app/kotlin+java/com/example/myapplication/analysis/counting/ExtensionRepCounter.kt

package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

class ExtensionRepCounter(
    private val landmark1: Int,
    private val landmark2: Int,
    private val landmark3: Int,
    private val startAngle: Double,
    private val midAngle: Double
) : RepCounter() {

    override fun analyze(pose: Pose): List<Pose>? {
        val p1 = pose.getPoseLandmark(landmark1)
        val p2 = pose.getPoseLandmark(landmark2)
        val p3 = pose.getPoseLandmark(landmark3)

        if (!allLandmarksVisible(p1, p2, p3)) {
            // 관절 안보이면 상태 및 카운터 리셋
            state = RepState.UNKNOWN
            stateTransitionCounter = 0
            return null
        }

        val angle = AngleUtils.getAngle(p1!!, p2!!, p3!!)
        var frameResult: List<Pose>? = null

        when (state) {
            RepState.START -> {
                if (angle > midAngle) { // ⬅️ 부등호 반대
                    // MID 상태로 변경 시도
                    stateTransitionCounter++
                    if (stateTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                        frameResult = manageFrameBuffer(pose, RepState.MID)
                        stateTransitionCounter = 0
                    }
                } else {
                    stateTransitionCounter = 0
                }
            }
            RepState.MID -> {
                if (angle < startAngle) { // ⬅️ 부등호 반대
                    // START 상태로 변경 시도
                    stateTransitionCounter++
                    if (stateTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                        frameResult = manageFrameBuffer(pose, RepState.START)
                        stateTransitionCounter = 0
                    }
                } else {
                    stateTransitionCounter = 0
                }
            }
            RepState.UNKNOWN -> {
                // 초기 상태 진입
                if (angle < startAngle) { // ⬅️ 부등호 반대
                    state = RepState.START
                } else if (angle > midAngle) { // ⬅️ 부등호 반대
                    state = RepState.MID
                }
                stateTransitionCounter = 0
            }
        }
        return frameResult
    }
}