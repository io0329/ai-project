package com.example.myapplication.ui.screens.exercise.panels

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.myapplication.ui.screens.exercise.PoseFeedback

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun CompetitionPanel(
    exerciseName: String,
    feedback: PoseFeedback,
    loadUri: Uri?
) {
    val context = LocalContext.current

    val exoPlayer = remember(loadUri) {
        loadUri?.let {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(it))
                prepare()
                playWhenReady = false
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { exoPlayer?.release() }
    }

    // 🔹 UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ⭐️ 1. Count와 정확도를 Row로 감싸서 양쪽 끝으로 배치
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween, // ⭐️ 양쪽 끝 정렬
            verticalAlignment = Alignment.CenterVertically // (수직 중앙 정렬)
        ) {
            // ⭐️ 2. 카운트 (왼쪽)
            Text(
                text = "COUNT: ${feedback.repCount}",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            // ⭐️ 3. 정확도 (오른쪽)
            val accuracyPercent = (feedback.accuracy * 100).toInt().coerceIn(0, 100)
            Text(
                text = "정확도: $accuracyPercent%",
                color = when {
                    accuracyPercent >= 80 -> Color(0xFF4CAF50) // Green
                    accuracyPercent >= 50 -> Color(0xFFFFC107) // Amber
                    else -> Color(0xFFF44336)                 // Red
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
                // (modifier = Modifier.padding(top = 8.dp) 삭제)
            )
        }

        Spacer(Modifier.height(8.dp)) // ⭐️ 텍스트와 비디오 사이 간격

        // --- 2️⃣ 영상 영역 ---
        if (loadUri == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16 / 9f)
                    .weight(1f) // 남은 공간 채우기
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Text("불러온 영상이 없습니다.", color = Color.LightGray)
            }
        } else {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16 / 9f)
                    .weight(1f), // 남은 공간 채우기
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                    }
                }
            )
        }

        Spacer(Modifier.height(8.dp))

        // --- 4️⃣ 제어버튼 (선택적) ---
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { exoPlayer?.playWhenReady = true }) { Text("재생") }
            Button(onClick = { exoPlayer?.pause() }) { Text("일시정지") }
            Button(onClick = { exoPlayer?.seekTo(0) }) { Text("처음으로") }
        }
    }
}