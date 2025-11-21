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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults

// ⭐️ 1. 비디오 파일과 서버 기록을 결합할 모델 정의
// (com.example.myapplication.data.ExerciseRecordItem 모델이 존재한다고 가정)
data class LocalVideoRecord(
    val file: File,
    val recordItem: com.example.myapplication.data.ExerciseRecordItem?
)

// ⭐️ 2. RecordScreen.kt의 mapToUiModel 로직을 활용한 기록 표시 정보 유틸리티
// (RecordScreen.kt에서 private 함수이므로, 필요한 로직만 재정의합니다.)
data class RecordDisplayInfo(
    val count: Int,
    val time: String,
    val accuracy: Int
)

// RecordScreen.kt의 mapToUiModel 내부 로직을 기반으로 작성
fun mapToDisplayInfo(apiRecord: com.example.myapplication.data.ExerciseRecordItem): RecordDisplayInfo {
    // RecordScreen.kt의 totalDurationSec, totalCount, avgAccuracy 사용 가정
    val totalDurationSec = apiRecord.totalDurationSec
    val timeDisplay = when {
        totalDurationSec >= 60 -> "${totalDurationSec / 60}분"
        totalDurationSec > 0 -> "${totalDurationSec}초"
        else -> "0초"
    }

    return RecordDisplayInfo(
        count = apiRecord.totalCount,
        time = timeDisplay,
        accuracy = apiRecord.avgAccuracy.toInt()
    )
}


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
    var loadableVideos by remember { mutableStateOf<List<File>>(emptyList()) }
    var loadableVideoRecords by remember { mutableStateOf<List<LocalVideoRecord>?>(null) } // 로드된 영상 목록 상태
    val list = loadableVideoRecords

    // (팝업 로직... 수정 없음)
    LaunchedEffect(exerciseMode) {
        if (exerciseMode is ExerciseMode.Record || exerciseMode is ExerciseMode.Competition) {
            askRecordDialog = true
        } else { shouldRecord = false }
        if (exerciseMode is ExerciseMode.Competition) {
            askLoadDialog = true
        } else { pickedVideoUri = null }
    }

    // =========================================================================
    // ⭐️ (새로 추가/수정된 부분) 1. 영상 저장 요청 다이얼로그 (Ask Record Dialog)
    if (askRecordDialog) {
        AlertDialog(
            // ⭐️ onDismissRequest 수정: 다이얼로그 바깥 터치 시 닫히고 shouldRecord=false 처리
            onDismissRequest = { shouldRecord = false; askRecordDialog = false },
            title = { Text("영상 저장할까요?") },
            text = { Text("현재 세션을 영상으로 저장할지 선택하세요.") },
            confirmButton = {
                TextButton(onClick = { shouldRecord = true; askRecordDialog = false }) {
                    Text("예, 저장")
                }
            },
            dismissButton  = {
                TextButton(onClick = { shouldRecord = false; askRecordDialog = false }) {
                    Text("아니오")
                }
            }
        )
    }
    // =========================================================================

    // 2. 영상 불러오기 다이얼로그 (Ask Load Dialog, 기존 파일의 로직 유지)
    if (askLoadDialog) {
        val authToken = RetrofitClient.accessToken // RetrofitClient.accessToken을 사용한다고 가정

        // 1. 데이터 로드 시작
        LaunchedEffect(Unit) {
            // 로딩 시작 (null로 설정)
            loadableVideoRecords = null
            loadableVideoRecords = loadMatchedVideos(context, exerciseName, authToken)
        }

        AlertDialog(
            onDismissRequest = { askLoadDialog = false; loadableVideoRecords = null },
            title = { Text("비교할 영상 선택") },
            text = {
                val list = loadableVideoRecords

                if (list == null) {
                    // 로딩 중
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (list.isEmpty()) {
                    Text("해당 운동의 저장된 영상이 없거나, 기록 로드에 실패했습니다.")
                } else {
                    // 2. 영상 목록 표시
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp), // 다이얼로그 크기 조절을 위해 높이 제한
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(list) { videoRecord ->
                            val recordInfo = videoRecord.recordItem?.let { mapToDisplayInfo(it) }

                            // 영상 하나를 선택하는 버튼 UI
                            Button(
                                onClick = {
                                    pickedVideoUri = Uri.fromFile(videoRecord.file)
                                    askLoadDialog = false
                                    loadableVideoRecords = null // 리스트 초기화
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0)),
                                contentPadding = PaddingValues(12.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // 파일 이름 (예: pushup_20251116_213000.mp4)
                                    Text(
                                        text = videoRecord.file.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // ⭐️ 기록 정보 표시
                                    if (recordInfo != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("횟수: ${recordInfo.count}회", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                            Text("시간: ${recordInfo.time}", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                            Text("정확도: ${recordInfo.accuracy}%", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                        }
                                    } else {
                                        Text("기록 정보 없음 (서버 미동기화)", fontSize = 12.sp, color = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { askLoadDialog = false; loadableVideoRecords = null }) {
                    Text(if (list?.isNotEmpty() == true) "선택 안 함" else "닫기")
                }
            }
        )
    }

    // 3. 메인 카메라 화면 (두 다이얼로그 상태가 모두 false일 때만 표시)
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
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        // ⭐️ [수정] padding과 shape를 제거하여 화면을 꽉 채우게 변경
                        // .padding(vertical = 16.dp, horizontal = 8.dp) <- 삭제
                        // .background(Color(0xFF111111), shape = MaterialTheme.shapes.medium) <- 삭제 후 아래로 변경
                        .background(Color(0xFF111111)) // 둥근 모서리 없이 배경색만 적용
                ) {
                    // 패널 내용물에 약간의 내부 여백만 줌 (글자가 벽에 붙지 않게)
                    Box(modifier = Modifier.padding(16.dp)) {
                        panelFor(exerciseMode, pickedVideoUri).run(exerciseName, instantFeedback)
                    }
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

// ⭐️ 3. 로컬 비디오와 서버 기록을 매칭하여 불러오는 함수
// (com.example.myapplication.network.RetrofitClient의 apiService를 사용한다고 가정)
suspend fun loadMatchedVideos(
    context: Context,
    exerciseName: String,
    authToken: String?
): List<LocalVideoRecord> {
    if (authToken.isNullOrBlank()) return emptyList()

    // 1. 현재 운동명으로 필터링된 로컬 비디오 파일 목록을 가져옵니다.
    val localFiles = MediaRepository.listVideos(context)
        .filter { it.name.startsWith(exerciseName.lowercase()) }

    // 2. 서버 기록을 불러옴 (비디오 경로 매칭을 위해 전체 기록 중 첫 페이지를 불러온다고 가정)
    val serverRecords: List<com.example.myapplication.data.ExerciseRecordItem> = try {
        val resp = RetrofitClient.apiService.getExerciseRecords(
            token = "Bearer $authToken",
            page = 1, // 첫 페이지 10개만 로드하는 것으로 가정 (성능을 위해 필요 시 페이지네이션 로직 확장 필요)
            exerciseId = null
        )
        resp.data?.records ?: emptyList()
    } catch (e: Exception) {
        Log.e("ExerciseCameraScreen", "❌ 기록 로드 실패", e)
        emptyList()
    }

    // 3. 서버 기록을 비디오 절대 경로(videoPath)로 매핑합니다.
    val recordsByPath = serverRecords
        .filter { !it.videoPath.isNullOrEmpty() }
        .associateBy { it.videoPath!! }

    // 4. 로컬 파일과 서버 기록을 매칭하여 반환합니다.
    return localFiles.map { file ->
        val record = recordsByPath[file.absolutePath]
        LocalVideoRecord(file, record)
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