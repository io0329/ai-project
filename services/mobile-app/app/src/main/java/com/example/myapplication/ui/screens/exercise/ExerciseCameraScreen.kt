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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray

// ... (기존 데이터 모델 유지) ...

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

// ContentPanel Factory & Interfaces
interface ContentPanel {
    @Composable
    fun run(exerciseName: String, feedback: PoseFeedback)
}

class CorrectContentPanel : ContentPanel {
    @Composable
    override fun run(exerciseName: String, feedback: PoseFeedback) {
        CorrectPanel(exerciseName, feedback)
    }
}

class RecordContentPanel : ContentPanel {
    @Composable
    override fun run(exerciseName: String, feedback: PoseFeedback) {
        RecordPanel(exerciseName, feedback)
    }
}

class CompetitionContentPanel(
    private val uri: Uri?,
    private val timestamps: List<Long>,
    private val totalCount: Int,
    private val shouldPlay: Boolean
) : ContentPanel {
    @Composable
    override fun run(exerciseName: String, feedback: PoseFeedback) {
        CompetitionPanel(
            exerciseName = exerciseName,
            feedback = feedback,
            loadUri = uri,
            rivalTimestamps = timestamps,
            rivalTotalCount = totalCount,
            shouldPlay = shouldPlay
        )
    }
}

