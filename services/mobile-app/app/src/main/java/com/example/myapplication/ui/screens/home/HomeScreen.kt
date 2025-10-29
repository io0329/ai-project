package com.example.myapplication.ui.screens.home
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
    var dailyQuests by remember { mutableStateOf<List<DailyQuest>>(emptyList()) }
    var totalEarnedToday by remember { mutableStateOf(0) }
    var isQuestsLoading by remember { mutableStateOf(true) }
    var isCompletingQuest by remember { mutableStateOf(false) }
    var showMileageRewardDialog by remember { mutableStateOf(false) }
    var rewardAmount by remember { mutableStateOf(0) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // 사용자 정보 로드
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(500)
                    RetrofitClient.createMockUserInfo()
                } else {
                    val token = RetrofitClient.accessToken
                    if (token.isNullOrEmpty()) {
                        Log.e("HomeTab", "토큰이 없습니다!")
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("HomeTab", "사용자 정보 요청 시작")
                    RetrofitClient.apiService.getUserInfo("Bearer $token")
                }

                if (response.success) {
                    userNickname = response.data.nickname
                    userMileage = response.data.mileage
                    Log.d("HomeTab", "사용자 정보 로드 성공")
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                isLoading = false
                Log.e("HomeTab", "HTTP 에러: ${e.code()}", e)
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("HomeTab", "⚠️ 인증 에러 - Mock 데이터로 전환")
                    userNickname = "운동왕김철수"
                    userMileage = 1500
                }
            } catch (e: Exception) {
                isLoading = false
                Log.e("HomeTab", "사용자 정보 로드 실패", e)
            }
        }

        // 일일 퀘스트 로드
        scope.launch {
            try {
                val questsResponse = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(300)
                    RetrofitClient.createMockDailyQuests()
                } else {
                    val token = RetrofitClient.accessToken
                    if (token.isNullOrEmpty()) {
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("HomeTab", "일일 퀘스트 요청 시작")
                    RetrofitClient.apiService.getDailyQuests("Bearer $token")
                }

                if (questsResponse.success) {
                    dailyQuests = questsResponse.data.quests
                    totalEarnedToday = questsResponse.data.total_earned_today
                    Log.d("HomeTab", "퀘스트 로드 성공: ${dailyQuests.size}개")
                }
                isQuestsLoading = false
            } catch (e: retrofit2.HttpException) {
                isQuestsLoading = false
                Log.e("HomeTab", "HTTP 에러: ${e.code()}", e)
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("HomeTab", "⚠️ 인증 에러 - Mock 데이터로 전환")
                }
            } catch (e: Exception) {
                isQuestsLoading = false
                Log.e("HomeTab", "퀘스트 로드 실패", e)
            }
        }
    }

    // 퀘스트 완료 함수
    fun completeQuest(quest: DailyQuest) {
        if (quest.is_completed || quest.progress < quest.required) {
            return
        }

        isCompletingQuest = true
        scope.launch {
            try {
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(800)
                    RetrofitClient.createMockCompleteQuest(quest.quest_id, quest.reward)
                } else {
                    val token = RetrofitClient.accessToken ?: ""
                    RetrofitClient.apiService.completeQuest(
                        "Bearer $token",
                        CompleteQuestRequest(quest.quest_id)
                    )
                }

                isCompletingQuest = false
                if (response.success) {
                    userMileage = response.data.new_balance_mileage
                    rewardAmount = response.data.earned_mileage

                    dailyQuests = dailyQuests.map {
                        if (it.quest_id == quest.quest_id) {
                            it.copy(is_completed = true)
                        } else {
                            it
                        }
                    }
                    totalEarnedToday += rewardAmount

                    showMileageRewardDialog = true
                } else {
                    errorMessage = response.message
                    showErrorDialog = true
                }
            } catch (e: retrofit2.HttpException) {
                isCompletingQuest = false
                errorMessage = when (e.code()) {
                    400 -> "이미 완료된 퀘스트입니다."
                    403 -> "퀘스트 조건을 만족하지 않았습니다."
                    404 -> "퀘스트를 찾을 수 없습니다."
                    else -> "퀘스트 완료에 실패했습니다 (${e.code()})"
                }
                showErrorDialog = true
            } catch (e: Exception) {
                isCompletingQuest = false
                errorMessage = "퀘스트 완료에 실패했습니다: ${e.message}"
                showErrorDialog = true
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
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PrimaryBlue, PrimaryPurple)
                            )
                        )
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
                colors = CardDefaults.cardColors(
                    containerColor = AccentYellow
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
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
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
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

        // 일일 퀘스트 카드
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "📋 일일 퀘스트",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (!isQuestsLoading) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = AccentGreen.copy(alpha = 0.2f)
                                ),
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

                    if (isQuestsLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        dailyQuests.forEach { quest ->
                            QuestItem(
                                quest = quest,
                                onClaimReward = { completeQuest(quest) },
                                isCompleting = isCompletingQuest
                            )
                            if (quest != dailyQuests.last()) {
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // 마일리지 획득 다이얼로그
    if (showMileageRewardDialog) {
        AlertDialog(
            onDismissRequest = { showMileageRewardDialog = false },
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🎉", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("퀘스트 완료!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "+${rewardAmount}P",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "마일리지를 획득했습니다!",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "현재 마일리지: ${String.format("%,d", userMileage)}P",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showMileageRewardDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    )
                ) {
                    Text("확인")
                }
            }
        )
    }

    // 오류 다이얼로그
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
// ============================================
// 🎯 QuestItem 컴포넌트 (HomeTab 다음에 추가)
// ============================================

@Composable
fun QuestItem(
    quest: DailyQuest,
    onClaimReward: () -> Unit,
    isCompleting: Boolean
) {
    val canClaim = quest.progress >= quest.required && !quest.is_completed
    val progressPercentage = (quest.progress.toFloat() / quest.required.toFloat()).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (quest.is_completed) AccentGreen.copy(alpha = 0.1f)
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
            // 아이콘
            Text(
                if (quest.is_completed) "✅" else if (canClaim) "🎁" else "⬜",
                fontSize = 24.sp
            )

            // 퀘스트 정보
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    quest.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (quest.is_completed) Color.Gray else Color.Black
                )
                Text(
                    quest.description,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                // 진행도 바
                if (!quest.is_completed) {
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
                                .background(
                                    if (canClaim) AccentGreen else PrimaryBlue
                                )
                        )
                    }
                    Text(
                        "${quest.progress}/${quest.required}",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // 보상 버튼
        if (quest.is_completed) {
            Text(
                "완료",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGreen
            )
        } else if (canClaim) {
            Button(
                onClick = onClaimReward,
                enabled = !isCompleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen
                ),
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                if (isCompleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("+${quest.reward}P", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Text(
                "+${quest.reward}P",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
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