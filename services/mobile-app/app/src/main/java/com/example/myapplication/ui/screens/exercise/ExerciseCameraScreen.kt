package com.example.myapplication.ui.screens.exercise

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.screens.exercise.panels.*
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.data.RecordCreateRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PoseFeedback(
    val repCount: Int = 0,
    val feedbackList: List<String> = emptyList(),
    val accuracy: Float = 0f // 0~100(%). 0~1 스케일이면 아래 전송 시 *100 하세요.
)

fun panelFor(mode: ExerciseMode, latestVideoUri: Uri?): ContentPanel =
    when (mode) {
        ExerciseMode.Correct     -> CorrectContentPanel()
        ExerciseMode.Record      -> RecordContentPanel()
        ExerciseMode.Competition -> CompetitionContentPanel(latestVideoUri)
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCameraScreen(
    exerciseName: String,
    exerciseMode: ExerciseMode,
    userExerciseId: Long,              // 서버로 보낼 운동 ID
    onNavigateBack: () -> Unit
) {
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()        // ✅ 이 scope를 performBackAndPost로 전달

    var feedback by remember { mutableStateOf(PoseFeedback()) }
    var showResultDialog by remember { mutableStateOf(false) }
    var startTime by remember { mutableStateOf<Long?>(null) }
    var playTimeInSeconds by remember { mutableStateOf(0L) }
    var savedVideoFile by remember { mutableStateOf<File?>(null) }

    var cameraHandle by remember { mutableStateOf<CameraHandle?>(null) }
    var exiting by remember { mutableStateOf(false) }

    var shouldRecord by remember { mutableStateOf(false) }
    var askRecordDialog by remember { mutableStateOf(false) }

    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var askLoadDialog by remember { mutableStateOf(false) }

    // 진입 시 팝업 상태 세팅
    LaunchedEffect(exerciseMode) {
        if (exerciseMode is ExerciseMode.Record || exerciseMode is ExerciseMode.Competition) {
            askRecordDialog = true
        } else {
            shouldRecord = false
        }
        if (exerciseMode is ExerciseMode.Competition) {
            askLoadDialog = true
        } else {
            pickedVideoUri = null
        }
    }

    // 저장 여부 팝업
    if (askRecordDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("영상 저장할까요?") },
            text = { Text("현재 세션을 영상으로 저장할지 선택하세요.") },
            confirmButton = { TextButton({ shouldRecord = true; askRecordDialog = false }) { Text("예, 저장") } },
            dismissButton  = { TextButton({ shouldRecord = false; askRecordDialog = false }) { Text("아니오") } }
        )
    }

    // 경쟁 모드: 기존 영상 불러오기 팝업
    if (askLoadDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("기존 영상 불러오기") },
            text = { Text("경쟁 모드입니다. 기존 영상을 불러와 비교하시겠어요?") },
            confirmButton = {
                TextButton({
                    askLoadDialog = false
                    val all = MediaRepository.listVideos(context)
                    val filtered = all.filter { it.name.startsWith(exerciseName.lowercase()) }
                    if (filtered.isNotEmpty()) pickedVideoUri = Uri.fromFile(filtered.first())
                    else Toast.makeText(context, "해당 운동의 저장된 영상이 없습니다.", Toast.LENGTH_SHORT).show()
                }) { Text("예, 불러오기") }
            },
            dismissButton = { TextButton({ askLoadDialog = false }) { Text("아니오") } }
        )
    }

    // 두 팝업이 모두 닫힌 뒤 최초 1회 타이머 시작
    if (!askRecordDialog && !askLoadDialog) {
        LaunchedEffect(askRecordDialog, askLoadDialog) {
            if (!askRecordDialog && !askLoadDialog && startTime == null) {
                startTime = System.currentTimeMillis()
            }
        }

        Box(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxSize().background(Color.Black),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 카메라
                Box(Modifier.weight(1f)) {
                    CameraSurface(
                        exerciseName = exerciseName,
                        shouldRecord = shouldRecord,
                        onResult = { fb, isError, msg ->
                            if (isError) Log.e("CameraSurface", msg ?: "Unknown")
                            else feedback = fb
                        },
                        onProvideHandle = { handle -> cameraHandle = handle },
                        onRecordingStarted = { file -> savedVideoFile = file }
                    )
                }

                // 우측 패널
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = 16.dp, horizontal = 8.dp)
                        .background(Color(0xFF111111), shape = MaterialTheme.shapes.medium)
                ) {
                    panelFor(exerciseMode, pickedVideoUri).run(exerciseName, feedback)
                }
            }

            // 뒤로가기 버튼
            IconButton(
                onClick = {
                    performBackAndPost(
                        scope = scope,                       // ✅ 전달
                        context = context,
                        exiting = exiting,
                        setExiting = { exiting = it },
                        cameraHandle = cameraHandle,
                        startTime = startTime,
                        setPlayTime = { playTimeInSeconds = it },
                        feedback = feedback,
                        shouldRecord = shouldRecord,
                        savedVideoFile = savedVideoFile,
                        exerciseMode = exerciseMode,
                        userExerciseId = userExerciseId,
                        onShowResult = { showResultDialog = true },
                        onNavigateBack = onNavigateBack
                    )
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(40.dp)
                    .background(Color(0x55000000), shape = MaterialTheme.shapes.small)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로", tint = Color.White)
            }
        }
    }

    // 결과 다이얼로그
    if (showResultDialog) {
        val minutes = playTimeInSeconds / 60
        val seconds = playTimeInSeconds % 60
        val playTimeFormatted = String.format("%02d:%02d", minutes, seconds)

        val savePathMessage = when {
            shouldRecord && savedVideoFile != null -> savedVideoFile?.absolutePath ?: "저장 실패"
            shouldRecord                            -> "오류: 저장 경로를 가져오지 못했습니다."
            else                                    -> "저장 안 함"
        }

        AlertDialog(
            onDismissRequest = { showResultDialog = false; onNavigateBack() },
            title = { Text("운동 결과") },
            text = {
                Column {
                    Text("총 횟수: ${feedback.repCount}회")
                    Text("평균 정확도: ${String.format("%.1f", feedback.accuracy)}%")
                    Text("운동 시간: $playTimeFormatted")
                    Spacer(Modifier.height(16.dp))
                    Text("저장 경로:", fontWeight = FontWeight.Bold)
                    Text(savePathMessage, fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = { TextButton({ showResultDialog = false; onNavigateBack() }) { Text("확인") } }
        )
    }
}

/** 뒤로가기 + 서버 전송 */
private fun performBackAndPost(
    scope: CoroutineScope,                 // ✅ Compose에서 받은 CoroutineScope 전달
    context: Context,
    exiting: Boolean,
    setExiting: (Boolean) -> Unit,
    cameraHandle: CameraHandle?,
    startTime: Long?,
    setPlayTime: (Long) -> Unit,
    feedback: PoseFeedback,
    shouldRecord: Boolean,
    savedVideoFile: File?,
    exerciseMode: ExerciseMode,
    userExerciseId: Long,
    onShowResult: () -> Unit,
    onNavigateBack: () -> Unit
) {
    if (exiting) return
    setExiting(true)

    // 카메라 자원 정리
    try { cameraHandle?.stopRecording() } catch (_: Throwable) {}
    try { cameraHandle?.release() } catch (_: Throwable) {}

    // 시간 계산
    val base = startTime ?: System.currentTimeMillis()
    val durationSec = (System.currentTimeMillis() - base) / 1000
    setPlayTime(durationSec)

    // 서버 전송
    scope.launch {
        val startedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA).format(Date(base))

        val avgAccPercent = feedback.accuracy.toDouble()
        // 0~1 스케일이면: val avgAccPercent = (feedback.accuracy * 100.0)

        // ExerciseCameraScreen.kt (이제 오류 없음)
        val request = RecordCreateRequest(
            userExerciseId = userExerciseId,       // ✅ Long
            startedAt = startedAt,
            totalDurationSec = durationSec,        // ✅ Long
            totalCount = feedback.repCount,
            avgAccuracy = avgAccPercent,
            savePath = savedVideoFile?.absolutePath
        )

        try {
            val token = RetrofitClient.accessToken
            if (token.isNullOrBlank()) {
                Toast.makeText(context, "토큰이 없어 기록 전송을 건너뜁니다.", Toast.LENGTH_SHORT).show()
            } else {
                val resp = RetrofitClient.apiService.createRecord(
                    token = "Bearer $token",
                    request = request
                )
                if (!resp.success) {
                    Toast.makeText(context, "기록 저장 실패: ${resp.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "기록 저장 오류: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // 모드별 결과/종료
    when (exerciseMode) {
        ExerciseMode.Record,
        ExerciseMode.Competition  -> onShowResult()
        ExerciseMode.Correct -> onNavigateBack()
    }
}

/* 화면 고정 유틸 */

@Composable
fun LockScreenOrientation(orientation: Int) {
    val context = LocalContext.current
    DisposableEffect(context) {
        val activity = context.findActivity() ?: return@DisposableEffect onDispose {}
        val original = activity.requestedOrientation
        if (original != orientation) activity.requestedOrientation = orientation
        onDispose { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }
}

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
