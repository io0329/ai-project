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
import android.view.WindowManager

// (PoseFeedback, panelFor 함수는 수정 없음)
data class PoseFeedback(
    val repCount: Int = 0,
    val feedbackList: List<String> = emptyList(),
    val accuracy: Float = 0f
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
    userExerciseId: Long,
    onNavigateBack: () -> Unit,
    // ⭐️ 1. 파라미터 변경: (onShowResult) -> (onNavigateToResult)
    onNavigateToResult: (reps: Int, accuracy: Float, time: Long, path: String?) -> Unit
) {
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
    KeepScreenOn()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var instantFeedback by remember { mutableStateOf(PoseFeedback()) }
    val accuracyList = remember { mutableStateListOf<Float>() }
    var lastRepCount by remember { mutableStateOf(0) }
    var finalRepCount by remember { mutableStateOf(0) }
    var finalAvgAccuracy by remember { mutableStateOf(0f) } // 0.0 ~ 1.0

    // ⭐️ 2. showResultDialog 상태 변수 삭제
    // var showResultDialog by remember { mutableStateOf(false) }

    var startTime by remember { mutableStateOf<Long?>(null) }
    var playTimeInSeconds by remember { mutableStateOf(0L) } // ⭐️ (주의) 이 변수는 performBackAndPost에서만 사용
    var savedVideoFile by remember { mutableStateOf<File?>(null) }

    var cameraHandle by remember { mutableStateOf<CameraHandle?>(null) }
    var exiting by remember { mutableStateOf(false) }

    var shouldRecord by remember { mutableStateOf(false) }
    var askRecordDialog by remember { mutableStateOf(false) }

    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var askLoadDialog by remember { mutableStateOf(false) }

    // (팝업 로직... 수정 없음)
    LaunchedEffect(exerciseMode) {
        if (exerciseMode is ExerciseMode.Record || exerciseMode is ExerciseMode.Competition) {
            askRecordDialog = true
        } else { shouldRecord = false }
        if (exerciseMode is ExerciseMode.Competition) {
            askLoadDialog = true
        } else { pickedVideoUri = null }
    }
    if (askRecordDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("영상 저장할까요?") },
            text = { Text("현재 세션을 영상으로 저장할지 선택하세요.") },
            confirmButton = { TextButton({ shouldRecord = true; askRecordDialog = false }) { Text("예, 저장") } },
            dismissButton  = { TextButton({ shouldRecord = false; askRecordDialog = false }) { Text("아니오") } }
        )
    }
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

    if (!askRecordDialog && !askLoadDialog) {
        LaunchedEffect(askRecordDialog, askLoadDialog) {
            if (!askRecordDialog && !askLoadDialog && startTime == null) {
                startTime = System.currentTimeMillis()
            }
        }

        Box(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxSize().background(Color.Black),
            ) {
                // (카메라 Box... onResult 로직 수정 없음)
                Box(Modifier.weight(1f)) {
                    CameraSurface(
                        exerciseName = exerciseName,
                        shouldRecord = shouldRecord,
                        onResult = { fb, isError, msg ->
                            if (isError) {
                                Log.e("CameraSurface", msg ?: "Unknown")
                            } else {
                                instantFeedback = fb
                                if (fb.repCount > lastRepCount) {
                                    accuracyList.add(fb.accuracy)
                                    lastRepCount = fb.repCount
                                }
                            }
                        },
                        onProvideHandle = { handle -> cameraHandle = handle },
                        onRecordingStarted = { file -> savedVideoFile = file }
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                // (우측 패널... 수정 없음)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = 16.dp, horizontal = 8.dp)
                        .background(Color(0xFF111111), shape = MaterialTheme.shapes.medium)
                ) {
                    panelFor(exerciseMode, pickedVideoUri).run(exerciseName, instantFeedback)
                }
            }

            // (뒤로가기 IconButton... onClick 수정 없음)
            IconButton(
                onClick = {
                    finalRepCount = instantFeedback.repCount
                    finalAvgAccuracy = if (accuracyList.isNotEmpty()) {
                        accuracyList.average().toFloat() // 0.0 ~ 1.0
                    } else { 0f }

                    performBackAndPost(
                        scope = scope,
                        context = context,
                        exiting = exiting,
                        setExiting = { exiting = it },
                        cameraHandle = cameraHandle,
                        startTime = startTime,

                        // ⭐️ 3. setPlayTime 콜백 제거 (performBackAndPost 내부에서만 사용)
                        // setPlayTime = { playTimeInSeconds = it },

                        finalRepCount = finalRepCount,
                        finalAvgAccuracy = finalAvgAccuracy,

                        shouldRecord = shouldRecord,
                        savedVideoFile = savedVideoFile,
                        exerciseMode = exerciseMode,
                        userExerciseId = userExerciseId,

                        // ⭐️ 4. onShowResult -> onNavigateToResult로 변경
                        onNavigateToResult = onNavigateToResult,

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

    // ⭐️ 5. 'if (showResultDialog)' 블록 전체 삭제
    // if (showResultDialog) { ... }
}

/** 뒤로가기 + 서버 전송 */
private fun performBackAndPost(
    scope: CoroutineScope,
    context: Context,
    exiting: Boolean,
    setExiting: (Boolean) -> Unit,
    cameraHandle: CameraHandle?,
    startTime: Long?,

    // ⭐️ 6. setPlayTime 파라미터 제거
    // setPlayTime: (Long) -> Unit,

    finalRepCount: Int,
    finalAvgAccuracy: Float, // (0.0 ~ 1.0 스케일)

    shouldRecord: Boolean,
    savedVideoFile: File?,
    exerciseMode: ExerciseMode,
    userExerciseId: Long,

    // ⭐️ 7. onShowResult -> onNavigateToResult로 변경
    onNavigateToResult: (reps: Int, accuracy: Float, time: Long, path: String?) -> Unit,

    onNavigateBack: () -> Unit
) {
    if (exiting) return
    setExiting(true)

    try { cameraHandle?.stopRecording() } catch (_: Throwable) {}
    try { cameraHandle?.release() } catch (_: Throwable) {}

    val base = startTime ?: System.currentTimeMillis()
    val durationSec = (System.currentTimeMillis() - base) / 1000
    // setPlayTime(durationSec) // ⭐️ (제거)

    if (exerciseMode !is ExerciseMode.Correct) {
        scope.launch {
            val startedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA).format(Date(base))
            val avgAccPercent = (finalAvgAccuracy * 100.0)

            val request = RecordCreateRequest(
                userExerciseId = userExerciseId,
                startedAt = startedAt,
                totalDurationSec = durationSec,
                totalCount = finalRepCount,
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
    }

    // ⭐️ 8. 모드별 결과/종료 로직 수정
    when (exerciseMode) {
        ExerciseMode.Record,
        ExerciseMode.Competition  -> {
            // (경로 생성용) 저장 경로 문자열 준비
            val savePathMessage = when {
                shouldRecord && savedVideoFile != null -> savedVideoFile?.absolutePath
                shouldRecord -> "저장 실패"
                else -> null // "N/A" 대신 null을 전달 (ResultScreen에서 처리)
            }

            // 새 콜백 호출
            onNavigateToResult(
                finalRepCount,
                (finalAvgAccuracy * 100.0).toFloat(), // 0-100 스케일
                durationSec,
                savePathMessage
            )
        }
        ExerciseMode.Correct -> onNavigateBack()
    }
}

/* 화면 고정 유틸 (수정 없음) */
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

@Composable
fun KeepScreenOn() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context.findActivity() ?: return@DisposableEffect onDispose {}
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}