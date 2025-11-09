package com.example.myapplication.ui.screens.exercise.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.screens.exercise.PoseFeedback

@Composable
fun RecordPanel(exerciseName: String, feedback: PoseFeedback) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("기록 모드", color = Color.White, fontSize = 24.sp)
        Text("• (TODO) 포즈 검출 및 영상 녹화", color = Color.Red)
    }
}