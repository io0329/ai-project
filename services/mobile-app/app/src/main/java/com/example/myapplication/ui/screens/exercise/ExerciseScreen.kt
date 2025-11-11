package com.example.myapplication.ui.screens.exercise

import android.content.pm.ActivityInfo
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.ExerciseData
import com.example.myapplication.data.ExerciseRecord
import com.example.myapplication.navigation.HomeScreen
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.ui.theme.AccentGreen
import com.example.myapplication.ui.theme.AccentOrange
import com.example.myapplication.ui.theme.AccentYellow
import com.example.myapplication.ui.theme.LightGray
import com.example.myapplication.ui.theme.PrimaryBlue
import com.example.myapplication.data.ExerciseDetailRepository
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale

// ✅ Document 9의 UI + Document 10의 API 방식
@Composable
fun ExerciseListTab(onExerciseClick: (String, Long?) -> Unit, // ⭐️ (String, Long?)으로 변경
                    onTabSelected: (Int) -> Unit) {
    var expandedCategory by remember { mutableStateOf<String?>(null) }
    var exerciseList by remember { mutableStateOf<List<ExerciseData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showLockedDialog by remember { mutableStateOf(false) }
    var selectedLockedExercise by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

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
                    // ✅ Document 10 방식: isUnlocked 사용
                    exerciseList = response.exercises.map { exercise ->
                        exercise.copy(
                            category = when (exercise.category.uppercase()) {
                                "STAND", "서서" -> "선 자세"
                                "SIT", "앉아서" -> "앉아서"
                                "LIE", "누워서", "누운 자세" -> "누운 자세"
                                "PRONE", "엎드린 자세" -> "엎드린 자세"
                                else -> exercise.category
                            }
                        )
                    }

                    Log.d("ExerciseList", "✅ 운동 목록: ${exerciseList.size}개")
                    exerciseList.forEach {
                        Log.d("ExerciseList", "운동: ${it.name}, 카테고리: ${it.category}, 해금: ${it.isUnlocked}")
                    }
                } else {
                    Log.e("ExerciseList", "❌ API 응답 실패: ${response.message}")
                    errorMessage = "운동 목록을 불러오는데 실패했습니다"
                    showErrorDialog = true
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                Log.e("ExerciseList", "❌ HTTP 에러: ${e.code()}", e)

                // ✅ 에러 응답 본문 출력 (중요!)
                val errorBody = e.response()?.errorBody()?.string()
                Log.e("ExerciseList", "📄 에러 본문: $errorBody")

                isLoading = false

                if (e.code() == 403 || e.code() == 401) {
                    Log.w("ExerciseList", "⚠️ 인증 에러 - Mock 데이터로 전환")
                    exerciseList = RetrofitClient.createMockExerciseList().exercises
                } else {
                    errorMessage = when (e.code()) {
                        400 -> "잘못된 요청입니다. ($errorBody)"  // ✅ 에러 본문 표시
                        404 -> "서버를 찾을 수 없습니다."
                        500 -> "서버 오류가 발생했습니다."
                        else -> "네트워크 오류 (${e.code()})"
                    }
                    showErrorDialog = true
                }
            } catch (e: Exception) {
                Log.e("ExerciseList", "❌ 예외 발생: ${e.message}", e)
                errorMessage = "운동 목록을 불러오는데 실패했습니다"
                showErrorDialog = true
                isLoading = false
            }
        }
    }

    // ✅ Document 9 스타일: 카테고리별 그룹핑
    val exercisesByCategory = exerciseList.groupBy { it.category }

    val categoryEmojis = mapOf(
        "선 자세" to "🧍",
        "엎드린 자세" to "🤸",
        "누운 자세" to "🛏️",
        "앉아서" to "🪑"
    )

    val categoryColors = mapOf(
        "선 자세" to AccentOrange,
        "엎드린 자세" to AccentGreen,
        "누운 자세" to PrimaryBlue,
        "앉아서" to AccentYellow
    )

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (exerciseList.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("운동 목록이 없습니다", fontSize = 16.sp, color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGray)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(exercisesByCategory.entries.toList()) { (category, exercises) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column {
                        // ✅ 카테고리 헤더 (접기/펼치기)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    // V V V 이 3줄을 다시 추가하세요 V V V
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = rememberRipple(bounded = true),
                                    onClick = {
                                        expandedCategory = if (expandedCategory == category) null else category
                                    }
                                )
                                .background(
                                    categoryColors[category]?.copy(alpha = 0.15f) ?: Color.Gray.copy(alpha = 0.15f)
                                )
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    categoryEmojis[category] ?: "",
                                    fontSize = 32.sp
                                )
                                Text(
                                    category,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = categoryColors[category] ?: Color.Gray
                                )
                            }
                            Text(
                                if (expandedCategory == category) "▲" else "▼",
                                fontSize = 18.sp,
                                color = Color.Gray
                            )
                        }

                        // ✅ 펼쳤을 때 운동 목록 (가로 스크롤)
                        if (expandedCategory == category) {
                            LazyRow(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(exercises) { exercise ->
                                    Card(
                                        onClick = {
                                            // ✅ Document 10 방식: isUnlocked 체크
                                            if (!exercise.isUnlocked) {
                                                selectedLockedExercise = exercise.name
                                                showLockedDialog = true
                                            } else {
                                                onExerciseClick(exercise.name, exercise.userExerciseId?.toLong())
                                            }
                                        },
                                        modifier = Modifier
                                            .width(140.dp)
                                            .height(120.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (!exercise.isUnlocked)
                                                Color.Gray.copy(alpha = 0.3f)
                                            else
                                                categoryColors[category]?.copy(alpha = 0.2f) ?: Color.Gray.copy(alpha = 0.2f)
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                if (!exercise.isUnlocked) {
                                                    Text("🔒", fontSize = 36.sp)
                                                    // ✅ 마일리지 가격 표시 (필요시)
                                                    Text(
                                                        "100P",
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AccentOrange
                                                    )
                                                }
                                                Text(
                                                    exercise.name,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (!exercise.isUnlocked) Color.Gray else Color.Black,
                                                    modifier = Modifier.padding(horizontal = 8.dp),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ✅ 잠긴 운동 다이얼로그
    if (showLockedDialog) {
        AlertDialog(
            onDismissRequest = { showLockedDialog = false },
            title = { Text("운동 잠김") },
            text = {
                Text("'$selectedLockedExercise' 운동은 잠겨있습니다.\n마일리지 탭에서 해금할 수 있습니다.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLockedDialog = false
                        onTabSelected(2) // 마일리지 탭으로 이동
                    }
                ) {
                    Text("마일리지 탭으로")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLockedDialog = false }) {
                    Text("취소")
                }
            }
        )
    }

    // ✅ 에러 다이얼로그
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

// ✅ 나머지 함수들 (Document 10 기준)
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
    onModeSelected: (ExerciseMode) -> Unit
) {
    var showModeDialog by remember { mutableStateOf(false) }
    val exerciseDetail = remember(exerciseName) {
        ExerciseDetailRepository.getExerciseDetail(exerciseName)
    }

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
        if (exerciseDetail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("운동 정보를 찾을 수 없습니다", fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onBack) {
                        Text("뒤로 가기")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(LightGray)
            ) {
                // ✅ 운동 이미지 카드 (새로 추가)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // ✅ 실제 운동 이미지 표시
                            if (exerciseDetail.imageResId != null) {
                                Image(
                                    painter = painterResource(id = exerciseDetail.imageResId),
                                    contentDescription = "${exerciseDetail.name} 예시 이미지",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(280.dp)
                                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // 이미지가 없을 경우 기본 아이콘
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(280.dp)
                                        .background(Color(0xFFE8E8E8)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("🏋️", fontSize = 80.sp)
                                        Text(
                                            "이미지 준비중",
                                            fontSize = 14.sp,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                    }
                                }
                            }

                            // 운동 이름 및 영문명
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = exerciseDetail.name,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = exerciseDetail.englishName,
                                    fontSize = 16.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = PrimaryBlue.copy(alpha = 0.15f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = exerciseDetail.category,
                                        fontSize = 14.sp,
                                        color = PrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 운동 설명
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "📝 운동 설명",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentOrange
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = exerciseDetail.description,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                // 주요 근육
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "💪 주요 타겟 근육",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGreen
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                exerciseDetail.targetMuscles.forEach { muscle ->
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = AccentGreen.copy(alpha = 0.15f)
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = muscle,
                                            fontSize = 12.sp,
                                            color = AccentGreen,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 주요 효과
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "✨ 주요 효과",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            exerciseDetail.benefits.forEach { benefit ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        fontSize = 14.sp,
                                        color = PrimaryBlue,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = benefit,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 올바른 방법
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "✅ 올바른 방법",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGreen
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            exerciseDetail.instructions.forEachIndexed { index, instruction ->
                                Row(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = AccentGreen
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.padding(end = 12.dp)
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            fontSize = 12.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = instruction,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 주의사항
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "⚠️ 주의사항",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentOrange
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            exerciseDetail.cautions.forEach { caution ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "⚠",
                                        fontSize = 14.sp,
                                        color = AccentOrange,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = caution,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = Color.DarkGray,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // AI 인식 정보
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = PrimaryBlue.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "🤖 AI 자세 인식 정보",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(
                                    text = "중요 부위: ",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                                Text(
                                    text = exerciseDetail.aiRecognition.keyLandmarks,
                                    fontSize = 14.sp,
                                    color = Color.DarkGray
                                )
                            }

                            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(
                                    text = "인식 타입: ",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                                Text(
                                    text = if (exerciseDetail.aiRecognition.detectionType == "peak") "최고점 감지" else "최저점 감지",
                                    fontSize = 14.sp,
                                    color = Color.DarkGray
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = exerciseDetail.aiRecognition.recognitionMethod,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = Color.DarkGray,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Color.White,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(12.dp)
                            )
                        }
                    }
                }

                // 운동 시작하기 버튼
                item {
                    Button(
                        onClick = { showModeDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("운동 시작하기", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // 하단 여백
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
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
                            onModeSelected(ExerciseMode.Correct)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                    ) {
                        Text("교정 모드")
                    }
                    Button(
                        onClick = {
                            showModeDialog = false
                            onModeSelected(ExerciseMode.Record)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("기록 모드")
                    }
                    Button(
                        onClick = {
                            showModeDialog = false
                            onModeSelected(ExerciseMode.Competition)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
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
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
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
            onModeSelected = { _: ExerciseMode -> }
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
            onExerciseClick = {_, _ ->},
            onLogout = {}
        )
    }
}