package com.example.myapplication.ui.screens.record
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

    // 통계용 상태
    var statsSelectedExerciseId by remember { mutableStateOf<Int?>(null) }
    var statsSelectedMetric by remember { mutableStateOf("accuracy") }
    var statsSelectedPeriod by remember { mutableStateOf("weekly") }
    var statsData by remember { mutableStateOf<List<StatsDataItem>>(emptyList()) }
    var isStatsLoading by remember { mutableStateOf(false) }
    var showStatsExerciseList by remember { mutableStateOf(false) }

    // 운동 기록용 상태
    var recordsSelectedExerciseId by remember { mutableStateOf<Int?>(null) }
    var recordList by remember { mutableStateOf<List<ExerciseRecord>>(emptyList()) }
    var currentPage by remember { mutableStateOf(1) }
    var totalPages by remember { mutableStateOf(1) }
    var isRecordsLoading by remember { mutableStateOf(false) }
    var showRecordsExerciseList by remember { mutableStateOf(false) }

    // 공통
    var exerciseList by remember { mutableStateOf<List<ExerciseItem>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val apiService = RetrofitClient.apiService
    val authToken = RetrofitClient.accessToken
    val scope = rememberCoroutineScope()

    // 운동 목록 로드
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
                    ExerciseItem(id = it.exerciseId, name = it.name, category = it.category)
                }
            }
        } catch (e: Exception) {
            Log.e("RecordTab", "❌ 운동 목록 실패", e)
        }
    }

    // 통계 로드
    fun loadStatistics() {
        scope.launch {
            if (authToken == null) return@launch
            val fullToken = "Bearer $authToken"
            isStatsLoading = true

            try {
                val response = apiService.getStatistics(
                    token = fullToken,
                    period = statsSelectedPeriod,
                    exerciseId = statsSelectedExerciseId,
                    type = statsSelectedMetric
                )

                if (response.success) {
                    statsData = response.statsData
                    Log.d("RecordTab", "✅ 통계: ${statsData.size}개")
                }
            } catch (e: Exception) {
                Log.e("RecordTab", "❌ 통계 실패", e)
                statsData = emptyList()
            }
            isStatsLoading = false
        }
    }

    // 기록 로드
    fun loadRecords() {
        scope.launch {
            if (authToken == null) return@launch
            val fullToken = "Bearer $authToken"
            isRecordsLoading = true

            try {
                val response = apiService.getExerciseRecords(
                    token = fullToken,
                    page = currentPage,
                    exerciseId = recordsSelectedExerciseId?.toLong()
                )

                if (response.success) {
                    recordList = response.data?.records?.map { mapToUiModel(it) } ?: emptyList()
                    totalPages = response.data?.totalPages ?: 1
                }
            } catch (e: Exception) {
                Log.e("RecordTab", "❌ 기록 실패", e)
                recordList = emptyList()
            }
            isRecordsLoading = false
        }
    }

    // 자동 로드
    LaunchedEffect(statsSelectedPeriod, statsSelectedExerciseId, statsSelectedMetric) {
        if (selectedView == "변화추이" && authToken != null) loadStatistics()
    }

    LaunchedEffect(currentPage, recordsSelectedExerciseId) {
        if (selectedView == "운동기록조회" && authToken != null) loadRecords()
    }

    LaunchedEffect(selectedView) {
        if (authToken == null) return@LaunchedEffect
        when (selectedView) {
            "변화추이" -> loadStatistics()
            "운동기록조회" -> loadRecords()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(LightGray).padding(16.dp)
    ) {
        // 탭 선택
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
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
                Column(modifier = Modifier.fillMaxSize()) {
                    // 운동 선택
                    Text("운동 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                statsSelectedExerciseId = null
                                showStatsExerciseList = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (statsSelectedExerciseId == null) PrimaryBlue else MediumGray
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("전체", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showStatsExerciseList = !showStatsExerciseList },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (statsSelectedExerciseId != null) PrimaryBlue else MediumGray
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                if (statsSelectedExerciseId == null) "운동 선택 ${if (showStatsExerciseList) "▲" else "▼"}"
                                else exerciseList.find { it.id == statsSelectedExerciseId }?.name ?: "운동 선택",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // 운동 목록
                    if (showStatsExerciseList) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                exerciseList.chunked(2).forEach { rowExercises ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowExercises.forEach { exercise ->
                                            val isSelected = statsSelectedExerciseId == exercise.id
                                            OutlinedButton(
                                                onClick = {
                                                    statsSelectedExerciseId = exercise.id
                                                    showStatsExerciseList = false
                                                },
                                                modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else Color.White,
                                                    contentColor = if (isSelected) PrimaryBlue else Color.Black
                                                ),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) PrimaryBlue else Color(0xFFCCCCCC)
                                                ),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    exercise.name,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                        if (rowExercises.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 지표 선택
                    Text("지표 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "accuracy" to "정확도",
                            "count" to "횟수",
                            "duration" to "시간"
                        ).forEach { (value, label) ->
                            Button(
                                onClick = { statsSelectedMetric = value },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (statsSelectedMetric == value) AccentOrange else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(label, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // 기간 선택
                    Text("기간 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("weekly" to "주간", "monthly" to "월간").forEach { (value, label) ->
                            Button(
                                onClick = { statsSelectedPeriod = value },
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
                        modifier = Modifier.fillMaxWidth().height(350.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            val selectedName = exerciseList.find { it.id == statsSelectedExerciseId }?.name ?: "전체"
                            val metricLabel = when (statsSelectedMetric) {
                                "accuracy" -> "정확도"
                                "count" -> "횟수"
                                "duration" -> "시간"
                                else -> "정확도"
                            }
                            Text("$selectedName - $metricLabel", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

                            if (isStatsLoading) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            } else if (statsData.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("기간 내 운동 기록이 없습니다", color = Color.Gray)
                                }
                            } else {
                                // 최대값 계산
                                val maxValue = when (statsSelectedMetric) {
                                    "accuracy" -> 100f
                                    "count" -> {
                                        val maxCount = statsData.mapNotNull { it.totalCount }.maxOrNull()?.toFloat() ?: 100f
                                        (maxCount * 1.2f).coerceAtLeast(10f)
                                    }
                                    "duration" -> {
                                        val maxDuration = statsData.mapNotNull { it.totalDurationSec }.maxOrNull()?.toFloat() ?: 3600f
                                        ((maxDuration / 60f) * 1.2f).coerceAtLeast(10f)
                                    }
                                    else -> 100f
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    statsData.forEach { stat ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            // 값 계산
                                            val value = when (statsSelectedMetric) {
                                                "accuracy" -> stat.avgAccuracy ?: 0f
                                                "count" -> stat.totalCount?.toFloat() ?: 0f
                                                "duration" -> (stat.totalDurationSec?.toFloat() ?: 0f) / 60f
                                                else -> stat.avgAccuracy ?: 0f
                                            }

                                            val heightRatio = if (maxValue > 0) {
                                                (value / maxValue).coerceIn(0.05f, 1f)
                                            } else {
                                                0.05f
                                            }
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
                                                        containerColor = when (statsSelectedMetric) {
                                                            "accuracy" -> PrimaryBlue
                                                            "count" -> AccentOrange
                                                            "duration" -> AccentGreen
                                                            else -> PrimaryBlue
                                                        }
                                                    ),
                                                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                                ) {}
                                            }

                                            val day = stat.date.split("-").getOrNull(2) ?: "?"
                                            Text("${day}일", fontSize = 10.sp)

                                            val displayValue = when (statsSelectedMetric) {
                                                "accuracy" -> "${value.toInt()}%"
                                                "count" -> "${value.toInt()}회"
                                                "duration" -> "${value.toInt()}분"
                                                else -> "${value.toInt()}%"
                                            }
                                            Text(displayValue, fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "운동기록조회" -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 운동 선택
                    Text("운동 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                recordsSelectedExerciseId = null
                                showRecordsExerciseList = false
                                currentPage = 1
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (recordsSelectedExerciseId == null) PrimaryBlue else MediumGray
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("전체", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showRecordsExerciseList = !showRecordsExerciseList },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (recordsSelectedExerciseId != null) PrimaryBlue else MediumGray
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                if (recordsSelectedExerciseId == null) "운동 선택 ${if (showRecordsExerciseList) "▲" else "▼"}"
                                else exerciseList.find { it.id == recordsSelectedExerciseId }?.name ?: "운동 선택",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // 운동 목록
                    if (showRecordsExerciseList) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                exerciseList.chunked(2).forEach { rowExercises ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowExercises.forEach { exercise ->
                                            val isSelected = recordsSelectedExerciseId == exercise.id
                                            OutlinedButton(
                                                onClick = {
                                                    recordsSelectedExerciseId = exercise.id
                                                    showRecordsExerciseList = false
                                                    currentPage = 1
                                                },
                                                modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else Color.White,
                                                    contentColor = if (isSelected) PrimaryBlue else Color.Black
                                                ),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) PrimaryBlue else Color(0xFFCCCCCC)
                                                ),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    exercise.name,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                        if (rowExercises.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 기록 리스트
                    if (isRecordsLoading) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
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
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("[${record.posture}] ${record.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text(record.datetime, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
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
                                                Text(
                                                    if (record.time.isNotEmpty()) record.time else "0초",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AccentGreen
                                                )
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
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { if (currentPage > 1) currentPage-- }, enabled = currentPage > 1) {
                                Text("◀", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (currentPage > 1) PrimaryBlue else Color.Gray)
                            }
                            Text("$currentPage / $totalPages", modifier = Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold)
                            TextButton(onClick = { if (currentPage < totalPages) currentPage++ }, enabled = currentPage < totalPages) {
                                Text("▶", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (currentPage < totalPages) PrimaryBlue else Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text("오류") },
            text = { Text(errorMessage ?: "") },
            confirmButton = { TextButton(onClick = { errorMessage = null }) { Text("확인") } }
        )
    }
}

private fun mapToUiModel(apiRecord: ExerciseRecordItem): ExerciseRecord {
    val timeDisplay = when {
        apiRecord.totalDurationSec >= 60 -> "${apiRecord.totalDurationSec / 60}분"
        apiRecord.totalDurationSec > 0 -> "${apiRecord.totalDurationSec}초"
        else -> "0초"
    }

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
        time = timeDisplay,
        accuracy = apiRecord.avgAccuracy.toInt(),
        datetime = formattedDate,
        hasVideo = !apiRecord.videoPath.isNullOrEmpty()
    )
}

private data class ExerciseItem(val id: Int, val name: String, val category: String)

@Preview(showBackground = true)
@Composable
fun PreviewRecordTab() {
    MaterialTheme {
        HomeScreen(selectedTab = 3, onTabSelected = {}, onExerciseClick = {_,_ ->}, onLogout = {})
    }
}