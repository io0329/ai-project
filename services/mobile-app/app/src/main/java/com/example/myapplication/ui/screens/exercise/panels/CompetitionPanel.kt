package com.example.myapplication.ui.screens.exercise.panels

import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.myapplication.ui.screens.exercise.PoseFeedback
import kotlinx.coroutines.delay

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun CompetitionPanel(
    exerciseName: String,
    feedback: PoseFeedback,
    loadUri: Uri?,
    rivalTimestamps: List<Long> = emptyList(),
    rivalTotalCount: Int = 0,
    // ⭐️ [추가] 외부에서 재생/정지를 제어하기 위한 변수 (기본값 true)
    shouldPlay: Boolean = true
) {
    val context = LocalContext.current

    // 기록 유무 확인
    val hasRecord = remember(rivalTimestamps, rivalTotalCount) {
        rivalTimestamps.isNotEmpty() || rivalTotalCount > 0
    }

    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }
    var prevCount by remember { mutableIntStateOf(feedback.repCount) }

    LaunchedEffect(feedback.repCount) {
        if (feedback.repCount > prevCount) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
            prevCount = feedback.repCount
        }
        if (feedback.repCount == 0) prevCount = 0
    }

    val exoPlayer = remember(loadUri) {
        loadUri?.let {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(it))
                prepare()
                // ⭐️ [수정] 생성 시 바로 재생하지 않고 shouldPlay 값을 따름
                playWhenReady = shouldPlay
                repeatMode = Player.REPEAT_MODE_OFF
            }
        }
    }

    // ⭐️ [추가] shouldPlay 상태가 바뀌면 플레이어 재생/일시정지 제어
    LaunchedEffect(shouldPlay, exoPlayer) {
        exoPlayer?.let { player ->
            if (shouldPlay) {
                // 이미 끝난 게 아니라면 재생
                if (player.playbackState != Player.STATE_ENDED) {
                    player.play()
                }
            } else {
                player.pause()
            }
        }
    }

    // 라이벌의 현재 카운트 (영상 재생 위치에 따라 변화)
    var rivalCurrentCount by remember { mutableIntStateOf(0) }

    // ⭐️ [수정 핵심] diffCount를 실시간 계산 변수로 유지
    val diffCount = feedback.repCount - rivalCurrentCount

    // 라이벌 영상 종료 여부 상태
    var isRivalEnded by remember { mutableStateOf(false) }

    // 기록이 있을 때 비교 로직 + 영상 종료 체크
    if (hasRecord) {
        LaunchedEffect(exoPlayer) {
            while (true) {
                exoPlayer?.let { player ->
                    // 영상이 끝났는지 확인
                    if (player.playbackState == Player.STATE_ENDED) {
                        isRivalEnded = true
                    } else {
                        isRivalEnded = false
                    }

                    if (player.isPlaying) {
                        val currentPos = player.currentPosition
                        if (rivalTimestamps.isNotEmpty()) {
                            rivalCurrentCount = rivalTimestamps.count { it <= currentPos }
                        } else if (player.duration > 0 && rivalTotalCount > 0) {
                            val progress = currentPos.toFloat() / player.duration.toFloat()
                            rivalCurrentCount = (progress * rivalTotalCount).toInt()
                        }
                    }
                }
                delay(100)
            }
        }
    } else {
        // 기록이 없어도 영상 종료는 체크 (단순 재생 모드)
        LaunchedEffect(exoPlayer) {
            while (true) {
                exoPlayer?.let { player ->
                    if (player.playbackState == Player.STATE_ENDED) {
                        isRivalEnded = true
                    } else {
                        isRivalEnded = false
                    }
                }
                delay(500)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer?.release()
            toneGenerator.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // [UI 분기] 기록이 없으면 안내 메시지, 있으면 배틀 UI 표시
        if (!hasRecord) {
            // --- 기록 없음 안내 ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.DarkGray.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "저장된 기록이 없습니다.",
                        color = Color.LightGray,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "단순 영상 재생 모드로 작동합니다.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            // --- 배틀 상태 메시지 ---
            val statusColor = if (diffCount >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            val statusText = when {
                diffCount >= 2 -> "압도적입니다! 🔥 (+${diffCount})"
                diffCount >= 0 -> "잘하고 있어요! 👍 (+${diffCount})"
                diffCount > -2 -> "조금만 더 힘내요! ⚡️ (${diffCount})"
                else -> "뒤쳐지고 있어요! 쫒아가세요! 🏃 (${diffCount})"
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(statusColor.copy(alpha = 0.2f))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = statusText,
                    color = statusColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.height(12.dp))

            // --- 게이지 바 ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Rival", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))

                val maxBase = maxOf(if (rivalTotalCount > 0) rivalTotalCount else rivalTimestamps.size, feedback.repCount, 1).toFloat()

                Column(modifier = Modifier.weight(1f)) {
                    LinearProgressIndicator(
                        progress = { (rivalCurrentCount / maxBase).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color.Gray,
                        trackColor = Color.DarkGray,
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (feedback.repCount / maxBase).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (diffCount >= 0) Color(0xFF4CAF50) else Color(0xFFF44336),
                        trackColor = Color.DarkGray,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text("Me", color = if (diffCount >= 0) Color(0xFF4CAF50) else Color(0xFFF44336), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(12.dp))

        // --- 카운트 & 정확도 ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val countText = if (hasRecord) {
                val target = if (rivalTotalCount > 0) rivalTotalCount else rivalTimestamps.size
                "COUNT: ${feedback.repCount} / $target"
            } else {
                "COUNT: ${feedback.repCount}"
            }

            Text(
                text = countText,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            val accuracyPercent = (feedback.accuracy * 100).toInt().coerceIn(0, 100)
            Text(
                text = "정확도: $accuracyPercent%",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (feedback.feedbackList.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            feedback.feedbackList.forEach { msg ->
                if (msg.contains("전신")) {
                    Text(
                        text = msg,
                        color = Color(0xFFFF5252),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // --- 영상 영역 ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (loadUri == null) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) { Text("영상 없음", color = Color.Gray) }
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = true
                        }
                    }
                )

                // 라이벌 운동 종료 시 반투명 오버레이 표시
                if (isRivalEnded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "라이벌 운동 종료",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "남은 시간 동안 기록을 갱신하세요! 🔥",
                                color = Color.LightGray,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}