package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.Pose

class SymmetricalFlexionCounter(
    private val l1: Int, private val l2: Int, private val l3: Int,
    private val r1: Int, private val r2: Int, private val r3: Int,
    private val startAngle: Double,
    private val midAngle: Double
) : RepCounter() {

    override fun analyze(pose: Pose): List<Pose>? {
        if (!isReadyToCount(pose)) {
            stateTransitionCounter = 0
            return null
        }

        val pL1 = pose.getPoseLandmark(l1)
        val pL2 = pose.getPoseLandmark(l2)
        val pL3 = pose.getPoseLandmark(l3)
        val pR1 = pose.getPoseLandmark(r1)
        val pR2 = pose.getPoseLandmark(r2)
        val pR3 = pose.getPoseLandmark(r3)

        if (!allLandmarksVisible(pL1, pL2, pL3) || !allLandmarksVisible(pR1, pR2, pR3)) {
            stateTransitionCounter = 0
            return null
        }

        val leftAngle = AngleUtils.getAngle(pL1!!, pL2!!, pL3!!)
        val rightAngle = AngleUtils.getAngle(pR1!!, pR2!!, pR3!!)
        val angle = (leftAngle + rightAngle) / 2

        // 결과 저장 변수 (기본 null)
        var finishedRepFrames: List<Pose>? = null

        when (state) {
            RepState.START -> {
                // 굽히는 동작 (각도가 줄어듬)
                if (angle < midAngle) {
                    stateTransitionCounter++
                    if (stateTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                        // START -> MID 로 상태 변경 요청
                        manageFrameBuffer(pose, RepState.MID)
                        stateTransitionCounter = 0
                    }
                } else {
                    stateTransitionCounter = 0
                }
            }
            RepState.MID -> {
                // 펴는 동작 (각도가 커짐) - 버퍼링 중
                manageFrameBuffer(pose, RepState.MID)

                if (angle > startAngle) {
                    stateTransitionCounter++
                    if (stateTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                        // MID -> START (운동 완료!)
                        // 이때만 finishedRepFrames에 값이 들어감
                        finishedRepFrames = manageFrameBuffer(pose, RepState.START)
                        stateTransitionCounter = 0
                    }
                } else {
                    stateTransitionCounter = 0
                }
            }
            RepState.UNKNOWN -> {
                state = if (angle > startAngle) RepState.START else if (angle < midAngle) RepState.MID else RepState.UNKNOWN
                stateTransitionCounter = 0
            }
        }

        return finishedRepFrames
    }
}