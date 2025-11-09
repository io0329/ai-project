package com.example.myapplication.ui.screens.record
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.navigation.HomeScreen
import com.example.myapplication.ui.theme.*

// ✅ ViewModel/의존성 없이 API를 호출하기 위한 import
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

// ✅ API 응답 날짜 형식(Input)
private val apiDateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
// ✅ UI 표시 날짜 형식(Output)
private val uiDateFormatter = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault())

// ❌❌❌ FAKE_TOKEN 삭제 ❌❌❌
// private const val FAKE_TOKEN = "..."

@Composable
fun RecordTab() {
    // --- 기존 로컬 UI 상태 ---
    var selectedView by remember { mutableStateOf("변화추이") }
    var selectedMetric by remember { mutableStateOf("횟수") }
    var selectedMonth by remember { mutableStateOf(12) }
    var selectedDate by remember { mutableStateOf("2024.12.10") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showVideoDialog by remember { mutableStateOf(false) }
    var selectedVideoRecord by remember { mutableStateOf<ExerciseRecord?>(null) }
    // ---

    // ✅ API 데이터를 저장할 UI 상태 (ViewModel의 UiState 역할)
    var isLoading by remember { mutableStateOf(false) }
    var exerciseList by remember { mutableStateOf<List<ExerciseItem>>(emptyList()) } // 필터 버튼용
    var recordList by remember { mutableStateOf<List<ExerciseRecord>>(emptyList()) } // 목록 표시용
    var selectedExerciseId by remember { mutableStateOf<Long?>(null) } // "전체" = null
    var currentPage by remember { mutableStateOf(1) }
    var totalPages by remember { mutableStateOf(1) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // ---

    // ✅ Retrofit 서비스 인스턴스
    val apiService = RetrofitClient.apiService

    // ✅ 1단계에서 저장한 실제 토큰 가져오기
    val authToken = RetrofitClient.accessToken

    /**
     * ✅ 1. 운동 목록(필터용) 로드
     * Composable이 처음 시작될 때 1번만 실행 (Unit)
     */
    LaunchedEffect(Unit) {
        if (authToken == null) {
            errorMessage = "로그인이 필요합니다."
            return@LaunchedEffect // 토큰이 없으면 API 호출 중지
        }

        val fullToken = "Bearer $authToken" // ✅ "Bearer " 접두사 추가

        try {
            val response = apiService.getExercises(token = fullToken, page = null)
            if (response.success) {
                exerciseList = response.exercises.map {
                    ExerciseItem(id = it.exerciseId.toLong(), name = it.name, category = it.category)
                }
            } else {
                errorMessage = response.message
            }
        } catch (e: Exception) {
            errorMessage = e.message
        }
    }

    /**
     * ✅ 2. 운동 기록 로드
     * currentPage 또는 selectedExerciseId가 변경될 때마다 실행
     */
    LaunchedEffect(currentPage, selectedExerciseId, authToken) { // ✅ authToken 변경 시에도 재호출
        if (authToken == null) {
            errorMessage = "로그인이 필요합니다."
            recordList = emptyList()
            return@LaunchedEffect // 토큰이 없으면 API 호출 중지
        }

        val fullToken = "Bearer $authToken" // ✅ "Bearer " 접두사 추가

        isLoading = true
        try {
            val response = apiService.getExerciseRecords(
                token = fullToken,
                page = currentPage,
                exerciseId = selectedExerciseId
            )

            if (response.success) {
                val data = response.data
                recordList = data?.records?.map { mapToUiModel(it) } ?: emptyList()
                totalPages = data?.totalPages ?: 1
            } else {
                errorMessage = response.message
                recordList = emptyList()
            }
        } catch (e: Exception) {
            errorMessage = e.message
            recordList = emptyList()
        }
        isLoading = false
    }

    // ✅ ID로 선택된 운동 이름 찾기 (UI 표시용)
    val selectedExerciseName = exerciseList.find {
        it.id == selectedExerciseId
    }?.name ?: "전체"


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp)
    ) {
        Row(
            // ... (변화추이 / 운동기록조회 버튼 - 수정 없음)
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
                    Text("운동 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

                    // ✅ 가로 스크롤 Row
                    val scrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // ✅ "전체" 버튼 (ID: null)
                        Button(
                            onClick = { selectedExerciseId = null },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedExerciseId == null) PrimaryBlue else MediumGray
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("전체", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // ✅ API로 받아온 '모든' 운동 목록
                        exerciseList.forEach { exercise ->
                            Button(
                                onClick = { selectedExerciseId = exercise.id },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedExerciseId == exercise.id) PrimaryBlue else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(exercise.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text("측정 항목", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("횟수", "시간", "정확도").forEach { metric ->
                            Button(
                                onClick = { selectedMetric = metric },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedMetric == metric) AccentGreen else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(metric, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (selectedMonth > 1) selectedMonth-- }) {
                            Text("◀", fontSize = 24.sp, color = PrimaryBlue)
                        }
                        Text(
                            "2024년 ${selectedMonth}월",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        IconButton(onClick = { if (selectedMonth < 12) selectedMonth++ }) {
                            Text("▶", fontSize = 24.sp, color = PrimaryBlue)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                // ✅ 선택된 이름으로 동적 변경
                                text = "$selectedExerciseName - $selectedMetric (${selectedMonth}월)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // (그래프 부분은 임시 데이터 유지)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                repeat(7) { index ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        val height = (50 + index * 20).dp
                                        Box(
                                            modifier = Modifier
                                                .width(30.dp)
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
                                        Text("${index * 5 + 1}일", fontSize = 10.sp)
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
                    Card(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("📅", fontSize = 20.sp)
                                Text("날짜 선택:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(selectedDate, fontSize = 14.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                            }
                            Text("▼", color = Color.Gray)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // ✅ API에서 받은 recordList 사용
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                "[${record.posture}] ${record.name}",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (record.hasVideo) {
                                                Text("🎥", fontSize = 16.sp)
                                            }
                                        }
                                        if (record.hasVideo) {
                                            Button(
                                                onClick = {
                                                    selectedVideoRecord = record
                                                    showVideoDialog = true
                                                },
                                                modifier = Modifier.height(32.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = AccentGreen
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                            ) {
                                                Text("▶ 재생", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Text(
                                                record.datetime,
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                    if (!record.hasVideo) {
                                        Text(
                                            record.datetime,
                                            fontSize = 12.sp,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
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

                    // ✅ 페이징 컨트롤
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { currentPage = (currentPage - 1).coerceAtLeast(1) },
                            enabled = currentPage > 1
                        ) {
                            Text("◀", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                        Text(
                            "$currentPage / $totalPages",
                            modifier = Modifier.padding(horizontal = 16.dp),
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { currentPage = (currentPage + 1).coerceAtMost(totalPages) },
                            enabled = currentPage < totalPages
                        ) {
                            Text("▶", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                    }
                }
            }
        }
    }

    // ... (날짜 선택 다이얼로그 - 수정 없음) ...
    if (showDatePicker) {
        AlertDialog(
            onDismissRequest = { showDatePicker = false },
            title = { Text("날짜 선택") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("날짜를 선택하세요", fontSize = 14.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))

                    listOf(
                        "2024.12.10",
                        "2024.12.09",
                        "2024.12.08",
                        "2024.12.07",
                        "2024.12.06"
                    ).forEach { date ->
                        Card(
                            onClick = {
                                selectedDate = date
                                showDatePicker = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedDate == date) PrimaryBlue.copy(alpha = 0.2f) else Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(date, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                if (selectedDate == date) {
                                    Text("✓", fontSize = 20.sp, color = PrimaryBlue)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("닫기")
                }
            }
        )
    }

    // ... (비디오 재생 다이얼로그 - 수정 없음) ...
    if (showVideoDialog && selectedVideoRecord != null) {
        AlertDialog(
            onDismissRequest = {
                showVideoDialog = false
                selectedVideoRecord = null
            },
            title = { Text("운동 영상") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF2C2C2E)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("▶", fontSize = 48.sp, color = Color.White)
                                Text(
                                    "운동 영상 재생",
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "[${selectedVideoRecord!!.posture}] ${selectedVideoRecord!!.name}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            selectedVideoRecord!!.datetime,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("횟수", fontSize = 10.sp, color = Color.Gray)
                                Text("${selectedVideoRecord!!.count}회", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("시간", fontSize = 10.sp, color = Color.Gray)
                                Text(selectedVideoRecord!!.time, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("정확도", fontSize = 10.sp, color = Color.Gray)
                                Text("${selectedVideoRecord!!.accuracy}%", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showVideoDialog = false
                    selectedVideoRecord = null
                }) {
                    Text("닫기")
                }
            }
        )
    }
}


/**
 * ✅ ViewModel의 Helper 함수를 Composable 밖으로 이동
 * API 응답(ExerciseRecordItem)을 UI에서 사용하는 ExerciseRecord로 매핑합니다.
 */
private fun mapToUiModel(apiRecord: ExerciseRecordItem): ExerciseRecord {
    val durationInMinutes = "${apiRecord.totalDurationSec / 60}분" // 예: "10분"

    val formattedDate = try {
        val date = apiDateFormatter.parse(apiRecord.startedAt)
        uiDateFormatter.format(date) // "2024.12.10 14:30"
    } catch (e: Exception) {
        apiRecord.startedAt // 파싱 실패시 원본
    }

    return ExerciseRecord(
        posture = apiRecord.exerciseCategory,
        name = apiRecord.exerciseName,
        count = apiRecord.totalCount,
        time = durationInMinutes,
        accuracy = apiRecord.avgAccuracy.toInt(),
        datetime = formattedDate,
        // 'hasVideo'는 videoPath가 null이 아니고 비어있지 않은지 여부로 판단
        hasVideo = !apiRecord.videoPath.isNullOrEmpty()
    )
}

/**
 * ✅ ViewModel의 UiState에 있던 ExerciseItem을
 * Composable 밖으로 이동
 * (Dto.kt의 ExerciseData와 RecordScreen의 ExerciseItem 간의 변환)
 */
private data class ExerciseItem(
    val id: Long,
    val name: String,
    val category: String
)


@Preview(showBackground = true)
@Composable
fun PreviewRecordTab() {
    MaterialTheme {
        // 프리뷰는 FAKE_TOKEN을 사용하지 않아 API 호출이 실패하므로
        // 실제 테스트는 에뮬레이터/기기에서 실행해야 합니다.
        HomeScreen(
            selectedTab = 3,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}