package com.example.myapplication.ui.screens.exercise.panels

import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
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
import com.example.myapplication.ui.screens.exercise.PoseFeedback
import java.io.File
import java.util.concurrent.Executors

// ===============================
// 권한 게이트 (카메라 권한 요청)
// ===============================

interface CameraHandle {
    fun start()
    fun stopRecording()
    fun release()
}

// ===============================
// CameraSurface (실시간 프리뷰 + 분석 + 선택적 녹화)
// - loadUri 완전 제거
// - ImageAnalysis/Executor/Detector 는 AndroidView 바깥에서 remember
// - shouldRecord == false 면 VideoCapture 바인드/녹화 제외
// - onResult 로 상위(ExerciseCameraScreen)로 피드백 전달
// ===============================
@Composable
fun CameraSurface(
    exerciseName: String,
    shouldRecord: Boolean = true,
    onResult: (PoseFeedback, Boolean, String?) -> Unit,
    onProvideHandle: (CameraHandle) -> Unit, // ← 추가
    onRecordingStarted: (File?) -> Unit
) {
    val context = LocalContext.current
    val previewView = remember {
        PreviewView(context).apply {
            // ⭐️ 1. 여기에 scaleType을 설정합니다.
            // 뷰 크기에 맞춰 콘텐츠를 조절합니다. (비율 문제 해결)
            scaleType = PreviewView.ScaleType.FIT_CENTER
        }
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var recording by remember { mutableStateOf<Recording?>(null) }

// --- 분석기 준비 ---
    val repCounter = remember(exerciseName) { RepCounterFactory.create(exerciseName) }
    val poseClassifier = remember(context, exerciseName) { PoseClassifier(context, exerciseName) }
    val onResultRef by rememberUpdatedState(onResult)

    // ⭐️ 2. onRecordingStarted도 rememberUpdatedState로 감싸줍니다.
    val onRecordingStartedRef by rememberUpdatedState(onRecordingStarted)
    val cameraAnalyzer = remember(context, repCounter, poseClassifier) {
        CameraAnalyzer(context, repCounter, poseClassifier) { _, count, result ->
            val feedback = PoseFeedback(count, result.feedbackMessages, result.accuracy)
            onResultRef(feedback, false, null)
        }
    }

// --- ImageAnalysis 준비 ---
    val imageAnalysis = remember(cameraAnalyzer) {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build().apply { setAnalyzer(analysisExecutor, cameraAnalyzer) }
    }

// --- VideoCapture 구성 ---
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

// --- handle 구현 ---
    val handle = remember {
        object : CameraHandle {
            override fun start() {
                val ctx = context
                val provider = cameraProvider ?: cameraProviderFuture.get().also { cameraProvider = it }

                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider) // previewView는 상위 remember 필요
                }
                val selector = CameraSelector.DEFAULT_FRONT_CAMERA

                val useCases = mutableListOf<UseCase>(preview, imageAnalysis)
                videoCapture?.let { useCases.add(it) }

                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, *useCases.toTypedArray())

                if (shouldRecord && recording == null && videoCapture != null) {
                    val (outFile, opts) = MediaRepository.prepareCameraXFileOutput(ctx, exerciseName)

                    // ⭐️ 3. (핵심) 여기서 파일 정보를 ExerciseCameraScreen으로 전달합니다.
                    onRecordingStartedRef(outFile)

                    recording = videoCapture.output
                        .prepareRecording(ctx, opts)
                        .start(ContextCompat.getMainExecutor(ctx)) { ev ->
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
    LaunchedEffect(Unit) { onProvideHandle(handle); handle.start() } // 자동 시작
    DisposableEffect(Unit) { onDispose { handle.release() } }        // 자동 종료



    AndroidView(
        modifier = Modifier.fillMaxSize(), // ⭐️ 2. 이 부분이 fillMaxSize여야 합니다.
        factory = { previewView }
    )
}


// (참고) ML Kit 직접 호출 유틸은 현재 CameraAnalyzer 내부에서 처리하므로 별도 함수 불필요

// (참고) 요약 메트릭은 CameraAnalyzer → onResult 경로에서 전달됨
