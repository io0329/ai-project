// app/kotlin+java/com/example/myapplication/analysis/CameraAnalyzer.kt

package com.example.myapplication.analysis

import android.content.Context
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.myapplication.analysis.core.PoseDetectorProcessor
import com.example.myapplication.analysis.counting.RepCounter
import com.example.myapplication.analysis.feedback.ClassificationResult
import com.example.myapplication.analysis.feedback.PoseClassifier
import com.example.myapplication.analysis.ui.GraphicOverlay
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetectorOptionsBase
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions

typealias PoseAnalyzedCallback = (pose: Pose, repCount: Int, classificationResult: ClassificationResult) -> Unit

class CameraAnalyzer(
    private val context: Context,
    private val repCounter: RepCounter,
    private val poseClassifier: PoseClassifier,
    private val onPoseAnalyzed: PoseAnalyzedCallback
) : ImageAnalysis.Analyzer {

    private val options: PoseDetectorOptionsBase = PoseDetectorOptions.Builder()
        .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
        .build()

    // ⭐️ 1. 피드백을 유지할 변수만 남깁니다. (타이머 관련 코드 삭제)
    private var lastFeedbackResult: ClassificationResult = ClassificationResult(emptyList(), 0f)

    private val processor: PoseDetectorProcessor = PoseDetectorProcessor(
        context,
        options,
        showInFrameLikelihood = false,
        visualizeZ = false,
        rescaleZForVisualization = false,
        runClassification = false,
        isStreamMode = true,
        // ⭐️ 2. onPoseDetected 콜백 로직 수정
        onPoseDetected = { pose ->

            val frameBuffer = repCounter.analyze(pose)

            if (frameBuffer != null) {
                // ✅ 동작 정점: 새로운 피드백이 있을 때만 'lastFeedbackResult'를 갱신
                lastFeedbackResult = poseClassifier.classify(frameBuffer)
            }
            // ⭐️ (else 블록 삭제)
            // 새로운 피드백이 없으면, 'lastFeedbackResult'는 이전 값을
            // 그대로 유지합니다. (초기화하지 않음)

            // ⭐️ 3. 항상 '유지 중인' 피드백 상태를 UI로 전달
            onPoseAnalyzed(pose, repCounter.repCount, lastFeedbackResult)
        }
    )

    private val tempOverlay = GraphicOverlay(context, null)

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        processor.processImageProxy(imageProxy, tempOverlay)
    }

    fun stop() {
        processor.stop()
    }
}