package com.example.myapplication.analysis.counting

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

enum class RepState {
    START, MID, UNKNOWN
}

abstract class RepCounter {
    var repCount: Int = 0
        protected set
    protected var state: RepState = RepState.UNKNOWN

    protected val MIN_CONFIDENCE = 0.65f
    protected val REQUIRED_CONSECUTIVE_FRAMES = 3
    protected var stateTransitionCounter = 0

    private val frameBuffer = mutableListOf<Pose>()

    // ⭐️ [신규] 준비 시간(Warm-up) 로직 변수
    private var firstAnchorTime: Long = 0L
    private val STABILIZATION_DELAY_MS = 3000L // 3초 대기

    abstract fun analyze(pose: Pose): List<Pose>?

    protected fun allLandmarksVisible(vararg landmarks: PoseLandmark?): Boolean {
        for (landmark in landmarks) {
            if (landmark == null || landmark.inFrameLikelihood < MIN_CONFIDENCE) {
                return false
            }
        }
        return true
    }

    // ⭐️ [신규] 카운팅 준비 완료 여부 체크
    // 1. 앵커(몸통)가 보여야 함
    // 2. 그 상태로 3초 이상 지나야 함
    protected fun isReadyToCount(pose: Pose): Boolean {
        val lShoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)
        val rShoulder = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER)
        val lHip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
        val rHip = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)

        // 1. 앵커 감지 확인
        val shoulderVis = (lShoulder?.inFrameLikelihood ?: 0f) > 0.5f || (rShoulder?.inFrameLikelihood ?: 0f) > 0.5f
        val hipVis = (lHip?.inFrameLikelihood ?: 0f) > 0.5f || (rHip?.inFrameLikelihood ?: 0f) > 0.5f
        val isAnchorVisible = shoulderVis && hipVis

        if (isAnchorVisible) {
            // 처음 감지된 순간 시간 기록
            if (firstAnchorTime == 0L) {
                firstAnchorTime = System.currentTimeMillis()
            }
            // 경과 시간 체크
            val elapsed = System.currentTimeMillis() - firstAnchorTime
            return elapsed >= STABILIZATION_DELAY_MS
        } else {
            // 안 보이면 타이머 리셋
            firstAnchorTime = 0L
            return false
        }
    }

    protected fun manageFrameBuffer(pose: Pose, newState: RepState): List<Pose>? {
        if (state == RepState.START && newState == RepState.MID) {
            frameBuffer.clear()
            frameBuffer.add(pose)
        } else if (state == RepState.MID && newState == RepState.MID) {
            frameBuffer.add(pose)
        } else if (state == RepState.MID && newState == RepState.START) {
            frameBuffer.add(pose)
            repCount++
            return ArrayList(frameBuffer)
        }
        state = newState
        return null
    }
}