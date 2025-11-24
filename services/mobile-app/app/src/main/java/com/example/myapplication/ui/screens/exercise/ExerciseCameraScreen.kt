package com.example.myapplication.ui.screens.exercise

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.util.Log
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray

// 데이터 모델
data class LocalVideoRecord(
    val file: File,
    val recordItem: com.example.myapplication.data.ExerciseRecordItem?,
    val timestamps: List<Long> = emptyList()
)

data class RecordDisplayInfo(
    val count: Int,
    val time: String,
    val accuracy: Int
)

fun mapToDisplayInfo(apiRecord: com.example.myapplication.data.ExerciseRecordItem): RecordDisplayInfo {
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

data class PoseFeedback(
    val repCount: Int = 0,
    val feedbackList: List<String> = emptyList(),
    val accuracy: Float = 0f
)

fun panelFor(
    mode: ExerciseMode,
    latestVideoUri: Uri?,
    rivalTimestamps: List<Long>,
    rivalTotalCount: Int
): ContentPanel =
    when (mode) {
        ExerciseMode.Correct     -> CorrectContentPanel()
        ExerciseMode.Record      -> RecordContentPanel()
        ExerciseMode.Competition -> CompetitionContentPanel(latestVideoUri, rivalTimestamps, rivalTotalCount)
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCameraScreen(
    exerciseName: String,
    exerciseMode: ExerciseMode,
    userExerciseId: Long,
    onNavigateBack: () -> Unit,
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
    var finalAvgAccuracy by remember { mutableStateOf(0f) }

    var startTime by remember { mutableStateOf<Long?>(null) }
    val repTimestamps = remember { mutableStateListOf<Long>() }

    var savedVideoFile by remember { mutableStateOf<File?>(null) }
    var cameraHandle by remember { mutableStateOf<CameraHandle?>(null) }
    var exiting by remember { mutableStateOf(false) }

    var shouldRecord by remember { mutableStateOf(false) }
    var askRecordDialog by remember { mutableStateOf(false) }

    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pickedVideoTimestamps by remember { mutableStateOf<List<Long>>(emptyList()) }
    var pickedVideoTotalCount by remember { mutableIntStateOf(0) }

    var askLoadDialog by remember { mutableStateOf(false) }

    // ⭐️ [수정] 리스트 상태 관리 (삭제 시 갱신 위함)
    val loadableVideoRecords = remember { mutableStateListOf<LocalVideoRecord>() }
    var isLoadingVideos by remember { mutableStateOf(false) } // 로딩 상태
    var videoToDelete by remember { mutableStateOf<LocalVideoRecord?>(null) } // 삭제할 영상 임시 저장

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
            onDismissRequest = { shouldRecord = false; askRecordDialog = false },
            title = { Text("영상 저장할까요?") },
            text = { Text("현재 세션을 영상으로 저장할지 선택하세요.") },
            confirmButton = { TextButton(onClick = { shouldRecord = true; askRecordDialog = false }) { Text("예, 저장") } },
            dismissButton = { TextButton(onClick = { shouldRecord = false; askRecordDialog = false }) { Text("아니오") } }
        )
    }

    // ⭐️ [추가] 삭제 확인 다이얼로그
    if (videoToDelete != null) {
        AlertDialog(
            onDismissRequest = { videoToDelete = null },
            title = { Text("영상 삭제") },
            text = { Text("정말 '${videoToDelete!!.file.name}' 영상을 삭제하시겠습니까?\n(복구할 수 없습니다)") },
            confirmButton = {
                TextButton(
                    onClick = {
                        videoToDelete?.let { record ->
                            // 파일 및 JSON 삭제
                            deleteVideoAndJson(record.file)
                            // 리스트에서 제거
                            loadableVideoRecords.remove(record)
                        }
                        videoToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                ) { Text("삭제") }
            },
            dismissButton = { TextButton(onClick = { videoToDelete = null }) { Text("취소") } }
        )
    }

    if (askLoadDialog) {
        val authToken = RetrofitClient.accessToken

        LaunchedEffect(Unit) {
            if (loadableVideoRecords.isEmpty()) { // 중복 로드 방지
                isLoadingVideos = true
                val loaded = loadMatchedVideos(context, exerciseName, authToken)
                loadableVideoRecords.clear()
                loadableVideoRecords.addAll(loaded)
                isLoadingVideos = false
            }
        }

        AlertDialog(
            onDismissRequest = { askLoadDialog = false; loadableVideoRecords.clear() },
            title = { Text("비교할 영상 선택") },
            text = {
                if (isLoadingVideos) {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (loadableVideoRecords.isEmpty()) {
                    Text("해당 운동의 저장된 영상이 없습니다.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(loadableVideoRecords) { videoRecord ->
                            val recordInfo = videoRecord.recordItem?.let { mapToDisplayInfo(it) }

                            // ⭐️ [수정] Row로 감싸서 버튼 + 삭제 아이콘 배치
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // 영상 선택 버튼
                                Button(
                                    onClick = {
                                        pickedVideoUri = Uri.fromFile(videoRecord.file)
                                        pickedVideoTimestamps = videoRecord.timestamps
                                        pickedVideoTotalCount = videoRecord.recordItem?.totalCount ?: 0
                                        askLoadDialog = false
                                        loadableVideoRecords.clear()
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0)),
                                    contentPadding = PaddingValues(12.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(videoRecord.file.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (recordInfo != null) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("횟수: ${recordInfo.count}회", fontSize = 12.sp, color = Color.Gray)
                                                Text("시간: ${recordInfo.time}", fontSize = 12.sp, color = Color.Gray)
                                                Text("정확도: ${recordInfo.accuracy}%", fontSize = 12.sp, color = Color.Gray)
                                            }
                                        } else {
                                            Text("기록 정보 없음", fontSize = 12.sp, color = Color.Red)
                                        }
                                    }
                                }

                                // ⭐️ 삭제 버튼
                                IconButton(
                                    onClick = { videoToDelete = videoRecord },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "삭제", tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { askLoadDialog = false; loadableVideoRecords.clear() }) { Text("닫기") }
            }
        )
    }

    if (!askRecordDialog && !askLoadDialog) {
        LaunchedEffect(askRecordDialog, askLoadDialog) {
            if (!askRecordDialog && !askLoadDialog && startTime == null) {
                startTime = System.currentTimeMillis()
            }
        }

        Box(Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize().background(Color.Black)) {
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

                                    startTime?.let { start ->
                                        val currentRecordTime = System.currentTimeMillis() - start
                                        repTimestamps.add(currentRecordTime)
                                    }
                                }
                            }
                        },
                        onProvideHandle = { handle -> cameraHandle = handle },
                        onRecordingStarted = { file -> savedVideoFile = file }
                    )
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF111111))
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        panelFor(exerciseMode, pickedVideoUri, pickedVideoTimestamps, pickedVideoTotalCount)
                            .run(exerciseName, instantFeedback)
                    }
                }
            }

            IconButton(
                onClick = {
                    finalRepCount = instantFeedback.repCount
                    finalAvgAccuracy = if (accuracyList.isNotEmpty()) accuracyList.average().toFloat() else 0f

                    if (shouldRecord && savedVideoFile != null) {
                        saveRepTimestamps(savedVideoFile!!, repTimestamps)
                    }

                    performBackAndPost(
                        scope = scope,
                        context = context,
                        exiting = exiting,
                        setExiting = { exiting = it },
                        cameraHandle = cameraHandle,
                        startTime = startTime,
                        finalRepCount = finalRepCount,
                        finalAvgAccuracy = finalAvgAccuracy,
                        shouldRecord = shouldRecord,
                        savedVideoFile = savedVideoFile,
                        exerciseMode = exerciseMode,
                        userExerciseId = userExerciseId,
                        onNavigateToResult = onNavigateToResult,
                        onNavigateBack = onNavigateBack
                    )
                },
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp).size(40.dp).background(Color(0x55000000), shape = MaterialTheme.shapes.small)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로", tint = Color.White)
            }
        }
    }
}

