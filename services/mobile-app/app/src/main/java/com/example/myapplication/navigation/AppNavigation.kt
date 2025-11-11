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
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.myapplication.ui.screens.auth.*
import com.example.myapplication.ui.screens.exercise.*
import com.example.myapplication.ui.screens.home.*
import com.example.myapplication.ui.screens.mileage.*
import com.example.myapplication.ui.screens.profile.*
import com.example.myapplication.ui.screens.record.*
import com.example.myapplication.ui.screens.exercise.ExerciseMode
// ⭐️ import문이 더 필요하면 추가하세요. AppRoutes는 자동으로 임포트됩니다.

/**
 * ⭐️ 1. [유지] 기존 HomeScreen Composable (수정 없음)
 */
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
        topBar = { TopAppBar(title = { Text(tabTitles[selectedTab]) }) },
        bottomBar = {
            TabRow(selectedTabIndex = selectedTab) {
                // (Tab 5개 내용은 동일)
                Tab(selected = selectedTab == 0, onClick = { onTabSelected(0) }, icon = { Text("🏠", fontSize = 20.sp) }, text = { Text("홈", fontSize = 12.sp) })
                Tab(selected = selectedTab == 1, onClick = { onTabSelected(1) }, icon = { Text("🏃", fontSize = 20.sp) }, text = { Text("운동목록", fontSize = 12.sp) })
                Tab(selected = selectedTab == 2, onClick = { onTabSelected(2) }, icon = { Text("💰", fontSize = 20.sp) }, text = { Text("마일리지", fontSize = 12.sp) })
                Tab(selected = selectedTab == 3, onClick = { onTabSelected(3) }, icon = { Text("📊", fontSize = 20.sp) }, text = { Text("기록확인", fontSize = 12.sp) })
                Tab(selected = selectedTab == 4, onClick = { onTabSelected(4) }, icon = { Text("👤", fontSize = 20.sp) }, text = { Text("회원정보", fontSize = 12.sp) })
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

/**
 * ⭐️ 2. [교체] 기존 FitnessApp 함수를 삭제하고 AppNavHost로 교체
 * (MainActivity에서 이 함수를 호출합니다)
 */
@Composable
fun AppNavHost(navController: NavHostController) {

    // AppRoutes에 정의된 경로를 사용합니다.
    NavHost(
        navController = navController,
        startDestination = AppRoutes.AUTH_GRAPH // 1. 앱의 시작점은 "인증"
    ) {

        // --- 1. 인증 그래프 (로그인, 회원가입 등) ---
        navigation(
            startDestination = AppRoutes.START,
            route = AppRoutes.AUTH_GRAPH
        ) {
            composable(AppRoutes.START) {
                StartScreen(
                    onLogin = {
                        navController.navigate(AppRoutes.HOME) {
                            popUpTo(AppRoutes.AUTH_GRAPH) { inclusive = true }
                        }
                    },
                    onSignup = { navController.navigate(AppRoutes.SIGNUP) },
                    onFindId = { navController.navigate(AppRoutes.FIND_ID) },
                    onChangePassword = { navController.navigate(AppRoutes.CHANGE_PASSWORD) }
                )
            }
            composable(AppRoutes.SIGNUP) { SignupScreen(onBack = { navController.popBackStack() }) }
            composable(AppRoutes.FIND_ID) { FindIdScreen(onBack = { navController.popBackStack() }) }
            composable(AppRoutes.CHANGE_PASSWORD) { ChangePasswordScreen(onBack = { navController.popBackStack() }) }
        }

        // --- 2. 메인 앱 화면 (인증 완료 후) ---
        composable(AppRoutes.HOME) {
            var selectedTab by remember { mutableStateOf(0) }
            HomeScreen(
                selectedTab = selectedTab,
                onTabSelected = { tabIndex -> selectedTab = tabIndex },
                onExerciseClick = { exerciseName ->
                    // "운동 상세" 화면으로 이동
                    navController.navigate("${AppRoutes.EXERCISE_DETAIL_BASE}/$exerciseName")
                },
                onLogout = {
                    navController.navigate(AppRoutes.AUTH_GRAPH) {
                        popUpTo(AppRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }

        // "exerciseDetail" 경로
        composable(
            route = AppRoutes.EXERCISE_DETAIL_ROUTE,
            arguments = listOf(navArgument("exerciseName") { type = NavType.StringType })
        ) { backStackEntry ->
            val exerciseName = backStackEntry.arguments?.getString("exerciseName") ?: ""
            ExerciseDetailScreen(
                exerciseName = exerciseName,
                onBack = { navController.popBackStack() }, // ✅ 뒤로가기 -> HOME
                onModeSelected = { mode -> // ExerciseMode 객체를 받음
                    val modeId = when (mode) {
                        is ExerciseMode.Record -> "record"
                        is ExerciseMode.Competition -> "competition"
                        else -> "correction"
                    }
                    // ⭐️ userExerciseId(예: 92)도 함께 전달해야 함
                    // ⚠️ (임시) userExerciseId를 92L로 하드코딩.
                    // ⚠️ 이 ID는 ExerciseListTab -> HomeScreen -> AppNavHost -> ExerciseDetailScreen -> 여기로 전달되어야 함.
                    val tempUserExerciseId = 92L
                    navController.navigate("${AppRoutes.EXERCISE_CAMERA_BASE}/$exerciseName/$modeId/$tempUserExerciseId")
                }
            )
        }

        // "exerciseCamera" 경로
        composable(
            route = AppRoutes.EXERCISE_CAMERA_ROUTE + "/{userExerciseId}", // ⭐️ userExerciseId 추가
            arguments = listOf(
                navArgument("exerciseName") { type = NavType.StringType },
                navArgument("modeId") { type = NavType.StringType },
                navArgument("userExerciseId") { type = NavType.LongType } // ⭐️ Long 타입으로 받음
            )
        ) { backStackEntry ->
            val exerciseName = backStackEntry.arguments?.getString("exerciseName") ?: ""
            val modeId = backStackEntry.arguments?.getString("modeId") ?: "correction"
            val userExerciseId = backStackEntry.arguments?.getLong("userExerciseId") ?: 0L // ⭐️ ID 추출

            val exerciseMode = when (modeId) {
                "record" -> ExerciseMode.Record
                "competition" -> ExerciseMode.Competition
                else -> ExerciseMode.Correct
            }

            ExerciseCameraScreen(
                exerciseName = exerciseName,
                exerciseMode = exerciseMode,
                userExerciseId = userExerciseId, // ⭐️ 추출한 ID 전달
                onNavigateBack = { navController.popBackStack() } // ✅ 뒤로가기 -> Detail
            )
        }
    }
}
@Composable
fun Competition(x0: Nothing?) {
    TODO("Not yet implemented")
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