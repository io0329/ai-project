package com.example.myapplication.ui.screens.exercise.panels

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.screens.exercise.PoseFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.DisposableEffect
// ⭐️ 1. CorrectPanel에서 가져온 상수 (경로, 태그 등)
private const val TAG = "RecordPanel" // (태그 이름 변경)
private const val DEFAULT_INTERVAL_MS = 300L
private const val ASSET_ROOT = "exercises/guides/"

@Composable
fun RecordPanel(
    exerciseName: String,
    feedback: PoseFeedback,
    // ⭐️ 2. intervalMs 파라미터 추가
    intervalMs: Long = DEFAULT_INTERVAL_MS
) {
    val context = LocalContext.current

    // ⭐️ 3. 가이드 이미지 로드 로직 (CorrectPanel에서 복사)
    val guidePath = remember(exerciseName) { ASSET_ROOT + exerciseName }
    val assetManager = remember { context.assets }
    val imageFiles: List<String> = remember(guidePath) {
        runCatching { assetManager.list(guidePath)?.sorted()?.toList().orEmpty() }
            .onFailure { Log.e(TAG, "Assets not found: $guidePath", it) }
            .getOrElse { emptyList() }
    }
    var index by remember { mutableIntStateOf(0) }
    val currentImage: ImageBitmap? by remember(guidePath, index, imageFiles) {
        mutableStateOf(loadAssetBitmap(assetManager, guidePath, imageFiles.getOrNull(index)))
    }
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }

    // ⭐️ 2. 이전 카운트를 기억할 변수
    var prevCount by remember { mutableIntStateOf(feedback.repCount) }

    // 자원 해제
    DisposableEffect(Unit) {
        onDispose { toneGenerator.release() }
    }

    // ⭐️ 3. 카운트가 올라갈 때마다 소리 재생
    LaunchedEffect(feedback.repCount) {
        if (feedback.repCount > prevCount) {
            // 소리 재생 (TONE_PROP_BEEP 또는 TONE_CDMA_ALERT_CALL_GUARD 등 선택 가능)
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 150) // 150ms 동안 "삑!"
            prevCount = feedback.repCount
        }
    }

    // 만약 feedback.repCount가 0으로 초기화되면 prevCount도 초기화 (재시작 시 필요)
    LaunchedEffect(feedback.repCount) {
        if (feedback.repCount == 0) prevCount = 0
    }
    // ⭐️ 4. 슬라이드쇼 로직 (CorrectPanel에서 복사)
    LaunchedEffect(imageFiles, intervalMs) {
        if (imageFiles.size >= 2 && intervalMs > 0) {
            while (isActive) {
                delay(intervalMs)
                index = (index + 1) % imageFiles.size
            }
        }
    }

    // ---------------- UI ----------------
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 카운트 (유지)
        Text(
            text = "COUNT: ${feedback.repCount}",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        // 정확도 (유지)
        val accuracyPercent = (feedback.accuracy * 100).toInt().coerceIn(0, 100)
        Text(
            text = "정확도: $accuracyPercent%",
            color = when {
                accuracyPercent >= 80 -> Color(0xFF4CAF50) // Green
                accuracyPercent >= 50 -> Color(0xFFFFC107) // Amber
                else -> Color(0xFFF44336)                 // Red
            },
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(Modifier.height(16.dp))

        if (feedback.feedbackList.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))

            feedback.feedbackList.forEach { msg ->
                // 🟢 "전신"이라는 단어가 포함된 메세지(경고)만 보여주고,
                //    나머지 자세 교정 피드백은 무시합니다.
                if (msg.contains("전신")) {
                    Text(
                        text = msg,
                        color = Color(0xFFFF5252), // 경고니까 빨간색 유지
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ⭐️ 5. 가이드 이미지 UI (CorrectPanel에서 복사)
        when {
            currentImage != null -> {
                Image(
                    bitmap = currentImage!!,
                    contentDescription = "Guide Image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16 / 9f)
                )
            }
            imageFiles.isEmpty() -> {
                Text("가이드 이미지가 없습니다.", color = Color.White, fontSize = 16.sp)
            }
            else -> {
                Text("이미지 로딩 실패", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}

// ⭐️ 6. loadAssetBitmap 헬퍼 함수 추가 (CorrectPanel에서 복사)
private fun loadAssetBitmap(
    assetManager: android.content.res.AssetManager,
    guidePath: String,
    fileName: String?
): ImageBitmap? {
    if (fileName.isNullOrEmpty()) return null
    return runCatching {
        assetManager.open("$guidePath/$fileName").use { input ->
            BitmapFactory.decodeStream(input)?.asImageBitmap()
        }
    }.onFailure {
        Log.e(TAG, "Image load failed: $guidePath/$fileName", it)
    }.getOrNull()
}