// ⭐️ 파일 삭제 헬퍼 함수
fun deleteVideoAndJson(videoFile: File) {
    try {
        // 1. 영상 파일 삭제
        if (videoFile.exists()) videoFile.delete()

        // 2. JSON 파일 삭제
        val jsonFile = File(videoFile.parent, videoFile.nameWithoutExtension + ".json")
        if (jsonFile.exists()) jsonFile.delete()

        Log.d("DeleteVideo", "파일 삭제 완료: ${videoFile.name}")
    } catch (e: Exception) {
        Log.e("DeleteVideo", "파일 삭제 실패", e)
    }
}

fun saveRepTimestamps(videoFile: File, timestamps: List<Long>) {
    try {
        val jsonFile = File(videoFile.parent, videoFile.nameWithoutExtension + ".json")
        val jsonArray = JSONArray(timestamps)
        FileWriter(jsonFile).use { it.write(jsonArray.toString()) }
        Log.d("SaveRecord", "타이밍 데이터 저장 완료: ${jsonFile.absolutePath}")
    } catch (e: Exception) {
        Log.e("SaveRecord", "데이터 저장 실패", e)
    }
}

private fun performBackAndPost(
    scope: CoroutineScope,
    context: Context,
    exiting: Boolean,
    setExiting: (Boolean) -> Unit,
    cameraHandle: CameraHandle?,
    startTime: Long?,
    finalRepCount: Int,
    finalAvgAccuracy: Float,
    shouldRecord: Boolean,
    savedVideoFile: File?,
    exerciseMode: ExerciseMode,
    userExerciseId: Long,
    onNavigateToResult: (reps: Int, accuracy: Float, time: Long, path: String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    if (exiting) return
    setExiting(true)

    try { cameraHandle?.stopRecording() } catch (_: Throwable) {}
    try { cameraHandle?.release() } catch (_: Throwable) {}

    val base = startTime ?: System.currentTimeMillis()
    val durationSec = (System.currentTimeMillis() - base) / 1000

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
                if (!token.isNullOrBlank()) {
                    RetrofitClient.apiService.createRecord("Bearer $token", request)
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    when (exerciseMode) {
        ExerciseMode.Record,
        ExerciseMode.Competition -> {
            val savePathMessage = if (shouldRecord && savedVideoFile != null) savedVideoFile?.absolutePath else null
            onNavigateToResult(finalRepCount, (finalAvgAccuracy * 100.0).toFloat(), durationSec, savePathMessage)
        }
        ExerciseMode.Correct -> onNavigateBack()
    }
}

suspend fun loadMatchedVideos(
    context: Context,
    exerciseName: String,
    authToken: String?
): List<LocalVideoRecord> {
    if (authToken.isNullOrBlank()) return emptyList()

    val localFiles = MediaRepository.listVideos(context)
        .filter { it.name.startsWith(exerciseName.lowercase()) }

    val serverRecords: List<com.example.myapplication.data.ExerciseRecordItem> = try {
        val resp = RetrofitClient.apiService.getExerciseRecords("Bearer $authToken", 1, null)
        resp.data?.records ?: emptyList()
    } catch (e: Exception) { emptyList() }

    val recordsByPath = serverRecords.filter { !it.videoPath.isNullOrEmpty() }.associateBy { it.videoPath!! }

    return localFiles.map { file ->
        val record = recordsByPath[file.absolutePath]

        val jsonFile = File(file.parent, file.nameWithoutExtension + ".json")
        val timestamps = mutableListOf<Long>()
        if (jsonFile.exists()) {
            try {
                val jsonString = jsonFile.readText()
                val jsonArray = JSONArray(jsonString)
                for (i in 0 until jsonArray.length()) {
                    timestamps.add(jsonArray.getLong(i))
                }
            } catch (e: Exception) { e.printStackTrace() }
        }

        LocalVideoRecord(file, record, timestamps)
    }
}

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
        onDispose { activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}