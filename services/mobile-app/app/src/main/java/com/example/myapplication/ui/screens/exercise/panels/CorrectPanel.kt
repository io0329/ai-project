package com.example.myapplication.ui.screens.exercise.panels

import android.graphics.BitmapFactory
import android.media.AudioManager // ⭐️ 추가
import android.media.ToneGenerator // ⭐️ 추가
import android.util.Log
import androidx.compose.foundation.Image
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.screens.exercise.PoseFeedback
import com.example.myapplication.utils.TTSManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private const val TAG = "CorrectPanel"
private const val DEFAULT_INTERVAL_MS = 300L
private const val ASSET_ROOT = "exercises/guides/"

@Composable
fun CorrectPanel(
    exerciseName: String,
    feedback: PoseFeedback,
    intervalMs: Long = DEFAULT_INTERVAL_MS
) {
    val context = LocalContext.current
    val guidePath = remember(exerciseName) { ASSET_ROOT + exerciseName }

    // ---------------- Sound (Beep) ----------------
    // ⭐️ [추가] 카운트 알림음을 위한 ToneGenerator 생성
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }
    var prevCount by remember { mutableIntStateOf(feedback.repCount) }
    val ttsManager = remember { TTSManager(context) }
    var lastSpoken by remember { mutableStateOf("") }

    // ⭐️ [추가] 횟수가 증가하면 소리 재생
    LaunchedEffect(feedback.repCount) {
        if (feedback.repCount > prevCount) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
            prevCount = feedback.repCount

            lastSpoken = ""
        }
        // 리셋 대응
        if (feedback.repCount == 0) prevCount = 0
    }

    // ---------------- TTS ----------------


    // ⭐️ [수정] TTS와 ToneGenerator 리소스 해제
    DisposableEffect(Unit) {
        onDispose {
            ttsManager.shutdown()
            toneGenerator.release() // 소리 리소스 해제
        }
    }

    LaunchedEffect(feedback.feedbackList) {
        val sentence = normalizeFeedback(feedback.feedbackList)
        if (sentence.isNotEmpty() && sentence != "완벽한 자세입니다!" && sentence != lastSpoken) {
            ttsManager.speak(sentence)
            lastSpoken = sentence
        }
    }

    // ---------------- Guides ----------------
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

    // 슬라이드쇼 (이미지가 2장 이상일 때만)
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


        // 피드백
        if (feedback.feedbackList.isEmpty()) {
            Text("피드백 없음", color = Color.Gray, fontSize = 16.sp)
        } else {
            feedback.feedbackList.forEach { fb ->
                Text(
                    text = fb,
                    color = Color(0xFFF44336),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // 가이드 이미지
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
                Text(
                    "가이드 이미지가 없습니다.",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
            else -> {
                Text(
                    "이미지 로딩 실패",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }
    }
}

/* ---------------- Helpers ---------------- */

private fun normalizeFeedback(list: List<String>): String {
    // 공백/중복 마침표 제거 후 한 문장으로
    return list
        .map { it.trim().trimEnd('.', '!', '?') }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(". ")
        .trim()
}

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