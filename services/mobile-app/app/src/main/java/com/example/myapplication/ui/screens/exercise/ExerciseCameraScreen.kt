package com.example.myapplication.ui.screens.exercise

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.util.Log
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.myapplication.analysis.CameraAnalyzer
import com.example.myapplication.analysis.counting.RepCounterFactory
import com.example.myapplication.analysis.feedback.PoseClassifier
import com.example.myapplication.analysis.ui.PoseOverlay
import com.google.mlkit.vision.pose.Pose
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

@Composable
fun ExerciseCameraScreen(
    exerciseName: String,
    exerciseType: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val activity = context as? ComponentActivity
    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }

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

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
//            .padding(16.dp) // 바깥 여백만 (원하면 제거)
//            .clip(RoundedCornerShape(16.dp))
            .background(Color.DarkGray)
        ) {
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
        
            // 뒤로가기 버튼 필요하면
            Button(
                onClick = onNavigateBack,
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart)
            ) {
                Text("뒤로")
            }


        }

        //
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(16.dp) // 바깥 여백만 (원하면 제거)
                .background(Color.DarkGray)
        ) {
            when (exerciseType) {
                "test" -> TestPanel(repCount = repCount, feedbackList = feedbackList)
                "교정" -> CorrectPanel(exerciseName)
                "기록" -> RecordPanel()
                "경쟁" -> CompetitionPanel()
                else -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("선택된 모드가 없습니다", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun TestPanel(
    repCount: Int,
    feedbackList: List<String>
) {
    // 카운트 및 피드백 UI
    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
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

@Composable
fun CorrectPanel(exerciseName: String, intervalMs: Long = 300L ) {
    val context = LocalContext.current
    val assetManager = context.assets
//    val guide_path = "exercises/guides/$exerciseName"
    val guide_path = "exercises/guides/Squat_knee-up"

    // assets에서 파일 이름 리스트 가져오기
    val imageFiles = remember {
        assetManager.list(guide_path)?.sorted()?.toList() ?: emptyList()
    }
    var currentIndex by remember { mutableIntStateOf(0) }

    // 이미지 로딩 (assets → Bitmap → ImageBitmap)
    fun loadImage(index: Int): ImageBitmap? {
        return try {
            val fileName = imageFiles[index]
            assetManager.open("$guide_path/$fileName").use { input ->
                BitmapFactory.decodeStream(input).asImageBitmap()
            }
        } catch (e: Exception) {
            null
        }
    }
    val currentImage = remember(currentIndex, imageFiles) {
        if (imageFiles.isNotEmpty()) loadImage(currentIndex) else null
    }

    LaunchedEffect(imageFiles) {
        if (imageFiles.size >= 2) {
            while (true) {
                delay(intervalMs)
                currentIndex = (currentIndex + 1) % imageFiles.size
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (currentImage != null) {
            Image(
                bitmap = currentImage,
                contentDescription = "Guide Image",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16 / 9f)
            )
        } else {
            Text("이미지를 불러올 수 없습니다.", color = Color.White)
        }
    }
}


@Composable
fun RecordPanel() {
    val save_mode = false

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("현재 상태", color = Color.White)
        Text("• 포즈 검출 중", color = Color.Red)
    }
}


@Composable
fun CompetitionPanel() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("현재 상태", color = Color.White)
        Text("• 포즈 검출 중", color = Color.Blue)
    }
}
