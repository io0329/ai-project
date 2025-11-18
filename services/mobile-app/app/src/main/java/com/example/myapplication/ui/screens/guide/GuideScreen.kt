package com.example.myapplication.ui.screens.guide

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.ui.theme.AccentGreen
import com.example.myapplication.ui.theme.PrimaryBlue
import com.example.myapplication.ui.theme.PrimaryPurple

// 가이드 페이지 데이터 클래스
data class GuidePage(
    val title: String,
    val description: String,
    val imageRes: Int  // ⭐️ 이미지 리소스 ID (필수)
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
                // Guide-01: 앱 소개
                title = "우리의 \"PerfectFit\"을 소개합니다",
                description = "전문 트레이너와의 상담 없이, 여러분의 안전한 '홈트레이닝'을\nAI-Hub의 자료와 AI 기술을 통해 간단히 도와드립니다.",
                imageRes = R.drawable.guide_01_icon
            )
            ,GuidePage(
                // Guide-01-01: 주의사항
                title = "운동에 앞서, 미리 준비해주세요.",
                description = "PerfectFit을 실행하는 스마트폰을 거치할 '삼각대'를\n준비해주시고, 충분한 공간을 마련해주세요.",
                imageRes = R.drawable.guide_01_01_caution
            ),
            GuidePage(
                // Guide-02 : 홈화면
                title = "\"홈 화면\"은 이렇게 구성되어 있습니다.",
                description = "[홈 화면]에서 여러분들이 운동을 얼마나 열심히 하고 있는지\n언제든 쉽고 간단하게 확인하실 수 있도록 준비했습니다.",
                imageRes = R.drawable.guide_02_home
            ),
            GuidePage(
                // Guide-03 : 운동선택
                title = "어떤 운동을 할 지 골라보세요.",
                description = "[운동] 탭을 눌러 운동 선택 화면으로 오시면\n'서서', '엎드려서', '누워서' 하는 운동을 고르실 수 있습니다.",
                imageRes = R.drawable.guide_03_exercises
            ),
            GuidePage(
                // Guide-04 : 운동모드 구성
                title = "다양한 \"운동 모드\"가 준비되어 있습니다.",
                description = "각 운동마다 '교정모드', '기록모드', '경쟁모드' 중\n하나를 골라서 원하는 방식으로 운동하실 수 있습니다.",
                imageRes = R.drawable.guide_04_mode_select
            ),
            GuidePage(
                // Guide-05 : 운동 시작(교정)
                title = "운동을 처음 해본다면 \"교정\"을 추천",
                description = "운동을 1회 할 때마다 AI가 자세를 분석하여\n교정을 위한 피드백을 음성(TTS)으로 지원 해드립니다.",
                imageRes = R.drawable.guide_05_exercise_mode_correct
            ),
            GuidePage(
                // Guide-06 : 운동 시작(기록)
                title = "실전으로 \"기록\"을 남겨보고 싶다면",
                description = "운동을 정말로 얼마나 많이, 얼마나 정확히 했는지 기록합니다,\n영상으로 남겨보고 싶으시다면 \"영상저장\" 시 체크 해주세요.",
                imageRes = R.drawable.guide_06_exercise_mode_record
            ),
            GuidePage(
                // Guide-07 : 운동 시작(경쟁)
                title = "과거의 자신과 \"경쟁\"을 해보고 싶나요?",
                description = "기록모드에서 저장된 영상을 다시 불러와\n자신의 운동과 비교하며 운동을 해보실 수도 있습니다.",
                imageRes = R.drawable.guide_07_exercise_mode_competition
            ),
            GuidePage(
                // Guide-08 : 운동 끝
                title = "운동이 끝나셨다면",
                description = "'뒤로가기'를 누르면, 자동으로 운동이 종료됩니다.\n종료 시, 자신의 운동량을 간단히 확인하실 수 있습니다.",
                imageRes = R.drawable.guide_08_exercise_end
            ),
            GuidePage(
                // Guide-09 : 운동 기록
                title = "얼마나 운동했는지 확인하실 수 있습니다.",
                description = "지금까지의 자신이 했던 운동들의 운동 시간, 정확도, 횟수를\n[통계화면]에서 기록목록과 함께 그래프로 확인할 수 있습니다.",
                imageRes = R.drawable.guide_09_statistics
            ),
            GuidePage(
                // Guide-10 : 오늘의 목표
                title = "\"오늘의 목표\"로 꾸준한 운동을 도와드립니다.",
                description = "매일 매일 가능한 \"오늘의 목표\"는 [홈 화면]에서\n얼마나 달성했는지 확인하실 수 있습니다.",
                imageRes = R.drawable.guide_10_home_challenge
            ),
            GuidePage(
                // Guide-11 : 마일리지
                title = "받은 \"마일리지\"로 운동을 구매하세요",
                description = "\"오늘의 목표\"를 달성할 때마다 \"마일리지\"를 받게 되며\n마일리지로 [상점]에서 새로운 운동을 구매하실 수 있습니다.",
                imageRes = R.drawable.guide_11_mileage
            ),
            GuidePage(
                // Guide-12 : 회원정보
                title = "\"회원정보\" 확인 및 수정",
                description = "회원님의 정보를 다시 확인하거나 수정하고 싶다면\n[회원 정보] 탭에서 진행하실 수 있습니다.",
                imageRes = R.drawable.guide_12_user_info
            ),
            GuidePage(
                // Guide-13 : 문의사항
                title = "궁금하거나 전달할 사항이 있으시다면",
                description = "불편한 점이나 궁금한 점이 있다면\n언제든 [회원 정보] 탭에서 \"문의하기\" 메뉴를 이용해주세요.",
                imageRes = R.drawable.guide_13_suggestion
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
            // ⭐️ 실제 이미지 표시
            Image(
                painter = painterResource(id = page.imageRes),
                contentDescription = page.title,
                modifier = Modifier
                    .size(500.dp)
                    .padding(bottom = 64.dp),
                contentScale = ContentScale.Fit
            )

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