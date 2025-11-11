// ui/screens/result/ResultScreen.kt (⭐️ 새 파일)

package com.example.myapplication.ui.screens.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.navigation.AppRoutes // (AppRoutes 경로 확인)
import com.example.myapplication.ui.theme.LightGray // (테마 경로 확인)
import com.example.myapplication.ui.theme.PrimaryBlue // (테마 경로 확인)

@Composable
fun ResultScreen(
    navController: NavController,
    reps: Int,
    accuracy: Float, // (0.0 ~ 100.0)
    timeInSeconds: Long,
    path: String? // (N/A 또는 파일 경로)
) {
    val minutes = timeInSeconds / 60
    val seconds = timeInSeconds % 60
    val playTimeFormatted = String.format("%02d:%02d", minutes, seconds)

    val savePathMessage = when {
        path == "N/A" -> "저장 안 함"
        path == "저장 실패" -> "저장 실패"
        path == null -> "저장 안 함"
        else -> path
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "운동 결과",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(32.dp))

                // 횟수
                ResultRow(title = "총 횟수", value = "${reps}회")
                // 정확도
                ResultRow(title = "평균 정확도", value = "${String.format("%.1f", accuracy)}%")
                // 시간
                ResultRow(title = "운동 시간", value = playTimeFormatted)

                Spacer(modifier = Modifier.height(24.dp))

                // 저장 경로
                Text("저장 경로:", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(
                    savePathMessage,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        // "확인" 버튼을 누르면 홈 화면으로 이동
                        navController.navigate(AppRoutes.HOME) {
                            // 운동 화면 스택(Detail, Camera, Result)을 모두 제거
                            popUpTo(AppRoutes.AUTH_GRAPH) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("확인", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ResultRow(title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 18.sp, color = Color.Gray)
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}