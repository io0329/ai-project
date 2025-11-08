package com.example.myapplication.ui.screens.home
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.navigation.HomeScreen
import kotlinx.coroutines.launch
import com.example.myapplication.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTab(onTabSelected: (Int) -> Unit) {
    var userNickname by remember { mutableStateOf("사용자") }
    var userMileage by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var challenges by remember { mutableStateOf<List<Challenge>>(emptyList()) }
    var totalEarnedToday by remember { mutableStateOf(0) }
    var isChallengesLoading by remember { mutableStateOf(true) }
    var isCompletingChallenge by remember { mutableStateOf(false) }
    var showMileageRewardDialog by remember { mutableStateOf(false) }
    var rewardAmount by remember { mutableStateOf(0) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // 사용자 정보 로드
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val token = RetrofitClient.accessToken
                Log.d("HomeTab", "=== 사용자 정보 로드 시작 ===")
                Log.d("HomeTab", "🔑 현재 토큰: ${if (token != null) "${token.take(20)}..." else "null"}")

                if (token.isNullOrEmpty()) {
                    Log.e("HomeTab", "❌ 토큰이 없습니다!")
                    userNickname = "로그인 필요"
                    userMileage = 0
                    isLoading = false
                    return@launch
                }

                val response = RetrofitClient.apiService.getUserInfo("Bearer $token")

                Log.d("HomeTab", "📥 원본 응답: $response")
                Log.d("HomeTab", "success: ${response.success}")
                Log.d("HomeTab", "message: ${response.message}")
                Log.d("HomeTab", "resultCode: ${response.resultCode}")

                if (response.success) {
                    // ✅ data.userInfo 대신 userInfo 직접 접근 (응답 구조에 따라)
                    val userInfo = response.userInfo

                    if (userInfo != null) {
                        userNickname = userInfo.nickname
                        userMileage = userInfo.balanceMileage
                        Log.d("HomeTab", "✅ 파싱 성공!")
                        Log.d("HomeTab", "✅ 닉네임: $userNickname")
                        Log.d("HomeTab", "✅ 마일리지: $userMileage")
                    } else {
                        Log.e("HomeTab", "❌ userInfo가 null입니다")
                        // 디버깅: 전체 응답 출력
                        Log.e("HomeTab", "전체 응답 내용: $response")
                    }
                } else {
                    Log.e("HomeTab", "❌ 응답 실패: ${response.message}")
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                isLoading = false
                Log.e("HomeTab", "❌ HTTP 에러: ${e.code()}", e)
                Log.e("HomeTab", "에러 본문: ${e.response()?.errorBody()?.string()}")
            } catch (e: Exception) {
                isLoading = false
                Log.e("HomeTab", "❌ 예외 발생: ${e.message}", e)
                e.printStackTrace()
            }
        }

        // 챌린지 로드
        scope.launch {
            try {
                val token = RetrofitClient.accessToken
                if (token.isNullOrEmpty()) {
                    throw Exception("토큰이 없습니다.")
                }
                Log.d("HomeTab", "챌린지 요청 시작")
                val challengesResponse = RetrofitClient.apiService.getChallenges("Bearer $token")

                if (challengesResponse.success) {
                    challenges = challengesResponse.challenges
                    totalEarnedToday = challengesResponse.challenges
                        .filter { it.isCompleted }
                        .sumOf { it.rewardMileage }
                    Log.d("HomeTab", "챌린지 로드 성공: ${challenges.size}개")
                }
                isChallengesLoading = false
            } catch (e: Exception) {
                isChallengesLoading = false
                Log.e("HomeTab", "챌린지 로드 실패", e)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 사용자 인사 카드
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(colors = listOf(PrimaryBlue, PrimaryPurple)))
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("안녕하세요!", fontSize = 16.sp, color = Color.White.copy(alpha = 0.9f))
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("${userNickname}님", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        Text("👤", fontSize = 56.sp)
                    }
                }
            }
        }

        // 마일리지 카드
        item {
            Card(
                onClick = { onTabSelected(2) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AccentYellow)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("내 마일리지", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("${String.format("%,d", userMileage)}P", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    Text("💰", fontSize = 48.sp)
                }
            }
        }

        // 오늘의 운동 결과
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("오늘의 운동 결과", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentOrange.copy(alpha = 0.1f))
                                .padding(16.dp)
                        ) {
                            Text("횟수", fontSize = 12.sp, color = Color.Gray)
                            Text("45회", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AccentOrange)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentGreen.copy(alpha = 0.1f))
                                .padding(16.dp)
                        ) {
                            Text("시간", fontSize = 12.sp, color = Color.Gray)
                            Text("25분", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryBlue.copy(alpha = 0.1f))
                                .padding(16.dp)
                        ) {
                            Text("정확도", fontSize = 12.sp, color = Color.Gray)
                            Text("87%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                    }
                }
            }
        }

        // 오늘의 챌린지 카드
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📋 오늘의 챌린지", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        if (!isChallengesLoading) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = AccentGreen.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "오늘 획득: +${totalEarnedToday}P",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentGreen,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isChallengesLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        challenges.forEach { challenge ->
                            ChallengeItem(challenge = challenge)
                            if (challenge != challenges.last()) {
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengeItem(challenge: Challenge) {
    val progressPercentage = (challenge.currentValue.toFloat() / challenge.targetValue.toFloat()).coerceIn(0f, 1f)

    // ✅ status를 기반으로 완료 여부 및 보상 수령 가능 여부 판단
    val isCompleted = challenge.status == "COMPLETED"
    val canClaim = challenge.currentValue >= challenge.targetValue && challenge.status == "IN_PROGRESS"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (challenge.isCompleted) AccentGreen.copy(alpha = 0.1f)
                else if (canClaim) AccentYellow.copy(alpha = 0.1f)
                else LightGray
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ✅ 상태에 따른 아이콘
            Text(
                when {
                    isCompleted -> "✅"
                    canClaim -> "🎁"
                    else -> "⬜"
                },
                fontSize = 24.sp
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        challenge.questTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) Color.Gray else Color.Black
                    )

                    // ✅ 퀘스트 타입 뱃지
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when (challenge.questType) {
                                "LOGIN" -> PrimaryBlue.copy(alpha = 0.15f)
                                "REPS" -> AccentOrange.copy(alpha = 0.15f)
                                "CATEGORY" -> AccentGreen.copy(alpha = 0.15f)
                                "ACCURACY" -> PrimaryPurple.copy(alpha = 0.15f)
                                else -> Color.Gray.copy(alpha = 0.15f)
                            }
                        ),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            when (challenge.questType) {
                                "LOGIN" -> "로그인"
                                "REPS" -> "횟수"
                                "CATEGORY" -> "카테고리"
                                "ACCURACY" -> "정확도"
                                else -> challenge.questType
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (challenge.questType) {
                                "LOGIN" -> PrimaryBlue
                                "REPS" -> AccentOrange
                                "CATEGORY" -> AccentGreen
                                "ACCURACY" -> PrimaryPurple
                                else -> Color.Gray
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                if (!isCompleted) {
                    Spacer(modifier = Modifier.height(6.dp))

                    // 진행 바
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.Gray.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressPercentage)
                                .background(if (canClaim) AccentGreen else PrimaryBlue)
                        )
                    }

                    Text(
                        "${challenge.currentValue}/${challenge.targetValue}",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
        // 보상 표시
        if (isCompleted) {
            Text("완료", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
        } else {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "+${challenge.rewardMileage}P",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canClaim) AccentGreen else Color.Gray
                )
                if (canClaim) {
                    Text(
                        "수령가능",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGreen
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHomeTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 0,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}