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
    protected val REQUIRED_CONSECUTIVE_FRAMES = 3 // 연속 프레임 조건 (노이즈 방지)
    protected var stateTransitionCounter = 0

    private val frameBuffer = mutableListOf<Pose>()

    // 준비 시간 로직 변수
    private var firstAnchorTime: Long = 0L
    private val STABILIZATION_DELAY_MS = 3000L

    abstract fun analyze(pose: Pose): List<Pose>?

    protected fun allLandmarksVisible(vararg landmarks: PoseLandmark?): Boolean {
        for (landmark in landmarks) {
            if (landmark == null || landmark.inFrameLikelihood < MIN_CONFIDENCE) {
                return false
            }
        }
        return true
    }

    protected fun isReadyToCount(pose: Pose): Boolean {
        val lShoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)
        val rShoulder = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER)
        val lHip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
        val rHip = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)

        val shoulderVis = (lShoulder?.inFrameLikelihood ?: 0f) > 0.5f || (rShoulder?.inFrameLikelihood ?: 0f) > 0.5f
        val hipVis = (lHip?.inFrameLikelihood ?: 0f) > 0.5f || (rHip?.inFrameLikelihood ?: 0f) > 0.5f

        if (shoulderVis && hipVis) {
            if (firstAnchorTime == 0L) firstAnchorTime = System.currentTimeMillis()
            return (System.currentTimeMillis() - firstAnchorTime) >= STABILIZATION_DELAY_MS
        } else {
            firstAnchorTime = 0L
            return false
        }
    }

    /**
     * 🔥 [핵심 수정] 상태 변화에 따라 프레임을 모으고, 운동 1회가 끝나면 리스트를 반환
     */
    protected fun manageFrameBuffer(pose: Pose, newState: RepState): List<Pose>? {
        // 1. 운동 시작 (START -> MID): 버퍼 비우고 현재 프레임 담기
        if (state == RepState.START && newState == RepState.MID) {
            frameBuffer.clear()
            frameBuffer.add(pose)
        }
        // 2. 운동 중 (MID -> MID): 계속 담기
        else if (state == RepState.MID && newState == RepState.MID) {
            frameBuffer.add(pose)
        }
        // 3. 운동 종료 (MID -> START): 마지막 담고, 카운트 올리고, 리스트 반환
        else if (state == RepState.MID && newState == RepState.START) {
            frameBuffer.add(pose)
            repCount++ // 카운트 증가!
            state = newState // 상태 업데이트
            return ArrayList(frameBuffer) // 복사본 반환
        }

        // 상태 업데이트 (리턴이 없는 경우 여기서 업데이트)
        state = newState
        return null
    }
}