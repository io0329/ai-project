package com.example.myapplication.ui.screens.home
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.navigation.HomeScreen
import kotlinx.coroutines.launch
import com.example.myapplication.ui.theme.*

// ✅ Mock 챌린지 데이터
private fun getMockChallenges(): List<Challenge> {
    return listOf(
        Challenge(
            questTitle = "오늘의 첫 운동하기",
            questType = "DAILY",
            targetValue = 1,
            currentValue = 0,
            rewardMileage = 50,
            status = "IN_PROGRESS"
        ),

        Challenge(
            questTitle = "운동 20회 완료하기",
            questType = "REPS",
            targetValue = 20,
            currentValue = 0,
            rewardMileage = 200,
            status = "IN_PROGRESS"
        ),
        Challenge(
            questTitle = "정확도 80% 이상 3회 달성",
            questType = "ACCURACY",
            targetValue = 3,
            currentValue = 0,
            rewardMileage = 300,
            status = "IN_PROGRESS"
        ),
        Challenge(
            questTitle = "운동 시간 5분 이상 달성",
            questType = "CATEGORY",
            targetValue = 5,
            currentValue = 0,
            rewardMileage = 150,
            status = "IN_PROGRESS"
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTab(
    onTabSelected: (Int) -> Unit,
    onGuideClick: () -> Unit = {}  // ⭐️ 가이드 버튼 클릭 핸들러
) {
    var userNickname by remember { mutableStateOf("사용자") }
    var userMileage by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var challenges by remember { mutableStateOf<List<Challenge>>(emptyList()) }
    var totalEarnedToday by remember { mutableStateOf(0) }
    var isChallengesLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isUsingMockData by remember { mutableStateOf(false) }

    // ⭐️ 오늘의 운동 결과 상태
    var todayTotalCount by remember { mutableStateOf(0) }
    var todayTotalMinutes by remember { mutableStateOf(0) }
    var todayAvgAccuracy by remember { mutableStateOf(0) }
    var isTodayStatsLoading by remember { mutableStateOf(true) }

    val scope = rememberCoroutineScope()

    // 사용자 정보 로드 함수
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

    // ✅ 챌린지 로드 함수 (Mock 데이터 지원)
    fun loadChallenges() {
        scope.launch {
            try {
                val token = RetrofitClient.accessToken
                if (token.isNullOrEmpty()) {
                    Log.w("HomeTab", "⚠️ 토큰 없음 - Mock 데이터 사용")
                    challenges = getMockChallenges()
                    isUsingMockData = true
                    isChallengesLoading = false
                    return@launch
                }

                isChallengesLoading = true
                Log.d("HomeTab", "📋 챌린지 요청 시작")

                val challengesResponse = RetrofitClient.apiService.getChallenges("Bearer $token")

                if (challengesResponse.success) {
                    if (challengesResponse.challenges.isEmpty()) {
                        Log.w("HomeTab", "⚠️ 챌린지 목록 비어있음 - Mock 데이터 사용")
                        challenges = getMockChallenges()
                        isUsingMockData = true
                    } else {
                        challenges = challengesResponse.challenges
                        isUsingMockData = false
                        totalEarnedToday = challengesResponse.challenges
                            .filter { it.isCompleted }
                            .sumOf { it.rewardMileage }
                        Log.d("HomeTab", "✅ 챌린지: ${challenges.size}개, 오늘 획득: ${totalEarnedToday}P")

                        challenges.forEach { challenge ->
                            Log.d("HomeTab", "  - ${challenge.questTitle}: ${challenge.currentValue}/${challenge.targetValue} (${challenge.status})")
                        }
                    }
                }
                isChallengesLoading = false
                isRefreshing = false
            } catch (e: retrofit2.HttpException) {
                Log.e("HomeTab", "❌ 챌린지 HTTP 에러: ${e.code()}")
                if (e.code() in 400..403) {
                    Log.w("HomeTab", "⚠️ 인증 에러 - Mock 데이터 사용")
                    challenges = getMockChallenges()
                    isUsingMockData = true
                }
                isChallengesLoading = false
                isRefreshing = false
            } catch (e: Exception) {
                Log.e("HomeTab", "❌ 챌린지 로드 실패: ${e.message}")
                Log.w("HomeTab", "⚠️ 예외 발생 - Mock 데이터 사용")
                challenges = getMockChallenges()
                isUsingMockData = true
                isChallengesLoading = false
                isRefreshing = false
            }
        }
    }

    // ⭐️ 오늘의 운동 통계 로드 함수
    fun loadTodayStats() {
        scope.launch {
            try {
                val token = RetrofitClient.accessToken
                if (token.isNullOrEmpty()) {
                    Log.w("HomeTab", "⚠️ 토큰 없음 - 오늘의 운동 통계 로드 불가")
                    isTodayStatsLoading = false
                    return@launch
                }

                isTodayStatsLoading = true
                val fullToken = "Bearer $token"

                Log.d("HomeTab", "📊 오늘의 운동 통계 요청 시작")

                // 오늘 날짜의 운동 기록 조회 (페이지 1만)
                val response = RetrofitClient.apiService.getExerciseRecords(
                    token = fullToken,
                    page = 1,
                    exerciseId = null  // 전체 운동
                )

                if (response.success && response.data != null) {
                    val records = response.data.records

                    // 오늘 날짜 필터링
                    val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                        .format(java.util.Date())

                    val todayRecords = records.filter { record ->
                        record.startedAt.startsWith(today)
                    }

                    Log.d("HomeTab", "✅ 전체 기록: ${records.size}개, 오늘 기록: ${todayRecords.size}개")

                    if (todayRecords.isNotEmpty()) {
                        // 총 횟수 계산
                        todayTotalCount = todayRecords.sumOf { it.totalCount }

                        // 총 시간 계산 (초 → 분)
                        val totalSeconds = todayRecords.sumOf { it.totalDurationSec }
                        todayTotalMinutes = totalSeconds / 60

                        // 평균 정확도 계산
                        todayAvgAccuracy = if (todayRecords.isNotEmpty()) {
                            (todayRecords.map { it.avgAccuracy }.average()).toInt()
                        } else {
                            0
                        }

                        Log.d("HomeTab", "📊 오늘의 통계:")
                        Log.d("HomeTab", "  - 총 횟수: ${todayTotalCount}회")
                        Log.d("HomeTab", "  - 총 시간: ${todayTotalMinutes}분 (${totalSeconds}초)")
                        Log.d("HomeTab", "  - 평균 정확도: ${todayAvgAccuracy}%")
                    } else {
                        Log.d("HomeTab", "ℹ️ 오늘 운동 기록이 없습니다")
                        todayTotalCount = 0
                        todayTotalMinutes = 0
                        todayAvgAccuracy = 0
                    }
                } else {
                    Log.w("HomeTab", "⚠️ 운동 기록 조회 실패")
                }

                isTodayStatsLoading = false
            } catch (e: retrofit2.HttpException) {
                Log.e("HomeTab", "❌ 오늘의 운동 통계 HTTP 에러: ${e.code()}")
                isTodayStatsLoading = false
            } catch (e: Exception) {
                Log.e("HomeTab", "❌ 오늘의 운동 통계 로드 실패: ${e.message}")
                isTodayStatsLoading = false
            }
        }
    }

    // 전체 새로고침 함수
    fun refreshAll() {
        Log.d("HomeTab", "🔄 전체 새로고침 시작")
        isRefreshing = true
        loadUserInfo()
        loadChallenges()
        loadTodayStats()  // ⭐️ 오늘의 운동 통계도 새로고침
    }

    // 초기 로드
    LaunchedEffect(Unit) {
        loadUserInfo()
        loadChallenges()
        loadTodayStats()  // ⭐️ 오늘의 운동 통계 로드
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ⭐️ 가이드 버튼이 포함된 사용자 인사 카드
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
                        Column(modifier = Modifier.weight(1f)) {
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

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // ⭐️ 가이드 버튼 개선
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                    ) {
                                        onGuideClick()
                                    }
                            ) {
                                Text("📖", fontSize = 28.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "가이드",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text("👤", fontSize = 56.sp)
                        }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "오늘의 운동 결과",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // ⭐️ 새로고침 버튼
                        if (isTodayStatsLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (isTodayStatsLoading && todayTotalCount == 0) {
                        // 로딩 중
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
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
                                Text(
                                    "${todayTotalCount}회",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentOrange
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentGreen.copy(alpha = 0.1f))
                                    .padding(16.dp)
                            ) {
                                Text("시간", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    "${todayTotalMinutes}분",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentGreen
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PrimaryBlue.copy(alpha = 0.1f))
                                    .padding(16.dp)
                            ) {
                                Text("정확도", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    "${todayAvgAccuracy}%",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                            }
                        }

                        // ⭐️ 오늘 운동 기록이 없을 때 안내 메시지
                        if (todayTotalCount == 0 && !isTodayStatsLoading) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "오늘은 아직 운동 기록이 없습니다",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📋 오늘의 챌린지", fontSize = 20.sp, fontWeight = FontWeight.Bold)

                            if (isUsingMockData) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(0xFFFFE082).copy(alpha = 0.3f)
                                    ),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "미리보기",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF57C00),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isChallengesLoading && !isUsingMockData && totalEarnedToday > 0) {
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

                    if (isUsingMockData) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFFE082).copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("💡", fontSize = 16.sp)
                                Text(
                                    "오늘도 운동 화이팅!",
                                    fontSize = 12.sp,
                                    color = Color(0xFFF57C00)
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
                            ChallengeItem(
                                challenge = challenge,
                                isMockData = isUsingMockData
                            )
                            if (challenge != challenges.last()) {
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }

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
fun ChallengeItem(
    challenge: Challenge,
    isMockData: Boolean = false
) {
    val progressPercentage = (challenge.currentValue.toFloat() / challenge.targetValue.toFloat()).coerceIn(0f, 1f)
    val isCompleted = challenge.isCompleted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isCompleted) AccentGreen.copy(alpha = 0.1f)
                else if (isMockData) Color(0xFFFFF3E0)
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
                                "LOGIN", "DAILY" -> PrimaryBlue.copy(alpha = 0.15f)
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
                                "LOGIN", "DAILY" -> "데일리"
                                "REPS" -> "횟수"
                                "CATEGORY" -> "카테고리"
                                "ACCURACY" -> "정확도"
                                else -> challenge.questType
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (challenge.questType) {
                                "LOGIN", "DAILY" -> PrimaryBlue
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
                color = if (isCompleted) AccentGreen else if (isMockData) Color(0xFFF57C00) else Color.Gray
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
            onExerciseClick = {_, _ ->},
            onLogout = {}
        )
    }
}