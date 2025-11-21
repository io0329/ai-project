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

typealias PoseAnalyzedCallback = (pose: Pose, repCount: Int, classificationResult: ClassificationResult) -> Unit

class CameraAnalyzer(
    private val context: Context,
    private val repCounter: RepCounter,
    private val poseClassifier: PoseClassifier,
    private val graphicOverlay: GraphicOverlay,
    private val onPoseAnalyzed: PoseAnalyzedCallback
) : ImageAnalysis.Analyzer {

    private val options: PoseDetectorOptionsBase = PoseDetectorOptions.Builder()
        .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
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
            // 게이트키퍼 로직: 전신 확인
            if (isPoseValid(pose)) {
                val frameBuffer = repCounter.analyze(pose)
                if (frameBuffer != null) {
                    lastFeedbackResult = poseClassifier.classify(frameBuffer)
                }
                onPoseAnalyzed(pose, repCounter.repCount, lastFeedbackResult)
            } else {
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