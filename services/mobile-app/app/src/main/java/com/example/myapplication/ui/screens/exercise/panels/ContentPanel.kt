package com.example.myapplication.ui.screens.exercise.panels

import android.net.Uri
import androidx.compose.runtime.Composable
import com.example.myapplication.ui.screens.exercise.PoseFeedback

abstract class ContentPanel {
    @Composable
    abstract fun run(exerciseName: String, feedback: PoseFeedback)
}


// 각 컨텐트 패널 별로 설정
class CorrectContentPanel : ContentPanel() {
    @Composable
    override fun run(exerciseName: String, feedback: PoseFeedback) {
        CorrectPanel(exerciseName = exerciseName, feedback = feedback)
    }
}

class RecordContentPanel : ContentPanel() {
    @Composable
    override fun run(exerciseName: String, feedback: PoseFeedback) {
        RecordPanel(exerciseName = exerciseName, feedback = feedback)
    }
}


// ⭐️ [수정] ContentPanel은 앞서 수정한 그대로 유지 (rivalTotalCount 포함)
class CompetitionContentPanel(
    private val loadUri: Uri?,
    private val rivalTimestamps: List<Long>,
    private val rivalTotalCount: Int
) : ContentPanel() {
    @Composable
    override fun run(exerciseName: String, feedback: PoseFeedback) {
        CompetitionPanel(
            exerciseName = exerciseName,
            feedback = feedback,
            loadUri = loadUri,
            rivalTimestamps = rivalTimestamps,
            rivalTotalCount = rivalTotalCount
        )
    }
}