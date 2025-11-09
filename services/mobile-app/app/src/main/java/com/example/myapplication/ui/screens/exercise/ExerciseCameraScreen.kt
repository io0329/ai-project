package com.example.myapplication.ui.screens.exercise

// ⭐️ 1. TTSManager 임포트 (경로 확인 필수)
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.screens.exercise.panels.CameraHandle
import com.example.myapplication.ui.screens.exercise.panels.CameraSurface
import com.example.myapplication.ui.screens.exercise.panels.CompetitionContentPanel
import com.example.myapplication.ui.screens.exercise.panels.ContentPanel
import com.example.myapplication.ui.screens.exercise.panels.CorrectContentPanel
import com.example.myapplication.ui.screens.exercise.panels.MediaRepository
import com.example.myapplication.ui.screens.exercise.panels.RecordContentPanel


data class PoseFeedback(
    val repCount: Int = 0,
    val feedbackList: List<String> = emptyList(),
    val accuracy: Float = 0f
)
fun panelFor(mode: ExerciseMode, latestVideoUri: Uri?): ContentPanel =
    when (mode) {
        is ExerciseMode.Correct     -> CorrectContentPanel()
        is ExerciseMode.Record      -> RecordContentPanel()
        is ExerciseMode.Competition -> CompetitionContentPanel(latestVideoUri)
    }


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCameraScreen(
    exerciseName: String,
    exerciseMode: ExerciseMode, // "교정", "기록", "경쟁", "test" 중 하나
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var feedback by remember { mutableStateOf(PoseFeedback()) }


    var cameraHandle by remember { mutableStateOf<CameraHandle?>(null) }
    val doBack = {
        cameraHandle?.stopRecording()
        cameraHandle?.release()
        onNavigateBack()
    }
    BackHandler { doBack() }


    // Record 시, 녹화를 위한 준비
    var shouldRecord by remember { mutableStateOf(false) }
    var askRecordDialog by remember { mutableStateOf(false) }



    LaunchedEffect(exerciseMode) {
        if (exerciseMode is ExerciseMode.Record) {
            askRecordDialog = true
        } else {
            shouldRecord = false
        }
    }
    // 🔹 팝업 표시
    if (askRecordDialog) {
        AlertDialog(
            onDismissRequest = { /* 닫기 불가 */ },
            title = { Text("영상 저장할까요?") },
            text = { Text("기록 모드입니다. 현재 세션을 영상으로 저장할지 선택하세요.") },
            confirmButton = {
                TextButton(onClick = {
                    shouldRecord = true   // ✅ Yes → 녹화 ON
                    askRecordDialog = false
                }) {
                    Text("예, 저장")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    shouldRecord = false  // ❌ No → 녹화 OFF
                    askRecordDialog = false
                }) {
                    Text("아니오")
                }
            }
        )
    }

    // Competition 시, 불러오기를 위한 준비
    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var askLoadDialog by remember { mutableStateOf(false) }

    // Record처럼 모드 진입 시점에서 트리거
    LaunchedEffect(exerciseMode) {
        if (exerciseMode is ExerciseMode.Competition) {
            askLoadDialog = true
        } else {
            pickedVideoUri = null
        }
    }

    // 🔹 팝업 or 바로 실행
    if (askLoadDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("기존 영상 불러오기") },
            text = { Text("경쟁 모드입니다. 기존 영상을 불러와 비교하시겠어요?") },
            confirmButton = {
                TextButton(onClick = {
                    askLoadDialog = false

                    // 내부 저장소에서 운동명으로 시작하는 파일 검색
                    val allVideos = MediaRepository.listVideos(context)
                    val filtered = allVideos.filter {
                        it.name.startsWith(exerciseName.lowercase())
                    }

                    if (filtered.isNotEmpty()) {
                        // ✅ 있으면 자동 선택
                        pickedVideoUri = Uri.fromFile(filtered.first())
                    } else {
                        // ❌ 없으면 안내 메시지만 띄우기
                        Toast
                            .makeText(context, "해당 운동의 저장된 영상이 없습니다.", Toast.LENGTH_SHORT)
                            .show()
                    }
                }) {
                    Text("예, 불러오기")
                }
            },
            dismissButton = {
                TextButton(onClick = { askLoadDialog = false }) {
                    Text("아니오")
                }
            }
        )
    }

    if (!askRecordDialog and !askLoadDialog) {
        Box(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxSize().background(Color.Black),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 왼쪽: 카메라
                Box(Modifier.weight(1f)) {
                    CameraSurface(
                        exerciseName = exerciseName,
                        shouldRecord = shouldRecord,
                        onResult = { fb, isError, errorMsg ->
                            if (isError) {
                                Log.e("CameraSurface", errorMsg ?: "Unknown error")
                            } else {
                                feedback = fb
                            }
                        },
                        onProvideHandle = { handle -> cameraHandle = handle } // ← 여기!
                    )
                }

                // 오른쪽 패널
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = 16.dp, horizontal = 8.dp)
                        .background(Color(0xFF111111))
                ) {
                    Box(Modifier.fillMaxSize()) {
                        val panel = panelFor(exerciseMode, pickedVideoUri)
                        panel.run(exerciseName, feedback)
                    }
                }
            }
            IconButton(
                onClick = doBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(40.dp)
                    .background(Color(0x55000000), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "뒤로",
                    tint = Color.White
                )
            }
        }
    }

}
