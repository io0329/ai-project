package com.example.myapplication.ui.screens.exercise.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CompetitionPanel() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("경쟁 모드", color = Color.White, fontSize = 24.sp)
        Text("• (TODO) 포즈 검출 및 상대방과 비교", color = Color.Blue)
    }
}