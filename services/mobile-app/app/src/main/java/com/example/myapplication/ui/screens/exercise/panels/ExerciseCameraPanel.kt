package com.example.myapplication.ui.screens.exercise.panels

import android.Manifest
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
import com.example.myapplication.analysis.CameraAnalyzer
import com.example.myapplication.analysis.counting.RepCounterFactory
import com.example.myapplication.analysis.feedback.PoseClassifier
import com.example.myapplication.ui.screens.exercise.PoseFeedback
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// ===============================
// 권한 게이트 (카메라 권한 요청)
// ===============================
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionGate(
    permission: String = Manifest.permission.CAMERA,
    content: @Composable () -> Unit
) {
    val permissionState = rememberPermissionState(permission)

    LaunchedEffect(Unit) {
        if (!permissionState.status.isGranted) {
            permissionState.launchPermissionRequest()
        }
    }

    if (permissionState.status.isGranted) {
        content()
    }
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
    onResult: (PoseFeedback, Boolean, String?) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    // --- 분석용 단일 스레드 (컨텍스트 스위칭 최소화) ---
    val analysisExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    // --- (선택) 타겟 해상도: 팀 합의 전이므로 사용 안 함 (필요 시 주석 해제)
    val targetResolution = remember { android.util.Size(480, 640) }

    // --- RepCounter / PoseClassifier / CameraAnalyzer (외부 구현 사용)
    val repCounter = remember(exerciseName) { RepCounterFactory.create(exerciseName) }
    val poseClassifier = remember(context, exerciseName) { PoseClassifier(context, exerciseName) }
    val onResultRef by rememberUpdatedState(onResult)
    val cameraAnalyzer = remember(context, repCounter, poseClassifier) {
        CameraAnalyzer(
            context = context,
            repCounter = repCounter,
            poseClassifier = poseClassifier,
            onPoseAnalyzed = { pose, count, result ->
                val feedback = PoseFeedback(
                    repCount = count,
                    feedbackList = result.feedbackMessages,
                    accuracy = result.accuracy
                )
                onResultRef(feedback, false, null) // 최신 콜백으로 위임
            }
        )
    }

    // --- ImageAnalysis: AndroidView 바깥에서 생성/remember ---
    val imageAnalysis = remember(cameraAnalyzer) {
        ImageAnalysis.Builder()
            // .setTargetResolution(targetResolution)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build().also { ia ->
                ia.setAnalyzer(analysisExecutor, cameraAnalyzer)
            }
    }


    // --- Video API: shouldRecord 가 true 일 때만 구성 ---
    val recorder = remember(shouldRecord) {
        if (shouldRecord) {
            Recorder.Builder()
                .setQualitySelector(
                    QualitySelector.from(
                        Quality.FHD,
                        FallbackStrategy.lowerQualityThan(Quality.FHD)
                    )
                )
                .build()
        } else null
    }
    val videoCapture = remember(shouldRecord, recorder) {
        if (shouldRecord && recorder != null) VideoCapture.withOutput(recorder) else null
    }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }

    // --- 정리(해제) ---
    DisposableEffect(Unit) {
        onDispose {
            try {
                activeRecording?.stop(); activeRecording = null
            } catch (_: Exception) {
            }
            try {
                analysisExecutor.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    // --- PreviewView 는 AndroidView 내부에서 생성 ---
    AndroidView(
        modifier = Modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                // 1) Preview
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }

                // 2) 바인드할 UseCase 목록을 조건적으로 구성
                val useCases = mutableListOf<UseCase>(preview, imageAnalysis)
                videoCapture?.let { useCases.add(it) }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        *useCases.toTypedArray()
                    )

                    // 3) shouldRecord 가 true 이고, videoCapture 가 있을 때만 녹화 시작
                    if (shouldRecord && activeRecording == null && videoCapture != null) {
                        val (outFile, opts) = MediaRepository.prepareCameraXFileOutput(
                            context = ctx,
                            exerciseName = exerciseName,
                        )

                        activeRecording = videoCapture.output
                            .prepareRecording(ctx, opts)
                            // .withAudioEnabled() // 마이크 사용 시
                            .start(ContextCompat.getMainExecutor(ctx)) { ev ->
                                if (ev is VideoRecordEvent.Finalize) {
                                    // 필요시 outFile 로깅/콜백
                                    activeRecording = null
                                }
                            }
                    }
                } catch (e: Exception) {
                    val emptyFeedback = PoseFeedback()
                    onResult(emptyFeedback, true, "Camera bind failed: ${e.message}")
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}


// (참고) ML Kit 직접 호출 유틸은 현재 CameraAnalyzer 내부에서 처리하므로 별도 함수 불필요

// (참고) 요약 메트릭은 CameraAnalyzer → onResult 경로에서 전달됨
