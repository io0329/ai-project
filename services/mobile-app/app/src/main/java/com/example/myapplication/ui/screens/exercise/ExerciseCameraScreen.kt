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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
// ⭐️ 1. TTSManager 임포트 (경로 확인 필수)
import com.example.myapplication.utils.TTSManager

@Composable
fun ExerciseCameraScreen(
    exerciseName: String,
    exerciseType: String, // "교정", "기록", "경쟁", "test" 중 하나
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
    var accuracy by remember { mutableFloatStateOf(0f) }

    val targetResolution = remember { Size(480, 640) } // 세로 버퍼 기준

    val repCounter = remember(exerciseName) { RepCounterFactory.create(exerciseName) }
    val poseClassifier = remember(context, exerciseName) { PoseClassifier(context, exerciseName) }

    val cameraAnalyzer = remember(context, repCounter, poseClassifier) {
        CameraAnalyzer(
            context,
            repCounter,
            poseClassifier,
            onPoseAnalyzed = { pose, count, result ->
                detectedPose = pose
                repCount = count
                if (result.feedbackMessages.isNotEmpty()) {
                    feedbackList = result.feedbackMessages
                    accuracy = result.accuracy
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
        // --- 1. 왼쪽 카메라 영역 ---
        Box(modifier = Modifier.weight(1f)
            .fillMaxHeight()
            .background(Color.DarkGray)
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        previewView.scaleType = PreviewView.ScaleType.FIT_CENTER
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()

                            val preview = Preview.Builder()
                                .setTargetResolution(targetResolution)
                                .build().also {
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

                detectedPose?.let { pose ->
                    PoseOverlay(
                        pose = pose,
                        imageWidth = targetResolution.height, // 640 (가로)
                        imageHeight = targetResolution.width,  // 480 (세로)
                        isFlipped = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }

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
        }

        // --- 2. 오른쪽 패널 영역 (모드 선택) ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(vertical = 16.dp, horizontal = 8.dp)
                .background(Color(0xFF111111))
        ) {
            when (exerciseType) {
                "test" -> TestPanel( // ⬅️ "test" 모드 (피드백/카운트)
                    repCount = repCount,
                    accuracy = accuracy,
                    feedbackList = feedbackList
                )
                "교정" -> CorrectPanel(exerciseName) // ⬅️ "교정" 모드 (예시 이미지)
                "기록" -> RecordPanel()             // ⬅️ "기록" 모드
                "경쟁" -> CompetitionPanel()           // ⬅️ "경쟁" 모드
                else -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("선택된 모드가 없습니다", color = Color.White)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------
// ⬇️ [수정됨] "test" 패널에 TTS 로직 추가
// -------------------------------------------------
@Composable
fun TestPanel(
    repCount: Int,
    accuracy: Float,
    feedbackList: List<String>
) {
    // ⭐️ 2. TTSManager 초기화
    val context = LocalContext.current
    val ttsManager = remember { TTSManager(context) }

    // ⭐️ 3. 마지막 피드백 기억 (중복 음성 방지)
    var lastSpokenFeedback by remember { mutableStateOf("") }

    // ⭐️ 4. 화면이 사라질 때 TTS 종료 (메모리 누수 방지)
    DisposableEffect(Unit) {
        onDispose {
            ttsManager.shutdown()
        }
    }

    // ⭐️ 5. 피드백 리스트가 변경될 때마다 TTS 실행
    LaunchedEffect(feedbackList) {
        val feedbackToSpeak = feedbackList.joinToString(". ")

        // "완벽한 자세"가 아니고, 이전에 말한 피드백과 다를 때만 음성 출력
        if (feedbackToSpeak.isNotEmpty() && feedbackToSpeak != "완벽한 자세입니다!" && feedbackToSpeak != lastSpokenFeedback) {
            ttsManager.speak(feedbackToSpeak)
            lastSpokenFeedback = feedbackToSpeak // 마지막으로 말한 내용 기억
        }
    }

    // --- UI 부분 (기존과 동일) ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = "COUNT: $repCount",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        val accuracyPercent = (accuracy * 100).toInt()
        Text(
            text = "정확도: $accuracyPercent%",
            color = if (accuracyPercent >= 80) Color.Green else if (accuracyPercent >= 50) Color.Yellow else Color.Red,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        feedbackList.forEach { feedback ->
            Text(
                text = feedback,
                color = Color.Red,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/**
 * 모드 2: "교정" - 예시 이미지 슬라이드쇼
 */
@Composable
fun CorrectPanel(exerciseName: String, intervalMs: Long = 300L ) {
    val context = LocalContext.current
    val assetManager = context.assets

    val guide_path = "exercises/guides/$exerciseName"

    val imageFiles = remember(guide_path) {
        try {
            assetManager.list(guide_path)?.sorted()?.toList() ?: emptyList()
        } catch (e: Exception) {
            Log.e("CorrectPanel", "Assets 폴더($guide_path)를 찾을 수 없습니다.", e)
            emptyList()
        }
    }
    var currentIndex by remember { mutableIntStateOf(0) }

    fun loadImage(index: Int): ImageBitmap? {
        return try {
            val fileName = imageFiles[index]
            assetManager.open("$guide_path/$fileName").use { input ->
                BitmapFactory.decodeStream(input).asImageBitmap()
            }
        } catch (e: Exception) {
            val failedFileName = imageFiles.getOrNull(index) ?: "알 수 없는 파일 (인덱스: $index)"
            Log.e("CorrectPanel", "이미지 로딩 실패: $failedFileName (경로: $guide_path)", e)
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
            Text("가이드 이미지를 불러올 수 없습니다.", color = Color.White)
        }
    }
}

/**
 * 모드 3: "기록" (임시 텍스트)
 */
@Composable
fun RecordPanel() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("기록 모드", color = Color.White, fontSize = 24.sp)
        Text("• (TODO) 포즈 검출 및 영상 녹화", color = Color.Red)
    }
}

/**
 * 모드 4: "경쟁" (임시 텍스트)
 */
@Composable
fun CompetitionPanel() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("경쟁 모드", color = Color.White, fontSize = 24.sp)
        Text("• (TODO) 포즈 검출 및 상대방과 비교", color = Color.Blue)
    }
}