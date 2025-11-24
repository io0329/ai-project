package com.example.myapplication.analysis

import android.content.Context
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.myapplication.analysis.core.PoseDetectorProcessor
import com.example.myapplication.analysis.counting.RepCounter
import com.example.myapplication.analysis.feedback.ClassificationResult
import com.example.myapplication.analysis.feedback.PoseClassifier
import com.example.myapplication.analysis.ui.GraphicOverlay
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.PoseDetectorOptionsBase
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
typealias PoseAnalyzedCallback = (pose: Pose, repCount: Int, classificationResult: ClassificationResult) -> Unit

class CameraAnalyzer(
    private val context: Context,
    private val repCounter: RepCounter,
    private val poseClassifier: PoseClassifier,
    private val graphicOverlay: GraphicOverlay,
    private val onPoseAnalyzed: PoseAnalyzedCallback
) : ImageAnalysis.Analyzer {
    private var bodyDetectedStartTime: Long = 0L
    private val PREPARATION_TIME_MS = 3000L // 3초 대기
    private val options: PoseDetectorOptionsBase = AccuratePoseDetectorOptions.Builder()
        .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
        .setPreferredHardwareConfigs(AccuratePoseDetectorOptions.CPU_GPU)
        .build()

    private var lastFeedbackResult: ClassificationResult = ClassificationResult(emptyList(), 0f)

    private val processor: PoseDetectorProcessor = PoseDetectorProcessor(
        context,
        options,
        showInFrameLikelihood = false,
        visualizeZ = false,
        rescaleZForVisualization = false,
        runClassification = false,
        isStreamMode = true,
        onPoseDetected = { pose ->
            // 1. 전신 감지 확인
            if (isPoseValid(pose)) {

                // ⭐️ [추가/수정] 3초 카운트다운 로직
                if (bodyDetectedStartTime == 0L) {
                    bodyDetectedStartTime = System.currentTimeMillis() // 타이머 시작
                }

                val elapsedTime = System.currentTimeMillis() - bodyDetectedStartTime

                if (elapsedTime < PREPARATION_TIME_MS) {
                    val secondsLeft = 3 - (elapsedTime / 1000).toInt()

                    // ⭐️ [수정] TTS가 1초 안에 말할 수 있도록 짧게 변경
                    // 기존: "운동 시작 ${secondsLeft}초 전..." (너무 김)
                    // 변경: "$secondsLeft" (짧고 명확함 -> "3", "2", "1")
                    val msg = if (secondsLeft > 0) "$secondsLeft" else "시작!"

                    val waitingFeedback = ClassificationResult(
                        listOf(msg),
                        0f
                    )
                    onPoseAnalyzed(pose, repCounter.repCount, waitingFeedback)
                } else  {
                    // 3초가 지남 -> 실제 분석 시작!
                    val frameBuffer = repCounter.analyze(pose)
                    if (frameBuffer != null) {
                        lastFeedbackResult = poseClassifier.classify(frameBuffer)
                    }
                    onPoseAnalyzed(pose, repCounter.repCount, lastFeedbackResult)
                }

            } else {
                // 전신이 화면에서 사라짐 -> 타이머 초기화
                bodyDetectedStartTime = 0L

                val emptyOrWarning = ClassificationResult(listOf("전신이 화면에 나오게 서주세요"), 0f)
                onPoseAnalyzed(pose, repCounter.repCount, emptyOrWarning)
            }
        }
    )

    private fun isPoseValid(pose: Pose): Boolean {
        val requiredBodyParts = listOf(
            PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER,
            PoseLandmark.LEFT_HIP, PoseLandmark.RIGHT_HIP,
            PoseLandmark.LEFT_KNEE, PoseLandmark.RIGHT_KNEE
        )

        return requiredBodyParts.all { type ->
            val landmark = pose.getPoseLandmark(type)
            landmark != null && landmark.inFrameLikelihood > 0.5f
        }
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val isFrontLens = false

        // ⭐️ [수정됨] Swap 제거
        // FIT_CENTER 모드에서는 영상이 가로로 정상 배치되므로
        // 오버레이에도 가로(width), 세로(height)를 그대로 전달합니다.
        graphicOverlay.setImageSourceInfo(imageProxy.width, imageProxy.height, isFrontLens)

        processor.processImageProxy(imageProxy, graphicOverlay)
    }

    fun stop() {
        processor.stop()
    }
}