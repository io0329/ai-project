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
// (필요한 import가 누락되면 추가하세요)


/**
 * ⭐️ 1. [유지] 기존 HomeScreen Composable
 * 이 코드는 제공해주신 파일의 내용과 동일합니다. (수정 없음)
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

/**
 * ⭐️ 2. [대체] 기존 FitnessApp을 NavHost로 대체
 * MainActivity에서 이 Composable을 호출해야 합니다.
 */
@Composable
fun AppNavHost(navController: NavHostController) {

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
                        // "home"으로 이동하되, "auth_graph" 스택은 모두 제거
                        navController.navigate(AppRoutes.HOME) {
                            popUpTo(AppRoutes.AUTH_GRAPH) { inclusive = true }
                        }
                    },
                    onSignup = { navController.navigate(AppRoutes.SIGNUP) },
                    onFindId = { navController.navigate(AppRoutes.FIND_ID) },
                    onChangePassword = { navController.navigate(AppRoutes.CHANGE_PASSWORD) }
                )
            }
            // "뒤로가기" 버튼이 popBackStack을 호출하도록 연결
            composable(AppRoutes.SIGNUP) { SignupScreen(onBack = { navController.popBackStack() }) }
            composable(AppRoutes.FIND_ID) { FindIdScreen(onBack = { navController.popBackStack() }) }
            composable(AppRoutes.CHANGE_PASSWORD) { ChangePasswordScreen(onBack = { navController.popBackStack() }) }
        }

        // --- 2. 메인 앱 화면 (인증 완료 후) ---

        // "home" 경로: 기존 HomeScreen Composable을 표시
        composable(AppRoutes.HOME) {
            // 기존 FitnessApp이 관리하던 'selectedTab' 상태를 여기서 관리
            var selectedTab by remember { mutableStateOf(0) }

            HomeScreen(
                selectedTab = selectedTab,
                onTabSelected = { tabIndex -> selectedTab = tabIndex },
                onExerciseClick = { exerciseName ->
                    // "운동 상세" 화면으로 이동
                    navController.navigate("${AppRoutes.EXERCISE_DETAIL_BASE}/$exerciseName")
                },
                onLogout = {
                    // 로그아웃 시 "인증" 화면으로 이동 (home 스택은 제거)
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
                onModeSelected = { modeString -> // "교정", "기록", "경쟁" 문자열
                    val modeId = when (modeString) {
                        "기록" -> "record"
                        "경쟁" -> "competition"
                        else -> "correction"
                    }
                    navController.navigate("${AppRoutes.EXERCISE_CAMERA_BASE}/$exerciseName/$modeId")
                }
            )
        }

        // "exerciseCamera" 경로
        composable(
            route = AppRoutes.EXERCISE_CAMERA_ROUTE,
            arguments = listOf(
                navArgument("exerciseName") { type = NavType.StringType },
                navArgument("modeId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val exerciseName = backStackEntry.arguments?.getString("exerciseName") ?: ""
            val modeId = backStackEntry.arguments?.getString("modeId") ?: "correction"

            // ExerciseCameraScreen이 "교정", "기록" 등 문자열을 받으므로 변환
            val exerciseType = when (modeId) {
                "record" -> "기록"
                "competition" -> "경쟁"
                else -> "교정"
            }

            ExerciseCameraScreen(
                exerciseName = exerciseName,
                exerciseType = exerciseType, // ⭐️ 기존 코드와 동일하게 String 전달
                onNavigateBack = { navController.popBackStack() } // ✅ 뒤로가기 -> Detail
            )
        }
    }
}


/**
 * ⭐️ 3. [유지] 기존 Preview 코드
 * 이 코드도 제공해주신 파일의 내용과 동일합니다. (수정 없음)
 */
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

// ... (나머지 Preview들도 동일하게 유지) ...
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