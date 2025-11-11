package com.example.myapplication.ui.screens.mileage
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import android.util.Log
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.navigation.HomeScreen
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun MileageTab(onExerciseClick: (String, Long?) -> Unit) {
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showUnlockDialog by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf("") }
    var selectedExerciseId by remember { mutableStateOf(0) }
    var selectedExercisePrice by remember { mutableStateOf(0) }
    var exerciseList by remember { mutableStateOf<List<MileageShopItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var mileageHistory by remember { mutableStateOf<List<MileageHistoryItem>>(emptyList()) }
    var currentMileage by remember { mutableStateOf(0) }
    var isHistoryLoading by remember { mutableStateOf(false) }
    var isPurchasing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val token = RetrofitClient.accessToken ?: throw Exception("토큰이 없습니다.")

                // 마일리지 조회
                Log.d("MileageTab", "1. 마일리지 정보 요청")
                val userInfoResponse = RetrofitClient.apiService.getUserInfo("Bearer $token")

                if (userInfoResponse.success) {
                    Log.d("MileageTab", "📦 전체 응답: $userInfoResponse")

                    // ✅ response.userInfo로 직접 접근
                    if (userInfoResponse.userInfo != null) {
                        val userInfo = userInfoResponse.userInfo
                        currentMileage = userInfo.balanceMileage
                        Log.d("MileageTab", "✅ 마일리지: $currentMileage")
                    } else {
                        Log.e("MileageTab", "❌ userInfo가 null")
                        currentMileage = 0
                    }
                } else {
                    Log.e("MileageTab", "❌ 응답 실패")
                    currentMileage = 0
                }

                // 마일리지 상점 조회
                Log.d("MileageTab", "2. 마일리지 상점 요청")
                val response = RetrofitClient.apiService.getMileageShop("Bearer $token")

                if (response.success && response.data != null) {
                    exerciseList = response.data.mileageShop
                    Log.d("MileageTab", "✅ 상점 운동: ${exerciseList.size}개")
                }
                isLoading = false
            } catch (e: Exception) {
                Log.e("MileageTab", "데이터 로드 실패", e)
                errorMessage = "데이터를 불러오는데 실패했습니다"
                showErrorDialog = true
                isLoading = false
            }
        }
    }

    fun loadMileageHistory() {
        scope.launch {
            isHistoryLoading = true
            try {
                val token = RetrofitClient.accessToken ?: throw Exception("토큰이 없습니다.")
                val response = RetrofitClient.apiService.getMileageHistory("Bearer $token")

                if (response.success && response.data != null) {
                    mileageHistory = response.data.mileageHistory
                    Log.d("MileageHistory", "내역 로드: ${mileageHistory.size}개")
                }
                isHistoryLoading = false
            } catch (e: Exception) {
                isHistoryLoading = false
                errorMessage = "마일리지 내역을 불러오는데 실패했습니다"
                showErrorDialog = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(24.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(colors = listOf(AccentYellow, AccentOrange)))
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("내 마일리지", fontSize = 18.sp, color = Color.White.copy(alpha = 0.9f))
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = Color.White,
                            strokeWidth = 3.dp
                        )
                    } else {
                        Text("${String.format("%,d", currentMileage)}P", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Text("해금 가능한 운동", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))

        if (isLoading) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(exerciseList) { exercise ->
                    Card(
                        onClick = {
                            selectedExercise = exercise.exercise
                            selectedExerciseId = exercise.userExerciseId
                            selectedExercisePrice = exercise.amount
                            showUnlockDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔒", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                                Column {
                                    Text(exercise.exercise, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(exercise.category, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                            Text("${exercise.amount}P", fontSize = 20.sp, color = AccentOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                loadMileageHistory()
                showHistoryDialog = true
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
        ) {
            Text("마일리지 내역", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("마일리지 내역") },
            text = {
                if (isHistoryLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(mileageHistory) { history ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(history.date, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(history.reason, fontSize = 12.sp, color = Color.Gray)
                                }
                                Text(
                                    if (history.amount > 0) "+${history.amount}P" else "${history.amount}P",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (history.amount > 0) AccentGreen else Color.Red
                                )
                            }
                            Divider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("확인")
                }
            }
        )
    }

    if (showUnlockDialog) {
        val exercise = exerciseList.find { it.exercise == selectedExercise }
        AlertDialog(
            onDismissRequest = { showUnlockDialog = false },
            title = { Text("운동 해금") },
            text = {
                Text("$selectedExercise 운동을 ${exercise?.amount ?: 0}P에 해금하시겠습니까?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isPurchasing = true
                        scope.launch {
                            try {
                                Log.d("MileageTab", "🔑 구매 시도: exerciseId=$selectedExerciseId, exercise=$selectedExercise")

                                val response = if (RetrofitClient.USE_MOCK_MODE) {
                                    kotlinx.coroutines.delay(1000)
                                    RetrofitClient.createMockMileageSpend(selectedExercise)
                                } else {
                                    val token = RetrofitClient.accessToken ?: ""
                                    RetrofitClient.apiService.spendMileage(
                                        "Bearer $token",
                                        MileageSpendRequest(selectedExerciseId)
                                    )
                                }

                                isPurchasing = false
                                if (response.success && response.data != null) {
                                    currentMileage = response.data.newBalanceMileage
                                    exerciseList = exerciseList.filter {
                                        it.exerciseId != selectedExerciseId
                                    }
                                    showUnlockDialog = false
                                    onExerciseClick(selectedExercise, selectedExerciseId.toLong())
                                } else {
                                    errorMessage = response.message
                                    showErrorDialog = true
                                    showUnlockDialog = false
                                }
                            } catch (e: Exception) {
                                isPurchasing = false
                                Log.e("MileageTab", "구매 실패: ${e.message}", e)
                                errorMessage = "운동 해금에 실패했습니다: ${e.message}"
                                showErrorDialog = true
                                showUnlockDialog = false
                            }
                        }
                    },
                    enabled = !isPurchasing
                ) {
                    if (isPurchasing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    } else {
                        Text("해금")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUnlockDialog = false },
                    enabled = !isPurchasing
                ) {
                    Text("취소")
                }
            }
        )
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

@Preview(showBackground = true)
@Composable
fun PreviewMileageTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 2,
            onTabSelected = {},
            onExerciseClick = {_,_ ->},
            onLogout = {}
        )
    }
}