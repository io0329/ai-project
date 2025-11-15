package com.example.myapplication.ui.screens.guide

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*

// 가이드 페이지 데이터 클래스
data class GuidePage(
    val title: String,
    val description: String,
    val imageRes: Int? = null,  // 이미지 리소스 ID (선택적)
    val emoji: String? = null   // 이미지 대신 이모지 사용 가능
)

@Composable
fun GuideScreen(
    onFinish: () -> Unit,
    fromLogin: Boolean = false
) {
    var currentStep by remember { mutableStateOf(if (fromLogin) 0 else -1) }

    // 가이드 페이지 목록
    val guidePages = remember {
        listOf(
            GuidePage(
                title = "운동 목록",
                description = "다양한 운동을 선택하여\n정확한 자세로 운동하세요",
                emoji = "🏃"
            ),
            GuidePage(
                title = "AI 자세 교정",
                description = "실시간 AI가 운동 자세를\n분석하고 피드백을 제공합니다",
                emoji = "🤖"
            ),
            GuidePage(
                title = "운동 기록",
                description = "운동 횟수, 시간, 정확도를\n자동으로 기록합니다",
                emoji = "📊"
            ),
            GuidePage(
                title = "마일리지 적립",
                description = "운동할 때마다 마일리지를 적립하고\n새로운 운동을 해금하세요",
                emoji = "💰"
            ),
            GuidePage(
                title = "챌린지 도전",
                description = "일일 챌린지를 완료하고\n더 많은 마일리지를 획득하세요",
                emoji = "🎯"
            ),
            GuidePage(
                title = "운동 통계",
                description = "운동 기록을 분석하여\n나의 성장을 확인하세요",
                emoji = "📈"
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PrimaryBlue, PrimaryPurple)
                )
            )
    ) {
        when (currentStep) {
            -1 -> WelcomeStep(
                onYes = { currentStep = 0 },
                onNo = onFinish
            )
            in 0 until guidePages.size -> GuideContentStep(
                page = guidePages[currentStep],
                currentPage = currentStep + 1,
                totalPages = guidePages.size,
                onPrevious = { if (currentStep > 0) currentStep-- },
                onNext = { if (currentStep < guidePages.size - 1) currentStep++ else currentStep++ },
                showPrevious = currentStep > 0
            )
            guidePages.size -> FinalStep(
                onFinish = onFinish
            )
        }
    }
}

@Composable
fun WelcomeStep(
    onYes: () -> Unit,
    onNo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "👋",
            fontSize = 80.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Text(
            "처음이신가요?",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            "PerfectFit 사용법을\n간단히 안내해드리겠습니다",
            fontSize = 18.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onNo,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 2.dp
                )
            ) {
                Text("아니요", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onYes,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("네, 좋아요!", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GuideContentStep(
    page: GuidePage,
    currentPage: Int,
    totalPages: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    showPrevious: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 페이지 인디케이터
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalPages) { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (index == currentPage - 1) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == currentPage - 1) Color.White
                            else Color.White.copy(alpha = 0.3f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 콘텐츠 영역
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 이미지 또는 이모지
            if (page.emoji != null) {
                Text(
                    page.emoji,
                    fontSize = 120.sp,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            } else if (page.imageRes != null) {
                // 실제 이미지 리소스가 있다면 여기서 표시
                // Image(painter = painterResource(id = page.imageRes), ...)
                Text(
                    "🖼️",
                    fontSize = 120.sp,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            }

            Text(
                page.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                page.description,
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 네비게이션 버튼
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showPrevious) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Text("←", fontSize = 24.sp, color = Color.White)
                }
            } else {
                Spacer(modifier = Modifier.size(56.dp))
            }

            Text(
                "$currentPage / $totalPages",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )

            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AccentGreen)
            ) {
                Text("→", fontSize = 24.sp, color = Color.White)
            }
        }
    }
}

@Composable
fun FinalStep(
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "🎉",
            fontSize = 80.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Text(
            "이제 시작합니다!",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            "언제든 홈 탭의 가이드 버튼에서\n다시 볼 수 있습니다",
            fontSize = 18.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 48.dp),
            lineHeight = 28.sp
        )

        Button(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentGreen
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("시작하기", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}