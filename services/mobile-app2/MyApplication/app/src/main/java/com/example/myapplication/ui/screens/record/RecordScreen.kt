package com.example.myapplication.ui.screens.record
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import androidx.compose.foundation.background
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

@Composable
fun RecordTab() {
    var selectedView by remember { mutableStateOf("변화추이") }
    var selectedExercise by remember { mutableStateOf("전체") }
    var selectedMetric by remember { mutableStateOf("횟수") }
    var selectedMonth by remember { mutableStateOf(12) }
    var selectedDate by remember { mutableStateOf("2024.12.10") }
    var showDatePicker by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var showVideoDialog by remember { mutableStateOf(false) }
    var selectedVideoRecord by remember { mutableStateOf<ExerciseRecord?>(null) }

    val sampleRecords = listOf(
        ExerciseRecord("선 자세", "스탠딩 니업", 30, "15분", 85, "2024.12.10 14:30", hasVideo = true),
        ExerciseRecord("엎드린 자세", "푸시업", 20, "10분", 90, "2024.12.10 15:00", hasVideo = false),
        ExerciseRecord("선 자세", "굿모닝", 25, "12분", 88, "2024.12.09 10:20", hasVideo = true),
        ExerciseRecord("누운 자세", "크런치", 40, "18분", 82, "2024.12.08 16:45", hasVideo = false),
        ExerciseRecord("누운 자세", "힙쓰러스트", 15, "8분", 95, "2024.12.07 09:15", hasVideo = true)
    )

    val exerciseNames = listOf("전체", "스탠딩 니업", "푸시업", "굿모닝")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp)
    ) {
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
                    Text("운동 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exerciseNames.forEach { exercise ->
                            Button(
                                onClick = { selectedExercise = exercise },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedExercise == exercise) PrimaryBlue else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(exercise, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                                text = "$selectedExercise - $selectedMetric (${selectedMonth}월)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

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
                        items(sampleRecords) { record ->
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { if (currentPage > 1) currentPage-- }) {
                            Text("◀", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                        Text("$currentPage / 5", modifier = Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold)
                        TextButton(onClick = { if (currentPage < 5) currentPage++ }) {
                            Text("▶", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                    }
                }
            }
        }
    }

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