fun panelFor(
    mode: ExerciseMode,
    latestVideoUri: Uri?,
    rivalTimestamps: List<Long>,
    rivalTotalCount: Int,
    shouldPlay: Boolean
): ContentPanel =
    when (mode) {
        ExerciseMode.Correct     -> CorrectContentPanel()
        ExerciseMode.Record      -> RecordContentPanel()
        ExerciseMode.Competition -> CompetitionContentPanel(latestVideoUri, rivalTimestamps, rivalTotalCount, shouldPlay)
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

    // 파일 상태 변수 (초기값 null)
    var savedVideoFile by remember { mutableStateOf<File?>(null) }

    var cameraHandle by remember { mutableStateOf<CameraHandle?>(null) }
    var exiting by remember { mutableStateOf(false) }

    // State Variables
    var shouldRecord by remember { mutableStateOf(false) }
    var userWantsToRecord by remember { mutableStateOf(false) }
    var askRecordDialog by remember { mutableStateOf(false) }

    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pickedVideoTimestamps by remember { mutableStateOf<List<Long>>(emptyList()) }
    var pickedVideoTotalCount by remember { mutableIntStateOf(0) }

    var askLoadDialog by remember { mutableStateOf(false) }

    val loadableVideoRecords = remember { mutableStateListOf<LocalVideoRecord>() }
    var isLoadingVideos by remember { mutableStateOf(false) }
    var videoToDelete by remember { mutableStateOf<LocalVideoRecord?>(null) }

    // Count & Wait States
    var countdownValue by remember { mutableIntStateOf(0) }
    var isWaitingForBody by remember { mutableStateOf(false) }
    var isDetectionPaused by remember { mutableStateOf(false) }

    LaunchedEffect(exerciseMode) {
        if (exerciseMode is ExerciseMode.Record || exerciseMode is ExerciseMode.Competition) {
            askRecordDialog = true
        }
        if (exerciseMode is ExerciseMode.Competition) {
            askLoadDialog = true
        } else { pickedVideoUri = null }
    }

    // 2초 대기 타이머
    LaunchedEffect(isDetectionPaused) {
        if (isDetectionPaused) {
            delay(2000L)
            isDetectionPaused = false
        }
    }

    // 감지 로직: 전신 경고가 없는가?
    val isBodyVisible = remember(instantFeedback.feedbackList) {
        instantFeedback.feedbackList.none { it.contains("전신") }
    }

    LaunchedEffect(isBodyVisible, isWaitingForBody, isDetectionPaused) {
        if (isWaitingForBody && !isDetectionPaused && isBodyVisible) {
            delay(500L)
            if (instantFeedback.feedbackList.none { it.contains("전신") }) {
                isWaitingForBody = false
                countdownValue = 3
            }
        }
    }

    // ⭐️ [수정 1] 카운트다운 완료 시 파일을 미리 생성합니다.
    LaunchedEffect(countdownValue) {
        if (countdownValue > 0) {
            delay(1000L)
            countdownValue -= 1

            if (countdownValue == 0) {
                startTime = System.currentTimeMillis()
                if (userWantsToRecord) {
                    // 녹화 시작 전에 파일을 먼저 만들어서 상태 변수에 저장합니다.
                    val (file, _) = MediaRepository.prepareCameraXFileOutput(context, exerciseName)
                    savedVideoFile = file

                    // 그 다음 녹화 시작 신호를 보냅니다.
                    shouldRecord = true
                }
            }
        }
    }

    // --- Dialogs ---

    if (askRecordDialog) {
        AlertDialog(
            onDismissRequest = {
                userWantsToRecord = false
                askRecordDialog = false
                if (exerciseMode !is ExerciseMode.Competition) {
                    isWaitingForBody = true
                    isDetectionPaused = true
                }
            },
            title = { Text("영상 저장할까요?") },
            text = { Text("확인을 누르고 카메라 앞에 서면 자동으로 시작됩니다.") },
            confirmButton = {
                TextButton(onClick = {
                    userWantsToRecord = true
                    askRecordDialog = false
                    if (exerciseMode !is ExerciseMode.Competition) {
                        isWaitingForBody = true
                        isDetectionPaused = true
                    }
                }) { Text("예, 저장") }
            },
            dismissButton = {
                TextButton(onClick = {
                    userWantsToRecord = false
                    askRecordDialog = false
                    if (exerciseMode !is ExerciseMode.Competition) {
                        isWaitingForBody = true
                        isDetectionPaused = true
                    }
                }) { Text("아니오") }
            }
        )
    }

    if (videoToDelete != null) {
        AlertDialog(
            onDismissRequest = { videoToDelete = null },
            title = { Text("영상 삭제") },
            text = { Text("정말 삭제하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = {
                    videoToDelete?.let { deleteVideoAndJson(it.file); loadableVideoRecords.remove(it) }
                    videoToDelete = null
                }, colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)) { Text("삭제") }
            },
            dismissButton = { TextButton(onClick = { videoToDelete = null }) { Text("취소") } }
        )
    }

    if (askLoadDialog) {
        val authToken = RetrofitClient.accessToken
        LaunchedEffect(Unit) {
            if (loadableVideoRecords.isEmpty()) {
                isLoadingVideos = true
                val loaded = loadMatchedVideos(context, exerciseName, authToken)
                loadableVideoRecords.clear(); loadableVideoRecords.addAll(loaded); isLoadingVideos = false
            }
        }
        AlertDialog(
            onDismissRequest = {
                askLoadDialog = false; loadableVideoRecords.clear()
                isWaitingForBody = true
                isDetectionPaused = true
            },
            title = { Text("비교할 영상 선택") },
            text = {
                if (isLoadingVideos) CircularProgressIndicator()
                else if (loadableVideoRecords.isEmpty()) Text("해당 운동의 저장된 영상이 없습니다.")
                else LazyColumn(modifier = Modifier.heightIn(max=300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(loadableVideoRecords) { videoRecord ->
                        val recordInfo = videoRecord.recordItem?.let { mapToDisplayInfo(it) }

                        Button(
                            onClick = {
                                pickedVideoUri = Uri.fromFile(videoRecord.file)
                                pickedVideoTimestamps = videoRecord.timestamps
                                pickedVideoTotalCount = videoRecord.recordItem?.totalCount ?: 0
                                askLoadDialog = false; loadableVideoRecords.clear()
                                isWaitingForBody = true
                                isDetectionPaused = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = videoRecord.file.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    IconButton(
                                        onClick = { videoToDelete = videoRecord },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "삭제", tint = Color.Gray)
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                if (recordInfo != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("횟수: ${recordInfo.count}회", fontSize = 13.sp, color = Color.DarkGray)
                                        Text("시간: ${recordInfo.time}", fontSize = 13.sp, color = Color.DarkGray)
                                        Text("정확도: ${recordInfo.accuracy}%", fontSize = 13.sp, color = Color.DarkGray)
                                    }
                                } else {
                                    Text("기록 정보 없음", fontSize = 12.sp, color = Color.Red)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    askLoadDialog = false; loadableVideoRecords.clear()
                    isWaitingForBody = true
                    isDetectionPaused = true
                }) { Text("닫기") }
            }
        )
    }

    if (!askRecordDialog && !askLoadDialog) {
        LaunchedEffect(askRecordDialog, askLoadDialog) {
            if (exerciseMode is ExerciseMode.Correct && startTime == null) {
                startTime = System.currentTimeMillis()
            }
        }

        Box(Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                Box(Modifier.weight(1f)) {
                    // ⭐️ [수정 2] 미리 만든 savedVideoFile을 CameraSurface에 전달합니다.
                    CameraSurface(
                        exerciseName = exerciseName,
                        shouldRecord = shouldRecord,
                        outputFile = savedVideoFile, // <-- 전달!

                        onResult = { fb, isError, msg ->
                            if (isError) Log.e("CameraSurface", msg ?: "Error")
                            else {
                                instantFeedback = fb
                                if (startTime != null && fb.repCount > lastRepCount) {
                                    accuracyList.add(fb.accuracy); lastRepCount = fb.repCount
                                    startTime?.let { start -> repTimestamps.add(System.currentTimeMillis() - start) }
                                }
                            }
                        },
                        onProvideHandle = { handle -> cameraHandle = handle },
                        // 이미 위에서 생성해서 할당했으므로 여기서는 아무것도 안 해도 됩니다.
                        onRecordingStarted = { }
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF111111))) {
                    Box(modifier = Modifier.padding(16.dp)) {

                        val shouldPlayRival = if (exerciseMode is ExerciseMode.Competition) shouldRecord else true

                        panelFor(
                            mode = exerciseMode,
                            latestVideoUri = pickedVideoUri,
                            rivalTimestamps = pickedVideoTimestamps,
                            rivalTotalCount = pickedVideoTotalCount,
                            shouldPlay = shouldPlayRival
                        ).run(exerciseName, instantFeedback)
                    }
                }
            }

            IconButton(
                onClick = {
                    finalRepCount = instantFeedback.repCount
                    finalAvgAccuracy = if (accuracyList.isNotEmpty()) accuracyList.average().toFloat() else 0f
                    if (shouldRecord && savedVideoFile != null) saveRepTimestamps(savedVideoFile!!, repTimestamps)
                    performBackAndPost(scope, context, exiting, { exiting = it }, cameraHandle, startTime, finalRepCount, finalAvgAccuracy, shouldRecord, savedVideoFile, exerciseMode, userExerciseId, onNavigateToResult, onNavigateBack)
                },
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp).size(40.dp).background(Color(0x55000000), shape = MaterialTheme.shapes.small)
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) }

            if (isWaitingForBody || isDetectionPaused) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = if (isDetectionPaused) "준비하세요..." else "전신이 나오게 서주세요",
                            color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold
                        )
                        if (!isDetectionPaused) {
                            Spacer(Modifier.height(8.dp))
                            Text("인식되면 운동이 시작됩니다", color = Color.LightGray, fontSize = 18.sp)
                        }
                    }
                }
            }

            if (countdownValue > 0) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                    Text(countdownValue.toString(), color = Color.White, fontSize = 150.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

// ... (하단 헬퍼 함수들 유지) ...
fun deleteVideoAndJson(videoFile: File) {
    try {
        if (videoFile.exists()) videoFile.delete()
        val jsonFile = File(videoFile.parent, videoFile.nameWithoutExtension + ".json")
        if (jsonFile.exists()) jsonFile.delete()
        Log.d("Delete", "Deleted ${videoFile.name}")
    } catch (e: Exception) { Log.e("Delete", "Failed", e) }
}
fun saveRepTimestamps(videoFile: File, timestamps: List<Long>) {
    try {
        val jsonFile = File(videoFile.parent, videoFile.nameWithoutExtension + ".json")
        val jsonArray = JSONArray(timestamps)
        FileWriter(jsonFile).use { it.write(jsonArray.toString()) }
        Log.d("Save", "Saved timestamps")
    } catch (e: Exception) { Log.e("Save", "Failed", e) }
}
private fun performBackAndPost(scope: CoroutineScope, context: Context, exiting: Boolean, setExiting: (Boolean) -> Unit, cameraHandle: CameraHandle?, startTime: Long?, finalRepCount: Int, finalAvgAccuracy: Float, shouldRecord: Boolean, savedVideoFile: File?, exerciseMode: ExerciseMode, userExerciseId: Long, onNavigateToResult: (reps: Int, accuracy: Float, time: Long, path: String?) -> Unit, onNavigateBack: () -> Unit) {
    if (exiting) return
    setExiting(true)
    try { cameraHandle?.stopRecording() } catch (_: Throwable) {}
    try { cameraHandle?.release() } catch (_: Throwable) {}
    val base = startTime ?: System.currentTimeMillis()
    val durationSec = (System.currentTimeMillis() - base) / 1000

    if (exerciseMode !is ExerciseMode.Correct) {
        scope.launch {
            val request = RecordCreateRequest(userExerciseId, SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA).format(Date(base)), durationSec, finalRepCount, (finalAvgAccuracy * 100.0), savedVideoFile?.absolutePath)
            try { RetrofitClient.apiService.createRecord("Bearer ${RetrofitClient.accessToken}", request) } catch (e: Exception) { e.printStackTrace() }
        }
    }
    when (exerciseMode) {
        ExerciseMode.Record, ExerciseMode.Competition -> onNavigateToResult(finalRepCount, (finalAvgAccuracy * 100.0).toFloat(), durationSec, if (shouldRecord && savedVideoFile != null) savedVideoFile?.absolutePath else null)
        ExerciseMode.Correct -> onNavigateBack()
    }
}
suspend fun loadMatchedVideos(context: Context, exerciseName: String, authToken: String?): List<LocalVideoRecord> {
    if (authToken.isNullOrBlank()) return emptyList()
    val localFiles = MediaRepository.listVideos(context).filter { it.name.startsWith(exerciseName.lowercase()) }
    val serverRecords = try { RetrofitClient.apiService.getExerciseRecords("Bearer $authToken", 1, null).data?.records ?: emptyList() } catch (e: Exception) { emptyList() }
    val recordsByPath = serverRecords.filter { !it.videoPath.isNullOrEmpty() }.associateBy { it.videoPath!! }
    return localFiles.map { file ->
        val jsonFile = File(file.parent, file.nameWithoutExtension + ".json")
        val timestamps = mutableListOf<Long>()
        if (jsonFile.exists()) { runCatching { JSONArray(jsonFile.readText()).let { arr -> for (i in 0 until arr.length()) timestamps.add(arr.getLong(i)) } } }
        LocalVideoRecord(file, recordsByPath[file.absolutePath], timestamps)
    }
}
@Composable fun LockScreenOrientation(orientation: Int) {
    val context = LocalContext.current
    DisposableEffect(context) {
        val activity = context.findActivity() ?: return@DisposableEffect onDispose {}
        val original = activity.requestedOrientation; if (original != orientation) activity.requestedOrientation = orientation
        onDispose { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }
}
@Composable fun KeepScreenOn() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context.findActivity() ?: return@DisposableEffect onDispose {}
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}
fun Context.findActivity(): Activity? = when (this) { is Activity -> this; is ContextWrapper -> baseContext.findActivity(); else -> null }