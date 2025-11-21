package com.example.myapplication.ui.screens.exercise.panels

import android.content.Context
import android.util.Log
import android.view.Surface
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.myapplication.analysis.CameraAnalyzer
import com.example.myapplication.analysis.counting.RepCounterFactory
import com.example.myapplication.analysis.feedback.PoseClassifier
import com.example.myapplication.analysis.ui.GraphicOverlay
import com.example.myapplication.ui.screens.exercise.PoseFeedback
import java.io.File
import java.util.concurrent.Executors

interface CameraHandle {
    fun start()
    fun stopRecording()
    fun release()
}

@Composable
fun CameraSurface(
    exerciseName: String,
    shouldRecord: Boolean = true,
    onResult: (PoseFeedback, Boolean, String?) -> Unit,
    onProvideHandle: (CameraHandle) -> Unit,
    onRecordingStarted: (File?) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val graphicOverlay = remember { GraphicOverlay(context, null) }
    val previewView = remember { PreviewView(context) }

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var recording by remember { mutableStateOf<Recording?>(null) }

    val repCounter = remember(exerciseName) { RepCounterFactory.create(exerciseName) }
    val poseClassifier = remember(context, exerciseName) { PoseClassifier(context, exerciseName) }
    val onResultRef by rememberUpdatedState(onResult)
    val onRecordingStartedRef by rememberUpdatedState(onRecordingStarted)

    val cameraAnalyzer = remember(context, repCounter, poseClassifier, graphicOverlay) {
        CameraAnalyzer(context, repCounter, poseClassifier, graphicOverlay) { _, count, result ->
            val feedback = PoseFeedback(count, result.feedbackMessages, result.accuracy)
            onResultRef(feedback, false, null)
        }
    }

    // ⭐️ 1. 비율 강제 설정 (16:9)
    // 녹화 모드와 분석 모드의 비율을 일치시켜 좌표 오차를 방지합니다.
    val resolutionSelector = remember {
        ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY)
            .build()
    }

    // ImageAnalysis 설정
    val imageAnalysis = remember(cameraAnalyzer, resolutionSelector) {
        ImageAnalysis.Builder()
            .setResolutionSelector(resolutionSelector)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build().apply { setAnalyzer(analysisExecutor, cameraAnalyzer) }
    }

    // VideoCapture 설정 (필요 시 다시 활성화될 수 있도록 코드 유지)
    val recorder = remember(shouldRecord) {
        if (shouldRecord)
            Recorder.Builder()
                .setQualitySelector(QualitySelector.from(Quality.FHD,
                    FallbackStrategy.lowerQualityThan(Quality.FHD)))
                .build()
        else null
    }
    val videoCapture = remember(shouldRecord, recorder) {
        if (shouldRecord && recorder != null) VideoCapture.withOutput(recorder) else null
    }

    val handle = remember {
        object : CameraHandle {
            override fun start() {
                val provider = cameraProvider ?: cameraProviderFuture.get().also { cameraProvider = it }

                // ⭐️ 2. [수정됨] 회전 로직 분리
                // Preview는 사용자가 보는 화면이므로 앱의 방향(가로, 90도)을 따라야 합니다.
                // 하지만 ImageAnalysis는 ML Kit가 이미지의 회전 정도(RotationDegrees)를 계산할 수 있도록
                // 디바이스의 자연 방향(세로, 0도)을 기준으로 설정해야 합니다.

                val previewRotation = Surface.ROTATION_90
                val analysisRotation = Surface.ROTATION_0

                // 분석기에는 0(세로) 기준 주입 -> ML Kit가 "아, 지금 90도 돌아가 있구나"라고 인식하게 유도
                imageAnalysis.targetRotation = analysisRotation

                val preview = Preview.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setTargetRotation(previewRotation) // ⭐️ Preview는 화면 방향(90) 유지
                    .build().apply {
                        setSurfaceProvider(previewView.surfaceProvider)
                    }

                val selector = CameraSelector.DEFAULT_FRONT_CAMERA

                val useCases = mutableListOf<UseCase>(preview, imageAnalysis)
                videoCapture?.let { useCases.add(it) }

                try {
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, selector, *useCases.toTypedArray())
                } catch (e: Exception) {
                    Log.e("CameraSurface", "Binding failed", e)
                }

                if (shouldRecord && recording == null && videoCapture != null) {
                    val (outFile, opts) = MediaRepository.prepareCameraXFileOutput(context, exerciseName)
                    onRecordingStartedRef(outFile)

                    recording = videoCapture.output
                        .prepareRecording(context, opts)
                        .start(ContextCompat.getMainExecutor(context)) { ev ->
                            if (ev is VideoRecordEvent.Finalize) recording = null
                        }
                }
            }

            override fun stopRecording() {
                recording?.stop(); recording = null
            }
            override fun release() {
                stopRecording()
                cameraProvider?.unbindAll()
                analysisExecutor.shutdown()
            }
        }
    }

    LaunchedEffect(Unit) { onProvideHandle(handle); handle.start() }
    DisposableEffect(Unit) { onDispose { handle.release() } }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                previewView.apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    // ⭐️ 3. 화면 꽉 채우기
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            }
        )
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { graphicOverlay }
        )
    }
}