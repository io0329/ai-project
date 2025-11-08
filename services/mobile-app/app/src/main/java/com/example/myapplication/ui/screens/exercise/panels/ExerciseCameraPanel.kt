package com.example.myapplication.ui.screens.exercise.panels

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.ui.screens.exercise.panels.MediaRepository.getAppRepoDir
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// -------------------------------
// 1) 상태 정의
// -------------------------------
sealed interface CamStep {
    data object Preprocess : CamStep
    data object Loading : CamStep
    data class Ready(val cfg: CameraConfig) : CamStep
}

data class CameraConfig(
    val shouldRecord: Boolean,
    val loadUri: Uri? = null
)

// -------------------------------
// 2) ViewModel
// -------------------------------
class ExerciseCameraViewModel : ViewModel() {
    var step by mutableStateOf<CamStep>(CamStep.Preprocess)
        private set

    fun submitChoice(shouldRecord: Boolean, uri: Uri?) {
        step = CamStep.Loading
        viewModelScope.launch {
            // (필요한 사전 작업이 있으면 여기에)
            step = CamStep.Ready(CameraConfig(shouldRecord, uri))
        }
    }
    fun reset() { step = CamStep.Preprocess }
}

// -------------------------------
// 3) 전처리 UI (녹화/불러오기 선택)
// -------------------------------
@Composable
fun PreprocessUI(
    onDone: (shouldRecord: Boolean, uri: Uri?) -> Unit
) {
    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) onDone(false, uri)
        }
    )

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 360.dp).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("전처리: 녹화/불러오기 선택", color = Color.White, fontSize = 20.sp)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onDone(true, null) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("새로 녹화하기") }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    pickVideoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("기존 영상 불러오기") }
        }
    }
}

// -------------------------------
// 4) 권한 게이트
// -------------------------------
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
    } else {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("카메라 권한이 필요합니다.", color = Color.Red)
        }
    }
}

// -------------------------------
// 5) 카메라 + ML Kit 포즈 검출
// -------------------------------
@Composable
fun CameraSurface(
    exerciseName: String,
    shouldRecord: Boolean = true,
    loadUri: Uri? = null,
    onResult: (Boolean, Int, List<String>, Float) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    // 분석용 단일 스레드 (컨텍스트 스위칭 최소화)
    val analysisExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    // ML Kit Pose Detector (정확 모드, 스트림)
    val poseDetector = remember {
        val options = AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
            .build()
        PoseDetection.getClient(options)
    }

    // Video API 준비
    val recorder = remember {
        Recorder.Builder()
            .setQualitySelector(QualitySelector.from(QualitySelector.QUALITY_1080P))
            .build()
    }
    val videoCapture = remember { VideoCapture.withOutput(recorder) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }

    // 정리
    DisposableEffect(Unit) {
        onDispose {
            try { activeRecording?.stop(); activeRecording = null } catch (_: Exception) {}
            try { poseDetector.close() } catch (_: Exception) {}
            try { analysisExecutor.shutdown() } catch (_: Exception) {}
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                // 1) Preview
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }

                // 2) ImageAnalysis (ML Kit) — 저해상도 권장
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    // 분석만 저해상도로 (녹화는 고화질 유지)
                    //.setTargetResolution(Size(480, 640)) // 필요 시 주석 해제
                    .build().apply {
                        setAnalyzer(analysisExecutor) { imageProxy ->
                            processWithMlkit(
                                imageProxy = imageProxy,
                                detector = poseDetector,
                                onPose = { pose ->
                                    val (count, msgs, acc) = summarizePose(pose)
                                    onResult(true, count, msgs, acc)
                                }
                            )
                        }
                    }

                try {
                    // ★★★ 한 번의 bind에 preview + analysis + videoCapture 동시 바인드
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        analysis,
                        videoCapture
                    )

                    // 3) 녹화 시작 (앱 전용 레포지터리로 저장)
                    if (shouldRecord && activeRecording == null) {
                        val (outFile, opts) = MediaRepository.prepareCameraXFileOutput(
                            context = ctx,
                            exerciseName = exerciseName,   // ← 파일명 접두로 사용 (소문자 규칙)
                            // extension = ".mp4",         // 기본값 그대로면 생략 OK
                            // preferExternal = true       // 기본값 쓰면 생략 OK
                        )

                        activeRecording = videoCapture.output
                            .prepareRecording(ctx, opts)
                            // .withAudioEnabled()         // 마이크 쓸 때만
                            .start(ContextCompat.getMainExecutor(ctx)) { ev ->
                                if (ev is VideoRecordEvent.Finalize) {
                                    // 필요 시 outFile 로깅/콜백
                                    activeRecording = null
                                }
                            }
                    }
                } catch (e: Exception) {
                    onResult(false, 0, listOf("Camera bind failed: ${e.message}"), 0f)
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}



// ML Kit 처리 함수
private fun processWithMlkit(
    imageProxy: ImageProxy,
    detector: com.google.mlkit.vision.pose.PoseDetector,
    onPose: (Pose) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage == null) {
        imageProxy.close()
        return
    }

    val rotation = imageProxy.imageInfo.rotationDegrees
    val inputImage = InputImage.fromMediaImage(mediaImage, rotation)

    detector.process(inputImage)
        .addOnSuccessListener { pose -> onPose(pose) }
        .addOnFailureListener { /* 필요 시 로깅 */ }
        .addOnCompleteListener { imageProxy.close() }
}

// 포즈 요약 → UI로 보낼 간단 메트릭 생성
private fun summarizePose(pose: Pose): Triple<Int, List<String>, Float> {
    val landmarks = pose.allPoseLandmarks
    val count = landmarks.size
    val acc = if (landmarks.isNotEmpty()) {
        landmarks.map { it.inFrameLikelihood }.average().toFloat()
    } else 0f

    val msgs = buildList {
        add("Landmarks: $count")
        if (acc > 0f) add("Avg likelihood: ${"%.2f".format(acc)}")
        // 필요 시 각도/자세 분석 메시지를 추가
        // ex) add("왼쪽 팔꿈치 각도 45° 유지")
    }
    return Triple(count, msgs, acc)
}
