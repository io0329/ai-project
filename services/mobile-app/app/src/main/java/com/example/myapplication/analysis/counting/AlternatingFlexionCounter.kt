package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

class AlternatingFlexionCounter(
    private val lHip: Int = PoseLandmark.LEFT_HIP,
    private val lKnee: Int = PoseLandmark.LEFT_KNEE,
    private val lAnkle: Int = PoseLandmark.LEFT_ANKLE,
    private val rHip: Int = PoseLandmark.RIGHT_HIP,
    private val rKnee: Int = PoseLandmark.RIGHT_KNEE,
    private val rAnkle: Int = PoseLandmark.RIGHT_ANKLE,
    private val startAngle: Double,
    private val midAngle: Double
) : RepCounter() {

    private var leftState: RepState = RepState.UNKNOWN
    private var rightState: RepState = RepState.UNKNOWN
    private var leftTransitionCounter = 0
    private var rightTransitionCounter = 0
    private val leftFrameBuffer = mutableListOf<Pose>()
    private val rightFrameBuffer = mutableListOf<Pose>()

    override fun analyze(pose: Pose): List<Pose>? {
        // ⭐️ 3초 대기 로직 적용: 준비 안 됐으면 무시
        if (!isReadyToCount(pose)) {
            leftTransitionCounter = 0
            rightTransitionCounter = 0
            return null
        }

        var completedRepFrames: List<Pose>? = null

        // --- Left Side ---
        val pL1 = pose.getPoseLandmark(lHip)
        val pL2 = pose.getPoseLandmark(lKnee)
        val pL3 = pose.getPoseLandmark(lAnkle)

        if (allLandmarksVisible(pL1, pL2, pL3)) {
            val leftAngle = AngleUtils.getAngle(pL1!!, pL2!!, pL3!!)
            val oldLeftState = leftState

            when (leftState) {
                RepState.START -> {
                    if (leftAngle < midAngle) {
                        leftTransitionCounter++
                        if (leftTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                            leftState = RepState.MID
                            leftTransitionCounter = 0
                        }
                    } else { leftTransitionCounter = 0 }
                }
                RepState.MID -> {
                    if (leftAngle > startAngle) {
                        leftTransitionCounter++
                        if (leftTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                            leftState = RepState.START
                            repCount++
                            leftFrameBuffer.add(pose)
                            completedRepFrames = ArrayList(leftFrameBuffer)
                            leftTransitionCounter = 0
                        }
                    } else { leftTransitionCounter = 0 }
                }
                RepState.UNKNOWN -> {
                    leftState = if (leftAngle > startAngle) RepState.START else RepState.MID
                    leftTransitionCounter = 0
                }
            }
            if (oldLeftState == RepState.START && leftState == RepState.MID) leftFrameBuffer.clear()
            if (leftState == RepState.MID) leftFrameBuffer.add(pose)
        } else { leftTransitionCounter = 0 }

        // --- Right Side ---
        val pR1 = pose.getPoseLandmark(rHip)
        val pR2 = pose.getPoseLandmark(rKnee)
        val pR3 = pose.getPoseLandmark(rAnkle)

        if (allLandmarksVisible(pR1, pR2, pR3)) {
            val rightAngle = AngleUtils.getAngle(pR1!!, pR2!!, pR3!!)
            val oldRightState = rightState

            when (rightState) {
                RepState.START -> {
                    if (rightAngle < midAngle) {
                        rightTransitionCounter++
                        if (rightTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                            rightState = RepState.MID
                            rightTransitionCounter = 0
                        }
                    } else { rightTransitionCounter = 0 }
                }
                RepState.MID -> {
                    if (rightAngle > startAngle) {
                        rightTransitionCounter++
                        if (rightTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                            rightState = RepState.START
                            repCount++
                            rightFrameBuffer.add(pose)
                            completedRepFrames = ArrayList(rightFrameBuffer)
                            rightTransitionCounter = 0
                        }
                    } else { rightTransitionCounter = 0 }
                }
                RepState.UNKNOWN -> {
                    rightState = if (rightAngle > startAngle) RepState.START else RepState.MID
                    rightTransitionCounter = 0
                }
            }
            if (oldRightState == RepState.START && rightState == RepState.MID) rightFrameBuffer.clear()
            if (rightState == RepState.MID) rightFrameBuffer.add(pose)
        } else { rightTransitionCounter = 0 }

        return completedRepFrames
    }
}