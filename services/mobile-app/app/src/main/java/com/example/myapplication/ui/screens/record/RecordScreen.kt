package com.example.myapplication.ui.screens.record
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.navigation.HomeScreen
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

private val apiDateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
private val uiDateFormatter = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault())

@Composable
fun RecordTab() {
    var selectedView by remember { mutableStateOf("변화추이") }

    // ✅ 통계용 상태 (독립적)
    var statsSelectedExerciseId by remember { mutableStateOf<Int?>(null) }
    var statsSelectedMetric by remember { mutableStateOf("정확도") }
    var statsSelectedPeriod by remember { mutableStateOf("weekly") }  // "weekly" or "monthly"
    var statsData by remember { mutableStateOf<List<StatsDataItem>>(emptyList()) }
    var isStatsLoading by remember { mutableStateOf(false) }

    // ✅ 운동 기록용 상태 (독립적)
    var recordsSelectedExerciseId by remember { mutableStateOf<Int?>(null) }
    var selectedDate by remember { mutableStateOf("2024.12.10") }
    var showDatePicker by remember { mutableStateOf(false) }
    var recordList by remember { mutableStateOf<List<ExerciseRecord>>(emptyList()) }
    var currentPage by remember { mutableStateOf(1) }
    var totalPages by remember { mutableStateOf(1) }
    var isRecordsLoading by remember { mutableStateOf(false) }

    // 공통
    var exerciseList by remember { mutableStateOf<List<ExerciseItem>>(emptyList()) }
    var showVideoDialog by remember { mutableStateOf(false) }
    var selectedVideoRecord by remember { mutableStateOf<ExerciseRecord?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val apiService = RetrofitClient.apiService
    val authToken = RetrofitClient.accessToken
    val scope = rememberCoroutineScope()

    // ✅ 운동 목록 로드 (초기 1회)
    LaunchedEffect(Unit) {
        if (authToken == null) {
            errorMessage = "로그인이 필요합니다."
            return@LaunchedEffect
        }

        val fullToken = "Bearer $authToken"
        try {
            val response = apiService.getExercises(token = fullToken, page = null)
            if (response.success) {
                exerciseList = response.exercises.map {
                    ExerciseItem(
                        id = it.exerciseId,
                        name = it.name,
                        category = it.category
                    )
                }
                Log.d("RecordTab", "✅ 운동 목록 로드: ${exerciseList.size}개")
            } else {
                errorMessage = response.message
            }
        } catch (e: Exception) {
            Log.e("RecordTab", "❌ 운동 목록 로드 실패", e)
            errorMessage = e.message
        }
    }

    // ✅ 통계 로드 함수
    fun loadStatistics() {
        scope.launch {
            if (authToken == null) {
                errorMessage = "로그인이 필요합니다."
                return@launch
            }

            val fullToken = "Bearer $authToken"
            isStatsLoading = true

            try {
                Log.d("RecordTab", "📊 통계 조회: period=$statsSelectedPeriod, exerciseId=$statsSelectedExerciseId")

                val response = apiService.getStatistics(
                    token = fullToken,
                    period = statsSelectedPeriod,
                    exerciseId = statsSelectedExerciseId
                )

                if (response.success) {
                    statsData = response.statsData
                    Log.d("RecordTab", "✅ 통계 로드 성공: ${statsData.size}개 데이터")
                } else {
                    Log.e("RecordTab", "❌ 통계 실패: ${response.message}")
                    errorMessage = response.message
                    statsData = emptyList()
                }
            } catch (e: Exception) {
                Log.e("RecordTab", "❌ 통계 예외", e)
                errorMessage = e.message
                statsData = emptyList()
            }

            isStatsLoading = false
        }
    }

    // ✅ 운동 기록 로드 함수
    fun loadRecords() {
        scope.launch {
            if (authToken == null) {
                errorMessage = "로그인이 필요합니다."
                return@launch
            }

            val fullToken = "Bearer $authToken"
            isRecordsLoading = true

            try {
                Log.d("RecordTab", "📋 기록 조회: page=$currentPage, exerciseId=$recordsSelectedExerciseId")

                val response = apiService.getExerciseRecords(
                    token = fullToken,
                    page = currentPage,
                    exerciseId = recordsSelectedExerciseId?.toLong()
                )

                if (response.success) {
                    val data = response.data
                    recordList = data?.records?.map { mapToUiModel(it) } ?: emptyList()
                    totalPages = data?.totalPages ?: 1
                    Log.d("RecordTab", "✅ 기록 로드 성공: ${recordList.size}개")
                } else {
                    errorMessage = response.message
                    recordList = emptyList()
                }
            } catch (e: Exception) {
                Log.e("RecordTab", "❌ 기록 예외", e)
                errorMessage = e.message
                recordList = emptyList()
            }

            isRecordsLoading = false
        }
    }

    // ✅ 통계 자동 로드 (기간, 운동 변경 시)
    LaunchedEffect(statsSelectedPeriod, statsSelectedExerciseId) {
        if (selectedView == "변화추이" && authToken != null) {
            loadStatistics()
        }
    }

    // ✅ 기록 자동 로드 (페이지, 운동 변경 시)
    LaunchedEffect(currentPage, recordsSelectedExerciseId) {
        if (selectedView == "운동기록조회" && authToken != null) {
            loadRecords()
        }
    }

    // ✅ 탭 전환 시 데이터 로드
    LaunchedEffect(selectedView) {
        if (authToken == null) return@LaunchedEffect

        when (selectedView) {
            "변화추이" -> loadStatistics()
            "운동기록조회" -> loadRecords()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp)
    ) {
        // 탭 선택
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedView = "변화추이" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedView == "변화추이") AccentOrange else MediumGray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("변화추이", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { selectedView = "운동기록조회" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedView == "운동기록조회") AccentOrange else MediumGray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("운동기록 조회", fontWeight = FontWeight.Bold)
            }
        }

        when (selectedView) {
            "변화추이" -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // ✅ 통계 전용 운동 선택
                    Text("운동 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    val scrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                Log.d("RecordTab", "🔘 [통계] 전체 선택")
                                statsSelectedExerciseId = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (statsSelectedExerciseId == null) PrimaryBlue else MediumGray
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("전체", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        exerciseList.forEach { exercise ->
                            Button(
                                onClick = {
                                    Log.d("RecordTab", "🔘 [통계] ${exercise.name}(ID:${exercise.id}) 선택")
                                    statsSelectedExerciseId = exercise.id
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (statsSelectedExerciseId == exercise.id) PrimaryBlue else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(exercise.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // 기간 선택
                    Text("기간 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("weekly" to "주간", "monthly" to "월간").forEach { (value, label) ->
                            Button(
                                onClick = {
                                    Log.d("RecordTab", "🔘 기간: $label")
                                    statsSelectedPeriod = value
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (statsSelectedPeriod == value) AccentGreen else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(label, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // 그래프 카드
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            val selectedExerciseName = exerciseList.find {
                                it.id == statsSelectedExerciseId
                            }?.name ?: "전체"

                            Text(
                                text = "$selectedExerciseName - 정확도",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            if (isStatsLoading) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            } else if (statsData.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("기간 내 운동 기록이 없습니다", color = Color.Gray)
                                }
                            } else {
                                // ✅ 실제 데이터로 그래프 표시
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    statsData.forEach { stat ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            val accuracy = stat.avgAccuracy
                                            val maxAccuracy = 100f
                                            val heightRatio = (accuracy / maxAccuracy).coerceIn(0.1f, 1f)
                                            val height = (200 * heightRatio).dp

                                            Box(
                                                modifier = Modifier
                                                    .width(if (statsSelectedPeriod == "weekly") 35.dp else 25.dp)
                                                    .height(height)
                                                    .padding(bottom = 4.dp)
                                            ) {
                                                Card(
                                                    modifier = Modifier.fillMaxSize(),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = PrimaryBlue
                                                    ),
                                                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                                ) {}
                                            }

                                            val day = stat.date.split("-").getOrNull(2) ?: "?"
                                            Text("${day}일", fontSize = 10.sp)
                                            Text("${accuracy.toInt()}%", fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "운동기록조회" -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // ✅ 기록 전용 운동 선택
                    Text("운동 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    val scrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                Log.d("RecordTab", "🔘 [기록] 전체 선택")
                                recordsSelectedExerciseId = null
                                currentPage = 1
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (recordsSelectedExerciseId == null) PrimaryBlue else MediumGray
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("전체", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        exerciseList.forEach { exercise ->
                            Button(
                                onClick = {
                                    Log.d("RecordTab", "🔘 [기록] ${exercise.name}(ID:${exercise.id}) 선택")
                                    recordsSelectedExerciseId = exercise.id
                                    currentPage = 1
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (recordsSelectedExerciseId == exercise.id) PrimaryBlue else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(exercise.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // 기록 리스트
                    if (isRecordsLoading) {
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
                            items(recordList) { record ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.White
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    "[${record.posture}] ${record.name}",
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    record.datetime,
                                                    fontSize = 12.sp,
                                                    color = Color.Gray,
                                                    modifier = Modifier.padding(top = 4.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceAround
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("횟수", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                Text("${record.count}회", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AccentOrange)
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("시간", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                Text(record.time, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("정확도", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                Text("${record.accuracy}%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 페이징
                    if (totalPages > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { if (currentPage > 1) currentPage-- },
                                enabled = currentPage > 1
                            ) {
                                Text("◀", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (currentPage > 1) PrimaryBlue else Color.Gray)
                            }
                            Text("$currentPage / $totalPages", modifier = Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold)
                            TextButton(
                                onClick = { if (currentPage < totalPages) currentPage++ },
                                enabled = currentPage < totalPages
                            ) {
                                Text("▶", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (currentPage < totalPages) PrimaryBlue else Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    // 에러 다이얼로그
    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text("오류") },
            text = { Text(errorMessage ?: "알 수 없는 오류") },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) {
                    Text("확인")
                }
            }
        )
    }
}

private fun mapToUiModel(apiRecord: ExerciseRecordItem): ExerciseRecord {
    val durationInMinutes = "${apiRecord.totalDurationSec / 60}분"
    val formattedDate = try {
        val date = apiDateFormatter.parse(apiRecord.startedAt)
        uiDateFormatter.format(date)
    } catch (e: Exception) {
        apiRecord.startedAt
    }

    return ExerciseRecord(
        posture = apiRecord.exerciseCategory,
        name = apiRecord.exerciseName,
        count = apiRecord.totalCount,
        time = durationInMinutes,
        accuracy = apiRecord.avgAccuracy.toInt(),
        datetime = formattedDate,
        hasVideo = !apiRecord.videoPath.isNullOrEmpty()
    )
}

private data class ExerciseItem(
    val id: Int,
    val name: String,
    val category: String
)

@Preview(showBackground = true)
@Composable
fun PreviewRecordTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 3,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}