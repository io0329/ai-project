package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

/**
 * 대칭 신전(Symmetrical Extension) 카운터 (Y-Exercise, 힙 쓰러스트 등)
 * 양쪽 관절의 '평균' 각도를 계산하여 카운트합니다.
 */
class SymmetricalExtensionCounter(
    // Left Landmarks
    private val l1: Int, private val l2: Int, private val l3: Int,
    // Right Landmarks
    private val r1: Int, private val r2: Int, private val r3: Int,
    // Thresholds
    private val startAngle: Double,
    private val midAngle: Double
) : RepCounter() {

    override fun analyze(pose: Pose): List<Pose>? {
        val pL1 = pose.getPoseLandmark(l1)
        val pL2 = pose.getPoseLandmark(l2)
        val pL3 = pose.getPoseLandmark(l3)

        val pR1 = pose.getPoseLandmark(r1)
        val pR2 = pose.getPoseLandmark(r2)
        val pR3 = pose.getPoseLandmark(r3)

        val leftVisible = allLandmarksVisible(pL1, pL2, pL3)
        val rightVisible = allLandmarksVisible(pR1, pR2, pR3)

        if (!leftVisible && !rightVisible) {
            state = RepState.UNKNOWN
            stateTransitionCounter = 0
            return null
        }

        // --- 평균 각도 계산 ---
        var angle = 0.0
        if (leftVisible && rightVisible) {
            val leftAngle = AngleUtils.getAngle(pL1!!, pL2!!, pL3!!)
            val rightAngle = AngleUtils.getAngle(pR1!!, pR2!!, pR3!!)
            angle = (leftAngle + rightAngle) / 2
        } else if (leftVisible) {
            angle = AngleUtils.getAngle(pL1!!, pL2!!, pL3!!)
        } else {
            angle = AngleUtils.getAngle(pR1!!, pR2!!, pR3!!)
        }
        // ---

        var frameResult: List<Pose>? = null

        // ExtensionRepCounter와 동일한 로직
        when (state) {
            RepState.START -> {
                if (angle > midAngle) { // ⬅️ 부등호 반대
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
                state = if (angle < startAngle) RepState.START else if (angle > midAngle) RepState.MID else RepState.UNKNOWN
                stateTransitionCounter = 0
            }
        }
        return frameResult
    }
}