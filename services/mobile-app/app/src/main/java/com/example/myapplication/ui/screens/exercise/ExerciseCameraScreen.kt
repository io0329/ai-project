package com.example.myapplication.ui.screens.exercise

// ⭐️ 1. TTSManager 임포트 (경로 확인 필수)
import android.Manifest
import android.R.attr.mode
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.screens.exercise.panels.CameraSurface
import com.example.myapplication.ui.screens.exercise.panels.CompetitionPanel
import com.example.myapplication.ui.screens.exercise.panels.CorrectPanel
import com.example.myapplication.ui.screens.exercise.panels.ExerciseCameraViewModel
import com.example.myapplication.ui.screens.exercise.panels.RecordPanel
import kotlin.String


@Composable
fun ExerciseCameraScreen(
    exerciseName: String,
    exerciseMode: ExerciseMode, // "교정", "기록", "경쟁", "test" 중 하나
    onNavigateBack: () -> Unit,
    vm: ExerciseCameraViewModel = viewModel()
) {
    val step = vm.step

    Row(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 왼쪽: 카메라/전처리
        Box(Modifier.weight(1f)) {
            when (exerciseMode) {
                is ExerciseMode.Correct -> {
                    // 촬영 X, 분석만
                    CameraSurface()
                }
                is ExerciseMode.Record -> {
                    // 촬영 O, 저장 O
                    CameraSurface()
                }
                is ExerciseMode.Competition -> {
                    // 촬영X, 저장X, 재생 전용 (가장 최근 영상 로드)
                    CameraSurface()
                }
            }
        }

        // --- 2. 오른쪽 패널 영역 (모드 선택) ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(vertical = 16.dp, horizontal = 8.dp)
                .background(Color(0xFF111111))
        ) {
            Box(Modifier.weight(1f)) {
                when (exerciseMode) {
                    is ExerciseMode.Correct -> CorrectPanel()
                    is ExerciseMode.Record -> RecordPanel()
                    is ExerciseMode.Competition -> CompetitionPanel()
                }
            }
        }
    }
}
