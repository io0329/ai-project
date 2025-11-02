package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

/**
 * 교차 굴곡(Alternating Flexion) 운동 카운터. (예: 스탠딩 니업, 바이시클 크런치)
 * 양쪽 관절의 상태를 별도로 추적하며, 각 측면이 "START -> MID -> START" 사이클을
 * 완료할 때마다 카운트를 1씩 올리고, 해당 프레임 묶음을 반환합니다.
 */
class AlternatingFlexionCounter(
    // Left Side Landmarks
    private val lHip: Int = PoseLandmark.LEFT_HIP,
    private val lKnee: Int = PoseLandmark.LEFT_KNEE,
    private val lAnkle: Int = PoseLandmark.LEFT_ANKLE,
    // Right Side Landmarks
    private val rHip: Int = PoseLandmark.RIGHT_HIP,
    private val rKnee: Int = PoseLandmark.RIGHT_KNEE,
    private val rAnkle: Int = PoseLandmark.RIGHT_ANKLE,
    // Thresholds
    private val startAngle: Double, // 폄 (예: 170도)
    private val midAngle: Double    // 굽힘 (예: 60도)
) : RepCounter() {

    private var leftState: RepState = RepState.UNKNOWN
    private var rightState: RepState = RepState.UNKNOWN

    // ⬇️ [추가] 좌우 상태 변경 카운터 및 프레임 버퍼
    private var leftTransitionCounter = 0
    private var rightTransitionCounter = 0
    private val leftFrameBuffer = mutableListOf<Pose>()
    private val rightFrameBuffer = mutableListOf<Pose>()

    override fun analyze(pose: Pose): List<Pose>? {
        var completedRepFrames: List<Pose>? = null

        // --- Left Side Analysis ---
        val pL1 = pose.getPoseLandmark(lHip)
        val pL2 = pose.getPoseLandmark(lKnee)
        val pL3 = pose.getPoseLandmark(lAnkle)

        if (allLandmarksVisible(pL1, pL2, pL3)) {
            val leftAngle = AngleUtils.getAngle(pL1!!, pL2!!, pL3!!)
            val oldLeftState = leftState // 상태 변경 감지를 위해 이전 상태 저장

            when (leftState) {
                RepState.START -> {
                    if (leftAngle < midAngle) {
                        leftTransitionCounter++
                        if (leftTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                            leftState = RepState.MID // ⬅️ 상태 변경 (수집 시작)
                            leftTransitionCounter = 0
                        }
                    } else {
                        leftTransitionCounter = 0
                    }
                }
                RepState.MID -> {
                    if (leftAngle > startAngle) {
                        leftTransitionCounter++
                        if (leftTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                            leftState = RepState.START // ⬅️ 상태 변경 (1회 완료)
                            repCount++ // 왼쪽 카운트

                            // ⬇️ [핵심] 1회 완료 시 프레임 버퍼 반환
                            leftFrameBuffer.add(pose)
                            completedRepFrames = ArrayList(leftFrameBuffer)

                            leftTransitionCounter = 0
                        }
                    } else {
                        leftTransitionCounter = 0
                    }
                }
                RepState.UNKNOWN -> {
                    leftState = if (leftAngle > startAngle) RepState.START else RepState.MID
                    leftTransitionCounter = 0
                }
            }

            // ⬇️ [추가] 프레임 버퍼링 로직
            if (oldLeftState == RepState.START && leftState == RepState.MID) {
                leftFrameBuffer.clear() // 수집 시작
            }
            if (leftState == RepState.MID) {
                leftFrameBuffer.add(pose) // 수집 중
            }

        } else {
            // "카운트 폭주" 방지를 위해 안보이면 상태 리셋
            leftState = RepState.UNKNOWN
            leftTransitionCounter = 0
            leftFrameBuffer.clear()
        }

        // --- Right Side Analysis ---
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
                            rightState = RepState.MID // ⬅️ 상태 변경 (수집 시작)
                            rightTransitionCounter = 0
                        }
                    } else {
                        rightTransitionCounter = 0
                    }
                }
                RepState.MID -> {
                    if (rightAngle > startAngle) {
                        rightTransitionCounter++
                        if (rightTransitionCounter >= REQUIRED_CONSECUTIVE_FRAMES) {
                            rightState = RepState.START // ⬅️ 상태 변경 (1회 완료)
                            repCount++ // 오른쪽 카운트

                            // ⬇️ [핵심] 1회 완료 시 프레임 버퍼 반환
                            rightFrameBuffer.add(pose)
                            completedRepFrames = ArrayList(rightFrameBuffer)

                            rightTransitionCounter = 0
                        }
                    } else {
                        rightTransitionCounter = 0
                    }
                }
                RepState.UNKNOWN -> {
                    rightState = if (rightAngle > startAngle) RepState.START else RepState.MID
                    rightTransitionCounter = 0
                }
            }

            // ⬇️ [추가] 프레임 버퍼링 로직
            if (oldRightState == RepState.START && rightState == RepState.MID) {
                rightFrameBuffer.clear() // 수집 시작
            }
            if (rightState == RepState.MID) {
                rightFrameBuffer.add(pose) // 수집 중
            }

        } else {
            // "카운트 폭주" 방지를 위해 안보이면 상태 리셋
            rightState = RepState.UNKNOWN
            rightTransitionCounter = 0
            rightFrameBuffer.clear()
        }

        // 1회가 완료되었을 때만 수집된 프레임을 반환
        return completedRepFrames
    }
}