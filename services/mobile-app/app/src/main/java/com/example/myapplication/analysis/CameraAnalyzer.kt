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
            // ⭐️ [핵심 수정] "게이트키퍼" 로직 추가
            // 스켈레톤이 정말 사람 형태를 갖췄는지 검사합니다.
            if (isPoseValid(pose)) {
                // 1. 전신이 확실할 때만 로직 수행
                val frameBuffer = repCounter.analyze(pose)
                if (frameBuffer != null) {
                    lastFeedbackResult = poseClassifier.classify(frameBuffer)
                }
                onPoseAnalyzed(pose, repCounter.repCount, lastFeedbackResult)
            } else {
                // 2. 팔만 보이거나 신뢰도가 낮으면 로직 차단
                // 카운트와 피드백을 갱신하지 않거나, 경고 메시지 전송
                // (여기서는 빈 피드백을 보내거나, "전신이 나오게 서주세요" 등을 보낼 수 있음)
                val emptyOrWarning = ClassificationResult(listOf("전신이 화면에 나오게 서주세요"), 0f)
                onPoseAnalyzed(pose, repCounter.repCount, emptyOrWarning)
            }
        }
    )

    // ⭐️ [추가] 유효 포즈 검사 함수
    // "팔 하나만 보일 때 전신으로 인식"하는 문제를 막아줍니다.
    private fun isPoseValid(pose: Pose): Boolean {
        val requiredBodyParts = listOf(
            PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER, // 어깨
            PoseLandmark.LEFT_HIP, PoseLandmark.RIGHT_HIP,         // 골반
            PoseLandmark.LEFT_KNEE, PoseLandmark.RIGHT_KNEE        // 무릎
        )

        // 위 필수 관절들이 모두 존재하고, 신뢰도가 0.5(50%) 이상이어야 함
        return requiredBodyParts.all { type ->
            val landmark = pose.getPoseLandmark(type)
            landmark != null && landmark.inFrameLikelihood > 0.5f
        }
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val isFrontLens = false // 전면 카메라 기준

        // (기존 회전 관련 로직 유지 - 수정 2단계의 결과)
        graphicOverlay.setImageSourceInfo(imageProxy.width, imageProxy.height, isFrontLens)

        processor.processImageProxy(imageProxy, graphicOverlay)
    }

    fun stop() {
        processor.stop()
    }
}