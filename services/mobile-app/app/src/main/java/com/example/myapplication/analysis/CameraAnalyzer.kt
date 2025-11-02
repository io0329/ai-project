// app/kotlin+java/com/example/myapplication/analysis/CameraAnalyzer.kt

package com.example.myapplication.analysis

import android.content.Context
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.myapplication.analysis.core.PoseDetectorProcessor
import com.example.myapplication.analysis.counting.RepCounter
import com.example.myapplication.analysis.feedback.PoseClassifier
import com.example.myapplication.analysis.ui.GraphicOverlay
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetectorOptionsBase
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions

// ⬇️ 1. TypeAlias 이름을 명확하게 변경합니다. (UI로 전달)
typealias PoseAnalyzedCallback = (pose: Pose, repCount: Int,feedback: List<String>) -> Unit

class CameraAnalyzer(
    private val context: Context,
    private val repCounter: RepCounter,
    private val poseClassifier: PoseClassifier,
    // ⬇️ 2. UI로 전달하는 콜백 파라미터 이름을 변경합니다.
    private val onPoseAnalyzed: PoseAnalyzedCallback
) : ImageAnalysis.Analyzer {

    private val options: PoseDetectorOptionsBase = PoseDetectorOptions.Builder()
        .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
        .build()

    private val processor: PoseDetectorProcessor = PoseDetectorProcessor(
        context,
        options,
        showInFrameLikelihood = false,
        visualizeZ = false,
        rescaleZForVisualization = false,
        runClassification = false,
        isStreamMode = true,
        // ⬇️ 3. PoseDetectorProcessor의 콜백 (인자 1개: Pose)
        onPoseDetected = { pose ->
            var feedback = emptyList<String>()

            // ⬇️ 2. 카운터 분석 (1회 완료 시 frameBuffer 반환)
            val frameBuffer = repCounter.analyze(pose)

            if (frameBuffer != null) {
                // ⬇️ 3. 1회가 완료되면 AI 모델로 프레임 전달
                feedback = poseClassifier.classify(frameBuffer)
            }
            onPoseAnalyzed(pose, repCounter.repCount, feedback)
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