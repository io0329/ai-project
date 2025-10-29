package com.example.myapplication.ui.screens.mileage
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import android.util.Log
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
fun MileageTab(onExerciseClick: (String) -> Unit) {

    var showHistoryDialog by remember { mutableStateOf(false) }
    var showUnlockDialog by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf("") }
    var selectedExerciseId by remember { mutableStateOf(0) }
    var exerciseList by remember { mutableStateOf<List<ExerciseData>>(emptyList()) }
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
                // 사용자 정보 가져오기
                val userInfoResponse = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(300)
                    RetrofitClient.createMockUserInfo()
                } else {
                    val token = RetrofitClient.accessToken
                    if (token.isNullOrEmpty()) {
                        Log.w("MileageTab", "토큰이 없습니다!")
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("MileageTab", "사용자 정보 요청")
                    RetrofitClient.apiService.getUserInfo("Bearer $token")
                }

                if (userInfoResponse.success) {
                    currentMileage = userInfoResponse.data.mileage
                    Log.d("MileageTab", "마일리지: $currentMileage")
                } else {
                    Log.w("MileageTab", "사용자 정보 로드 실패 - Mock 데이터 사용")
                    currentMileage = 1500
                }

                // 운동 목록 가져오기
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(500)
                    RetrofitClient.createMockExerciseList()
                } else {
                    val token = RetrofitClient.accessToken
                    Log.d("MileageTab", "🔑 토큰: $token")
                    if (token.isNullOrEmpty()) {
                        throw Exception("토큰이 없습니다.")
                    }
                    RetrofitClient.apiService.getExercises("Bearer $token")
                }

                Log.d("MileageTab", "API Response - success: ${response.success}, result_code: ${response.result_code}")
                Log.d("MileageTab", "Total exercises received: ${response.exercises.size}")

                if (response.success) {
                    // 🔥 카테고리 변환 로직 추가
                    val allExercises = response.exercises.map { exercise ->
                        exercise.copy(
                            category = when (exercise.category.uppercase()) {
                                "STAND" -> "선 자세"
                                "LIE" -> "누운 자세"
                                "PRONE" -> "엎드린 자세"
                                else -> exercise.category
                            }
                        )
                    }

                    // 변환된 데이터에서 잠긴 운동만 필터링
                    exerciseList = allExercises.filter { it.is_locked }

                    Log.d("MileageTab", "✅ 전체 운동: ${allExercises.size}개")
                    Log.d("MileageTab", "✅ 잠긴 운동: ${exerciseList.size}개")

                    exerciseList.forEach {
                        Log.d("MileageTab", "운동: ${it.name}, 카테고리: ${it.category}, 가격: ${it.unlock_cost}")
                    }

                    if (exerciseList.isEmpty()) {
                        Log.w("MileageTab", "No locked exercises found! All exercises are unlocked.")
                    }

                } else {
                    Log.e("MileageTab", "Failed to get exercises: ${response.message}")
                    errorMessage = "데이터를 불러오는데 실패했습니다"
                    showErrorDialog = true
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                Log.e("MileageTab", "HTTP Exception: ${e.code()}", e)
                isLoading = false
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("MileageTab", "⚠️ 인증 에러 - Mock 데이터로 전환")
                    currentMileage = 1500
                    exerciseList = RetrofitClient.createMockExerciseList()
                        .exercises.filter { it.is_locked }
                    Log.d("MileageTab", "✅ 잠긴 운동: ${exerciseList.size}개")
                } else {
                    errorMessage = when (e.code()) {
                        404 -> "서버를 찾을 수 없습니다."
                        500 -> "서버 오류가 발생했습니다."
                        else -> "네트워크 오류 (${e.code()})"
                    }
                    showErrorDialog = true
                }
            } catch (e: Exception) {
                Log.e("MileageTab", "Exception: ${e.message}", e)
                errorMessage = "데이터를 불러오는데 실패했습니다"
                showErrorDialog = true
                isLoading = false
            }
        }
    }
    // 마일리지 내역 불러오기
    fun loadMileageHistory() {
        scope.launch {
            isHistoryLoading = true
            try {
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(500)
                    RetrofitClient.createMockMileageHistory()
                } else {
                    val token = RetrofitClient.accessToken
                    if (token.isNullOrEmpty()) {
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("MileageHistory", "마일리지 내역 요청")
                    RetrofitClient.apiService.getMileageHistory("Bearer $token")
                }

                Log.d("MileageHistory", "API Response - success: ${response.success}, result_code: ${response.result_code}")

                if (response.success) {
                    mileageHistory = response.data.mileage_history
                    Log.d("MileageHistory", "History loaded: ${mileageHistory.size} items")
                } else {
                    Log.e("MileageHistory", "Failed: ${response.message}")
                }
                isHistoryLoading = false
            } catch (e: retrofit2.HttpException) {
                isHistoryLoading = false
                val errorBody = e.response()?.errorBody()?.string()
                Log.e("MileageHistory", "HTTP Error ${e.code()}: $errorBody")
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("MileageHistory", "⚠️ 인증 에러 - Mock 데이터로 전환")
                    mileageHistory = RetrofitClient.createMockMileageHistory()
                        .data.mileage_history
                } else {
                    errorMessage = when (e.code()) {
                        404 -> "마일리지 내역을 찾을 수 없습니다."
                        else -> "마일리지 내역 로드 실패 (${e.code()})"
                    }
                    showErrorDialog = true
                }
            } catch (e: Exception) {
                isHistoryLoading = false
                errorMessage = "마일리지 내역을 불러오는데 실패했습니다"
                showErrorDialog = true
                Log.e("MileageHistory", "Exception: ${e.message}", e)
            }
        }
    }


    val mileageHistoryList = listOf(
        MileageHistory("2024.12.01", 50, "획득", "운동 완료"),
        MileageHistory("2024.12.03", 50, "획득", "운동 완료"),
        MileageHistory("2024.12.05", -100, "사용", "Y - Exercise 해금"),
        MileageHistory("2024.12.07", 30, "획득", "일일 퀘스트 완료")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(24.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(AccentYellow, AccentOrange)
                        )
                    )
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
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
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
                            selectedExercise = exercise.name
                            selectedExerciseId = exercise.exercise_id
                            showUnlockDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔒", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                                Text(exercise.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("${exercise.unlock_cost}P", fontSize = 20.sp, color = AccentOrange, fontWeight = FontWeight.Bold)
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
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PrimaryBlue
            )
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(if (mileageHistory.isNotEmpty()) mileageHistory else mileageHistoryList.map {
                            MileageHistoryItem(
                                type = it.type,
                                amount = it.amount,
                                reason = it.description,
                                date = it.date
                            )
                        }) { history ->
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
        AlertDialog(
            onDismissRequest = { showUnlockDialog = false },
            title = { Text("운동 해금") },
            text = {
                val exercise = exerciseList.find { it.exercise_id == selectedExerciseId }
                Text("$selectedExercise 운동을 ${exercise?.unlock_cost ?: 0}P에 해금하시겠습니까?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isPurchasing = true
                        scope.launch {
                            try {
                                val response = if (RetrofitClient.USE_MOCK_MODE) {
                                    kotlinx.coroutines.delay(1000)
                                    RetrofitClient.createMockMileagePurchase(selectedExercise)
                                } else {
                                    val token = RetrofitClient.accessToken ?: ""
                                    RetrofitClient.apiService.spendMileage(  // purchaseExercise → spendMileage
                                        "Bearer $token",
                                        MileagePurchaseRequest(selectedExerciseId)
                                    )
                                }

                                isPurchasing = false
                                if (response.success) {
                                    currentMileage = response.data.new_balance_mileage
                                    exerciseList = exerciseList.filter { it.exercise_id != selectedExerciseId }
                                    showUnlockDialog = false
                                    onExerciseClick(selectedExercise)
                                } else {
                                    errorMessage = response.message
                                    showErrorDialog = true
                                    showUnlockDialog = false
                                }
                            } catch (e: Exception) {
                                isPurchasing = false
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
            onExerciseClick = {},
            onLogout = {}
        )
    }
}