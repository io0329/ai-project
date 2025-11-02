// app/kotlin+java/com/example/myapplication/analysis/counting/FlexionRepCounter.kt

package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

class FlexionRepCounter(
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
                if (angle < midAngle) {
                    // MID 상태로 변경 시도 (카운트 시작)
                    stateTransitionCounter++
                    if (stateTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                        // 3프레임 연속 MID -> 상태 확정
                        frameResult = manageFrameBuffer(pose, RepState.MID)
                        stateTransitionCounter = 0
                    }
                } else {
                    // 노이즈였으면 카운터 리셋
                    stateTransitionCounter = 0
                }
            }
            RepState.MID -> {
                if (angle > startAngle) {
                    // START 상태로 변경 시도 (카운트 시작)
                    stateTransitionCounter++
                    if (stateTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                        // 3프레임 연속 START -> 상태 확정 (1회 완료)
                        frameResult = manageFrameBuffer(pose, RepState.START)
                        stateTransitionCounter = 0
                    }
                } else {
                    // 노이즈였으면 카운터 리셋
                    stateTransitionCounter = 0
                }
            }
            RepState.UNKNOWN -> {
                // 초기 상태 진입
                if (angle > startAngle) {
                    state = RepState.START
                } else if (angle < midAngle) {
                    state = RepState.MID
                }
                stateTransitionCounter = 0
            }
        }

        // 1회가 완료되었을 때만 frameResult가 null이 아님
        return frameResult
    }
}