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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

    // 🔹 ExoPlayer 준비 (영상 재생용)
    val exoPlayer = remember(loadUri) {
        loadUri?.let {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(it))
                prepare()
                playWhenReady = false
            }
        }
    }

    // 🔹 해제 (메모리 누수 방지)
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer?.release()
        }
    }

    // 🔹 UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- 1️⃣ 제목/운동명 표시 ---
        Text(
            text = "$exerciseName - 경쟁모드",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        // --- 2️⃣ 영상 영역 ---
        if (loadUri == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16 / 9f)
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Text("불러온 영상이 없습니다.", color = Color.LightGray)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // ✅ UI 안에서 호출하면 안전
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16 / 9f),
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = true
                        }
                    }
                )
            }
        }

        // --- 3️⃣ 피드백 결과 표시 ---
//        Card(
//            modifier = Modifier.fillMaxWidth(),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFF222222))
//        ) {
//            Column(modifier = Modifier.padding(12.dp)) {
//                Text("피드백 요약", color = Color.White, fontWeight = FontWeight.Bold)
//                Spacer(Modifier.height(6.dp))
//                Text(
//                    text = feedback.feedbackList,
//                    color = Color(0xFFCCCCCC),
//                    lineHeight = 20.sp
//                )
//            }
//        }

        // --- 4️⃣ 제어버튼 (선택적) ---
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { exoPlayer?.playWhenReady = true }) { Text("재생") }
            Button(onClick = { exoPlayer?.pause() }) { Text("일시정지") }
            Button(onClick = { exoPlayer?.seekTo(0) }) { Text("처음으로") }
        }
    }
}
