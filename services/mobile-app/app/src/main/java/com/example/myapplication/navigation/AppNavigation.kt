package com.example.myapplication.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.screens.auth.*
import com.example.myapplication.ui.screens.exercise.*
import com.example.myapplication.ui.screens.home.*
import com.example.myapplication.ui.screens.mileage.*
import com.example.myapplication.ui.screens.profile.*
import com.example.myapplication.ui.screens.record.*
import com.example.myapplication.ui.screens.exercise.ExerciseCameraScreen
import com.example.myapplication.ui.screens.exercise.ExerciseDetailScreen
import com.example.myapplication.ui.screens.exercise.ExerciseListTab
import com.example.myapplication.ui.screens.exercise.ExerciseMode





@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onExerciseClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    val tabTitles = listOf("홈", "운동목록", "마일리지", "기록확인", "회원정보")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tabTitles[selectedTab]) }
            )
        },
        bottomBar = {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    icon = { Text("🏠", fontSize = 20.sp) },
                    text = { Text("홈", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    icon = { Text("🏃", fontSize = 20.sp) },
                    text = { Text("운동목록", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    icon = { Text("💰", fontSize = 20.sp) },
                    text = { Text("마일리지", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { onTabSelected(3) },
                    icon = { Text("📊", fontSize = 20.sp) },
                    text = { Text("기록확인", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 4,
                    onClick = { onTabSelected(4) },
                    icon = { Text("👤", fontSize = 20.sp) },
                    text = { Text("회원정보", fontSize = 12.sp) }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeTab(onTabSelected = onTabSelected)
                1 -> ExerciseListTab(onExerciseClick, onTabSelected)
                2 -> MileageTab(onExerciseClick)
                3 -> RecordTab()
                4 -> ProfileTab(onLogout)
            }
        }
    }
}
@Composable
fun FitnessApp() {
    var currentScreen by remember { mutableStateOf("start") }
    var selectedTab by remember { mutableStateOf(0) }
    var selectedExercise by remember { mutableStateOf("") }

    when (currentScreen) {
        "start" -> StartScreen(
            onLogin = { currentScreen = "home" },
            onSignup = { currentScreen = "signup" },
            onFindId = { currentScreen = "findId" },
            onChangePassword = { currentScreen = "changePassword" }
        )
        "signup" -> SignupScreen(onBack = { currentScreen = "start" })
        "findId" -> FindIdScreen(onBack = { currentScreen = "start" })
        "changePassword" -> ChangePasswordScreen(onBack = { currentScreen = "start" })

        "home" -> HomeScreen(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            onExerciseClick = { exercise ->
                selectedExercise = exercise
                currentScreen = "exerciseDetail"
            },
            onLogout = { currentScreen = "start" }
        )

        "exerciseDetail" -> ExerciseDetailScreen(
            exerciseName = selectedExercise,
            onBack = { currentScreen = "home" },
            onModeSelected = { mode ->
                // ✅ 모드에 따라 ExerciseCameraScreen 호출
                currentScreen = when (mode) {
                    ExerciseMode.Correct     -> "camera_correction"
                    ExerciseMode.Record      -> "camera_record"
                    ExerciseMode.Competition -> "camera_competition"
                }
            }
        )

        // ✅ 카메라 화면 연결
        "camera_correction" -> ExerciseCameraScreen(
            exerciseName = selectedExercise,
            exerciseType = "교정",
            onNavigateBack = { currentScreen = "exerciseDetail" }
        )

        "camera_record" -> ExerciseCameraScreen(
            exerciseName = selectedExercise,
            exerciseType = "기록",
            onNavigateBack = { currentScreen = "exerciseDetail" }
        )

        "camera_competition" -> ExerciseCameraScreen(
            exerciseName = selectedExercise,
            exerciseType = "경쟁",
            onNavigateBack = { currentScreen = "exerciseDetail" }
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

@Preview(showBackground = true)
@Composable
fun PreviewProfileTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 4,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}