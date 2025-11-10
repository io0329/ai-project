package com.example.myapplication.ui.screens.exercise.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.screens.exercise.PoseFeedback

@Composable
fun RecordPanel(exerciseName: String, feedback: PoseFeedback) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

        // ---------------- UI ----------------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 카운트
            Text(
                text = "COUNT: ${feedback.repCount}",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            // 정확도
            val accuracyPercent = (feedback.accuracy * 100).toInt().coerceIn(0, 100)
            Text(
                text = "정확도: $accuracyPercent%",
                color = when {
                    accuracyPercent >= 80 -> Color(0xFF4CAF50) // Green
                    accuracyPercent >= 50 -> Color(0xFFFFC107) // Amber
                    else -> Color(0xFFF44336)                 // Red
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}