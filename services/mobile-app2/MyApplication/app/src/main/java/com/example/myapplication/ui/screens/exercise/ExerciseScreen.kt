package com.example.myapplication.ui.screens.exercise

import android.content.pm.ActivityInfo
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.ExerciseData
import com.example.myapplication.data.ExerciseRecord
import com.example.myapplication.navigation.HomeScreen
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ExerciseListTab(onExerciseClick: (String) -> Unit) {
    val scope = rememberCoroutineScope()

    var allExercises by remember { mutableStateOf<List<ExerciseData>>(emptyList()) }
    var unlockedExercises by remember { mutableStateOf<List<ExerciseData>>(emptyList()) }
    var lockedExercises by remember { mutableStateOf<List<ExerciseData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("전체") }
    var showLockedDialog by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf("") }

    val categories = listOf("전체", "서서", "앉아서", "누워서")

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val token = RetrofitClient.accessToken
                Log.d("ExerciseList", "🔑 사용 중인 토큰: $token")

                if (token.isNullOrEmpty()) {
                    Log.e("ExerciseList", "❌ 토큰이 없습니다!")
                    isLoading = false
                    return@launch
                }

                Log.d("ExerciseList", "API 호출 시작")
                val response = RetrofitClient.apiService.getExercises("Bearer $token")

                Log.d("ExerciseList", "API Response - success: ${response.success}")
                Log.d("ExerciseList", "📦 전체 응답: $response")

                if (response.success) {
                    allExercises = response.exercises
                    Log.d("ExerciseList", "✅ 운동 목록: ${allExercises.size}개")

                    unlockedExercises = allExercises.filter { it.isUnlocked }
                    lockedExercises = allExercises.filter { it.isLocked }

                    Log.d("ExerciseList", "✅ 해금된 운동: ${unlockedExercises.size}개")
                    Log.d("ExerciseList", "✅ 잠긴 운동: ${lockedExercises.size}개")
                } else {
                    Log.e("ExerciseList", "❌ API 응답 실패: ${response.message}")
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                isLoading = false
                Log.e("ExerciseList", "❌ HTTP 에러: ${e.code()}", e)
                Log.e("ExerciseList", "에러 본문: ${e.response()?.errorBody()?.string()}")
            } catch (e: Exception) {
                isLoading = false
                Log.e("ExerciseList", "❌ 예외 발생", e)
                e.printStackTrace()
            }
        }
    }

    val filteredExercises = if (selectedCategory == "전체") {
        unlockedExercises
    } else {
        unlockedExercises.filter { exercise ->
            when (selectedCategory) {
                "서서" -> exercise.category == "STAND" || exercise.category == "서서"
                "앉아서" -> exercise.category == "SIT" || exercise.category == "앉아서"
                "누워서" -> exercise.category == "LIE" || exercise.category == "누워서"
                else -> true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                categories.forEach { category ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedCategory == category) PrimaryBlue
                                else LightGray
                            )
                            .clickable { selectedCategory = category }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            category,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedCategory == category) Color.White else Color.Gray
                        )
                    }
                }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredExercises) { exercise ->
                    Card(
                        onClick = { onExerciseClick(exercise.name) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("✅", fontSize = 28.sp)
                                Column {
                                    Text(
                                        exercise.name,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        exercise.category,
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                            Text(
                                "시작 →",
                                fontSize = 14.sp,
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (lockedExercises.isNotEmpty()) {
                    item {
                        Divider(
                            modifier = Modifier.padding(vertical = 16.dp),
                            thickness = 2.dp
                        )
                        Text(
                            "🔒 잠긴 운동 (마일리지로 해금 가능)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(lockedExercises) { exercise ->
                        Card(
                            onClick = {
                                selectedExercise = exercise.name
                                showLockedDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("🔒", fontSize = 28.sp)
                                    Column {
                                        Text(
                                            exercise.name,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                        Text(
                                            exercise.category,
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                Text(
                                    "해금 필요",
                                    fontSize = 14.sp,
                                    color = AccentOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLockedDialog) {
        AlertDialog(
            onDismissRequest = { showLockedDialog = false },
            title = { Text("운동 잠김") },
            text = {
                Text("'$selectedExercise' 운동은 잠겨있습니다.\n마일리지 탭에서 해금할 수 있습니다.")
            },
            confirmButton = {
                TextButton(onClick = { showLockedDialog = false }) {
                    Text("확인")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompetitionVideoSelectScreen(
    exerciseName: String,
    onBack: () -> Unit,
    onVideoSelected: () -> Unit
) {
    var selectedRecordIndex by remember { mutableStateOf<Int?>(null) }

    val myVideoRecords = listOf(
        ExerciseRecord("선 자세", "스탠딩 니업", 30, "15분", 85, "2024.12.10 14:30", hasVideo = true),
        ExerciseRecord("선 자세", "굿모닝", 28, "14분", 82, "2024.12.08 16:20", hasVideo = true),
        ExerciseRecord("엎드린 자세", "푸시업", 35, "16분", 88, "2024.12.05 10:15", hasVideo = true),
        ExerciseRecord("누운 자세", "크런치", 25, "12분", 88, "2024.12.09 10:20", hasVideo = true),
        ExerciseRecord("누운 자세", "힙쓰러스트", 15, "8분", 95, "2024.12.07 09:15", hasVideo = true),
        ExerciseRecord("선 자세", "크로스 런지", 18, "9분", 92, "2024.12.03 14:30", hasVideo = true)
    ).filter { it.name == exerciseName }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$exerciseName - 내 기록 영상 선택") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightGray)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "내가 저장한 운동 영상",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "과거 기록과 경쟁해보세요!",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryBlue.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "${myVideoRecords.size}개",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (myVideoRecords.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("📹", fontSize = 48.sp)
                            Text(
                                "저장된 영상이 없습니다",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "기록 모드에서 운동을 저장해주세요",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(myVideoRecords.size) { index ->
                        val record = myVideoRecords[index]
                        Card(
                            onClick = { selectedRecordIndex = index },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedRecordIndex == index)
                                    PrimaryBlue.copy(alpha = 0.2f)
                                else
                                    Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("🎥", fontSize = 20.sp)
                                        Text(
                                            "[${record.posture}] ${record.name}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        record.datetime,
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 4.dp, start = 28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 28.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("횟수", fontSize = 10.sp, color = Color.Gray)
                                            Text("${record.count}회", fontSize = 14.sp, color = AccentOrange, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("시간", fontSize = 10.sp, color = Color.Gray)
                                            Text(record.time, fontSize = 14.sp, color = AccentGreen, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("정확도", fontSize = 10.sp, color = Color.Gray)
                                            Text("${record.accuracy}%", fontSize = 14.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                if (selectedRecordIndex == index) {
                                    Text("✓", fontSize = 32.sp, color = PrimaryBlue)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onVideoSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(top = 16.dp),
                enabled = selectedRecordIndex != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("이 영상과 경쟁하기", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exerciseName: String,
    onBack: () -> Unit,
    onModeSelected: (String) -> Unit
) {
    var showModeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exerciseName) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8E8E8))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏋️",
                            fontSize = 80.sp
                        )
                        Text(
                            text = "$exerciseName 예시 이미지",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "운동 설명",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    val description = """
                        $exerciseName 은(는) 효과적인 운동입니다.
                        
                        ✓ 주요 효과:
                        - 근력 강화
                        - 체력 향상
                        - 자세 교정
                        
                        ✓ 운동 방법:
                        1. 올바른 자세로 준비합니다
                        2. 천천히 동작을 수행합니다
                        3. 호흡을 유지합니다
                        4. 반복합니다
                    """.trimIndent()

                    Text(
                        text = description,
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { showModeDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("운동 시작하기", fontSize = 18.sp)
            }
        }
    }

    if (showModeDialog) {
        AlertDialog(
            onDismissRequest = { showModeDialog = false },
            title = { Text("모드 선택") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            showModeDialog = false
                            onModeSelected("교정")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("교정 모드")
                    }
                    Button(
                        onClick = {
                            showModeDialog = false
                            onModeSelected("기록")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("기록 모드")
                    }
                    Button(
                        onClick = {
                            showModeDialog = false
                            onModeSelected("경쟁")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("경쟁 모드")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showModeDialog = false }) {
                    Text("취소")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCorrectionMode(exerciseName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$exerciseName - 교정모드") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶ 예시 영상",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📹 내 카메라",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    )
                ) {
                    Text("시작", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseRecordMode(exerciseName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$exerciseName - 기록모드") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶ 예시 영상",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📹 내 카메라",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(bottom = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue
                    )
                ) {
                    Text("저장", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    )
                ) {
                    Text("시작", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCompetitionMode(exerciseName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$exerciseName - 경쟁모드") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶ 선택한 영상",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📹 내 카메라",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(bottom = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentYellow
                    )
                ) {
                    Text("영상선택", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    )
                ) {
                    Text("시작", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewExerciseDetailScreen() {
    MaterialTheme {
        ExerciseDetailScreen(
            exerciseName = "스탠딩 니업",
            onBack = {},
            onModeSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCompetitionVideoSelectScreen() {
    MaterialTheme {
        CompetitionVideoSelectScreen(
            exerciseName = "스탠딩 니업",
            onBack = {},
            onVideoSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewExerciseListTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 1,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}