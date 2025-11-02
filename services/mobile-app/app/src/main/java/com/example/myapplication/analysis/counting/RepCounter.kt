// app/kotlin+java/com/example/myapplication/analysis/counting/RepCounter.kt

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
    protected val MIN_CONFIDENCE = 0.85f // 85% 신뢰도 유지

    // ⬇️ [추가] 상태 변경을 위한 연속 프레임 카운터
    protected var stateTransitionCounter = 0
    protected val REQUIRED_CONSECUTIVE_FRAMES = 3 // 3 프레임 연속 유지 필요

    private val frameBuffer = mutableListOf<Pose>()

    abstract fun analyze(pose: Pose): List<Pose>?

    protected fun allLandmarksVisible(vararg landmarks: PoseLandmark?): Boolean {
        for (landmark in landmarks) {
            if (landmark == null || landmark.inFrameLikelihood < MIN_CONFIDENCE) {
                return false
            }
        }
        return true
    }

    /**
     * 상태에 따라 프레임을 버퍼에 추가/관리합니다. (수정 없음)
     */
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