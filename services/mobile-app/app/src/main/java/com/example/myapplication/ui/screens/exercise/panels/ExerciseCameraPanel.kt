package com.example.myapplication.ui.screens.exercise.panels

import android.content.Context
import android.util.Log
import android.view.Surface
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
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
    outputFile: File? = null,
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

    val resolutionSelector = remember {
        ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY)
            .build()
    }

    val imageAnalysis = remember(cameraAnalyzer, resolutionSelector) {
        ImageAnalysis.Builder()
            .setResolutionSelector(resolutionSelector)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build().apply { setAnalyzer(analysisExecutor, cameraAnalyzer) }
    }

    // shouldRecord가 바뀔 때마다 recorder와 videoCapture가 새로 생성됩니다.
    val recorder = remember(shouldRecord) {
        if (shouldRecord)
            Recorder.Builder()
                .setQualitySelector(QualitySelector.from(Quality.FHD, FallbackStrategy.lowerQualityThan(Quality.FHD)))
                .build()
        else null
    }
    val videoCapture = remember(shouldRecord, recorder) {
        if (shouldRecord && recorder != null) VideoCapture.withOutput(recorder) else null
    }

    // ⭐️ [핵심 수정] videoCapture나 outputFile이 바뀌면 handle 객체를 새로 생성해야 합니다.
    // 그래야 handle 내부에서 'null'이 아닌 '진짜 객체'를 참조할 수 있습니다.
    val handle = remember(videoCapture, outputFile) {
        object : CameraHandle {
            override fun start() {
                val provider = cameraProvider ?: cameraProviderFuture.get().also { cameraProvider = it }

                val previewRotation = Surface.ROTATION_90
                val analysisRotation = Surface.ROTATION_0

                imageAnalysis.targetRotation = analysisRotation

                val preview = Preview.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setTargetRotation(previewRotation)
                    .build().apply {
                        setSurfaceProvider(previewView.surfaceProvider)
                    }

                val selector = CameraSelector.DEFAULT_FRONT_CAMERA

                // videoCapture가 null이 아니면 useCases에 추가
                val useCases = mutableListOf<UseCase>(preview, imageAnalysis)
                videoCapture?.let { useCases.add(it) }

                try {
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, selector, *useCases.toTypedArray())
                } catch (e: Exception) {
                    Log.e("CameraSurface", "Binding failed", e)
                }

                // shouldRecord가 true이고 videoCapture가 있으면 녹화 시작
                if (shouldRecord && recording == null && videoCapture != null) {
                    val opts = if (outputFile != null) {
                        onRecordingStartedRef(outputFile)
                        FileOutputOptions.Builder(outputFile).build()
                    } else {
                        val (outFile, autoOpts) = MediaRepository.prepareCameraXFileOutput(context, exerciseName)
                        onRecordingStartedRef(outFile)
                        autoOpts
                    }

                    try {
                        recording = videoCapture.output
                            .prepareRecording(context, opts)
                            .start(ContextCompat.getMainExecutor(context)) { ev ->
                                if (ev is VideoRecordEvent.Finalize) {
                                    if (ev.hasError()) {
                                        Log.e("CameraSurface", "Video capture failed: ${ev.error}")
                                    }
                                    recording = null
                                }
                            }
                        Log.d("CameraSurface", "Recording started successfully")
                    } catch (e: Exception) {
                        Log.e("CameraSurface", "Failed to start recording", e)
                    }
                }
            }

            override fun stopRecording() {
                recording?.stop()
                recording = null
            }

            override fun release() {
                stopRecording()
                cameraProvider?.unbindAll()
                analysisExecutor.shutdown()
            }
        }
    }

    // ⭐️ handle이 새로 만들어졌거나(videoCapture 변경됨), 녹화 명령이 오면 start() 호출
    LaunchedEffect(handle, shouldRecord) {
        onProvideHandle(handle)
        handle.start()
    }

    DisposableEffect(Unit) {
        onDispose { handle.release() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                previewView.apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = PreviewView.ScaleType.FIT_CENTER
                }
            }
        )
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { graphicOverlay }
        )
    }
}