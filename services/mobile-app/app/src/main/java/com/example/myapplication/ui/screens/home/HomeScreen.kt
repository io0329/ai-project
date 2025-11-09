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
    var isRefreshing by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var refreshTrigger by remember { mutableStateOf(0) }  // ✅ 새로고침 트리거
    val scope = rememberCoroutineScope()

    // ✅ 사용자 정보 로드 함수
    fun loadUserInfo() {
        scope.launch {
            try {
                val token = RetrofitClient.accessToken
                if (token.isNullOrEmpty()) {
                    userNickname = "로그인 필요"
                    userMileage = 0
                    isLoading = false
                    return@launch
                }

                val response = RetrofitClient.apiService.getUserInfo("Bearer $token")
                if (response.success) {
                    val userInfo = response.userInfo
                    if (userInfo != null) {
                        userNickname = userInfo.nickname
                        userMileage = userInfo.balanceMileage
                        Log.d("HomeTab", "✅ 닉네임: $userNickname, 마일리지: $userMileage")
                    }
                }
                isLoading = false
            } catch (e: Exception) {
                isLoading = false
                Log.e("HomeTab", "❌ 사용자 정보 로드 실패", e)
            }
        }
    }

    // ✅ 챌린지 로드 함수
    fun loadChallenges() {
        scope.launch {
            try {
                val token = RetrofitClient.accessToken
                if (token.isNullOrEmpty()) {
                    isChallengesLoading = false
                    return@launch
                }

                isChallengesLoading = true
                Log.d("HomeTab", "📋 챌린지 요청 시작")

                val challengesResponse = RetrofitClient.apiService.getChallenges("Bearer $token")

                if (challengesResponse.success) {
                    challenges = challengesResponse.challenges
                    totalEarnedToday = challengesResponse.challenges
                        .filter { it.isCompleted }
                        .sumOf { it.rewardMileage }
                    Log.d("HomeTab", "✅ 챌린지: ${challenges.size}개, 오늘 획득: ${totalEarnedToday}P")

                    // ✅ 각 챌린지 상태 로그
                    challenges.forEach { challenge ->
                        Log.d("HomeTab", "  - ${challenge.questTitle}: ${challenge.currentValue}/${challenge.targetValue} (${challenge.status})")
                    }
                }
                isChallengesLoading = false
                isRefreshing = false
            } catch (e: Exception) {
                isChallengesLoading = false
                isRefreshing = false
                Log.e("HomeTab", "❌ 챌린지 로드 실패", e)
            }
        }
    }

    // ✅ 전체 새로고침 함수
    fun refreshAll() {
        Log.d("HomeTab", "🔄 전체 새로고침 시작")
        isRefreshing = true
        loadUserInfo()
        loadChallenges()
    }

    // ✅ 초기 로드
    LaunchedEffect(Unit) {
        loadUserInfo()
        loadChallenges()
    }

    // ✅ refreshTrigger 변경 시 자동 새로고침
    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            refreshAll()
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

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isChallengesLoading && totalEarnedToday > 0) {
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

                            // ✅ 새로고침 버튼
                            IconButton(
                                onClick = { refreshAll() },
                                enabled = !isRefreshing
                            ) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("🔄", fontSize = 20.sp)
                                }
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
                    } else if (challenges.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("오늘의 챌린지가 없습니다", color = Color.Gray)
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

    // 에러 다이얼로그
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("오류") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("확인")
                }
            }
        )
    }
}

@Composable
fun ChallengeItem(challenge: Challenge) {
    val progressPercentage = (challenge.currentValue.toFloat() / challenge.targetValue.toFloat()).coerceIn(0f, 1f)
    val isCompleted = challenge.isCompleted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isCompleted) AccentGreen.copy(alpha = 0.1f) else LightGray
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
            Text(
                if (isCompleted) "✅" else "⬜",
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
                                .background(PrimaryBlue)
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

        Column(horizontalAlignment = Alignment.End) {
            Text(
                "+${challenge.rewardMileage}P",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) AccentGreen else Color.Gray
            )
            if (isCompleted) {
                Text(
                    "완료",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentGreen
                )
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