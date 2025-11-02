package com.example.myapplication.ui.screens.exercise

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.myapplication.analysis.CameraAnalyzer // ⬅️ analysis
import com.example.myapplication.analysis.counting.RepCounterFactory // ⬅️ analysis.counting
import com.example.myapplication.analysis.feedback.PoseClassifier// ⬅️ analysis.feedback
import com.example.myapplication.analysis.ui.PoseOverlay // ⬅️ analysis.ui
import com.google.mlkit.vision.pose.Pose
import java.util.concurrent.Executors

@Composable
fun ExerciseCameraScreen(
    exerciseName: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    LaunchedEffect(key1 = true) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    var detectedPose by remember { mutableStateOf<Pose?>(null) }
    var repCount by remember { mutableStateOf(0) }
    var feedbackList by remember { mutableStateOf(emptyList<String>()) }

    val targetResolution = remember { Size(480, 640) }

    // 팩토리에서 RepCounter 생성
    val repCounter = remember(exerciseName) { RepCounterFactory.create(exerciseName) }
    // PoseClassifier 생성
    val poseClassifier = remember(context, exerciseName) { PoseClassifier(context, exerciseName) }

    // CameraAnalyzer 생성 (모든 모듈 주입)
    val cameraAnalyzer = remember(context, repCounter, poseClassifier) {
        CameraAnalyzer(
            context,
            repCounter,
            poseClassifier,
            onPoseAnalyzed = { pose, count, feedback ->
                detectedPose = pose
                repCount = count
                if (feedback.isNotEmpty()) {
                    feedbackList = feedback
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setTargetResolution(targetResolution)
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also {
                                it.setAnalyzer(Executors.newSingleThreadExecutor(), cameraAnalyzer)
                            }

                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalysis
                            )
                        } catch (e: Exception) {
                            Log.e("ExerciseCameraScreen", "카메라 바인딩 실패", e)
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // 뼈대 그리기
            detectedPose?.let { pose ->
                PoseOverlay(
                    pose = pose,
                    imageWidth = targetResolution.width,
                    imageHeight = targetResolution.height,
                    isFlipped = true, // 전면 카메라이므로 true
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 분석기 종료 처리
            DisposableEffect(lifecycleOwner) {
                onDispose {
                    cameraAnalyzer.stop()
                }
            }

        } else {
            Text("카메라 권한이 필요합니다.", modifier = Modifier.align(Alignment.Center))
        }

        Button(
            onClick = onNavigateBack,
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopStart)
        ) {
            Text("뒤로")
        }

        // 카운트 및 피드백 UI
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp)
        ) {
            Text(
                text = "COUNT: $repCount",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            // 피드백 리스트 표시
            feedbackList.forEach { feedback ->
                Text(
                    text = feedback,
                    color = Color.Red,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}