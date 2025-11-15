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
import com.example.myapplication.ui.screens.result.ResultScreen
import com.example.myapplication.ui.screens.guide.GuideScreen // ⭐️ GuideScreen 임포트

/**
 * HomeScreen (가이드 버튼 추가를 위해 onGuideClick 파라미터 추가)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onExerciseClick: (String, Long?) -> Unit,
    onLogout: () -> Unit,
    onGuideClick: () -> Unit = {}  // ⭐️ 가이드 버튼 클릭 핸들러
) {
    val tabTitles = listOf("홈", "운동목록", "마일리지", "기록확인", "회원정보")

    Scaffold(
        topBar = { TopAppBar(title = { Text(tabTitles[selectedTab]) }) },
        bottomBar = {
            TabRow(selectedTabIndex = selectedTab) {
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
                0 -> HomeTab(
                    onTabSelected = onTabSelected,
                    onGuideClick = onGuideClick  // ⭐️ 가이드 클릭 전달
                )
                1 -> ExerciseListTab(
                    onExerciseClick = { name, id -> onExerciseClick(name, id) },
                    onTabSelected = onTabSelected
                )
                2 -> MileageTab(
                    onExerciseClick = { name, id -> onExerciseClick(name, id) }
                )
                3 -> RecordTab()
                4 -> ProfileTab(onLogout)
            }
        }
    }
}

/**
 * AppNavHost
 */
@Composable
fun AppNavHost(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = AppRoutes.AUTH_GRAPH
    ) {

        // --- 1. 인증 그래프 ---
        navigation(
            startDestination = AppRoutes.START,
            route = AppRoutes.AUTH_GRAPH
        ) {
            composable(AppRoutes.START) {
                StartScreen(
                    onLogin = { isFirstLogin ->
                        if (isFirstLogin) {
                            // ⭐️ 최초 로그인이면 가이드로
                            navController.navigate("${AppRoutes.GUIDE}?fromLogin=true") {
                                popUpTo(AppRoutes.AUTH_GRAPH) { inclusive = true }
                            }
                        } else {
                            // 기존 사용자는 바로 홈으로
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(AppRoutes.AUTH_GRAPH) { inclusive = true }
                            }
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

        // ⭐️ 가이드 화면 추가
        composable(
            route = AppRoutes.GUIDE_ROUTE,
            arguments = listOf(
                navArgument("fromLogin") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val fromLogin = backStackEntry.arguments?.getBoolean("fromLogin") ?: false
            GuideScreen(
                fromLogin = fromLogin,
                onFinish = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.GUIDE) { inclusive = true }
                    }
                }
            )
        }

        // --- 2. 메인 앱 화면 ---
        composable(AppRoutes.HOME) {
            var selectedTab by remember { mutableStateOf(0) }
            HomeScreen(
                selectedTab = selectedTab,
                onTabSelected = { tabIndex -> selectedTab = tabIndex },
                onExerciseClick = { exerciseName, userExerciseId ->
                    val idToPass = userExerciseId ?: 0L
                    navController.navigate("${AppRoutes.EXERCISE_DETAIL_BASE}/$exerciseName/$idToPass")
                },
                onLogout = {
                    navController.navigate(AppRoutes.AUTH_GRAPH) {
                        popUpTo(AppRoutes.HOME) { inclusive = true }
                    }
                },
                onGuideClick = {
                    // ⭐️ 가이드 버튼 클릭 시
                    navController.navigate("${AppRoutes.GUIDE}?fromLogin=false")
                }
            )
        }

        // --- 3. 상세/카메라 화면 ---
        composable(
            route = AppRoutes.EXERCISE_DETAIL_ROUTE,
            arguments = listOf(
                navArgument("exerciseName") { type = NavType.StringType },
                navArgument("userExerciseId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val exerciseName = backStackEntry.arguments?.getString("exerciseName") ?: ""
            val userExerciseId = backStackEntry.arguments?.getLong("userExerciseId") ?: 0L

            ExerciseDetailScreen(
                exerciseName = exerciseName,
                onBack = { navController.popBackStack() },
                onModeSelected = { mode ->
                    val modeId = when (mode) {
                        is ExerciseMode.Record -> "record"
                        is ExerciseMode.Competition -> "competition"
                        else -> "correction"
                    }
                    navController.navigate("${AppRoutes.EXERCISE_CAMERA_BASE}/$exerciseName/$modeId/$userExerciseId")
                }
            )
        }

        composable(
            route = AppRoutes.EXERCISE_CAMERA_ROUTE + "/{userExerciseId}",
            arguments = listOf(
                navArgument("exerciseName") { type = NavType.StringType },
                navArgument("modeId") { type = NavType.StringType },
                navArgument("userExerciseId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val exerciseName = backStackEntry.arguments?.getString("exerciseName") ?: ""
            val modeId = backStackEntry.arguments?.getString("modeId") ?: "correction"
            val userExerciseId = backStackEntry.arguments?.getLong("userExerciseId") ?: 0L

            val exerciseMode = when (modeId) {
                "record" -> ExerciseMode.Record
                "competition" -> ExerciseMode.Competition
                else -> ExerciseMode.Correct
            }

            ExerciseCameraScreen(
                exerciseName = exerciseName,
                exerciseMode = exerciseMode,
                userExerciseId = userExerciseId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToResult = { reps, accuracy, time, path ->
                    val encodedPath = java.net.URLEncoder.encode(path ?: "N/A", "UTF-8")
                    val route = "${AppRoutes.RESULT_SCREEN_BASE}?" +
                            "reps=$reps&" +
                            "accuracy=$accuracy&" +
                            "time=$time&" +
                            "path=$encodedPath"
                    navController.navigate(route) {
                        popUpTo(backStackEntry.destination.id) { inclusive = true }
                    }
                }
            )
        }

        // ResultScreen
        composable(
            route = AppRoutes.RESULT_SCREEN_ROUTE,
            arguments = listOf(
                navArgument("reps") { type = NavType.IntType },
                navArgument("accuracy") { type = NavType.FloatType },
                navArgument("time") { type = NavType.LongType },
                navArgument("path") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val reps = backStackEntry.arguments?.getInt("reps") ?: 0
            val accuracy = backStackEntry.arguments?.getFloat("accuracy") ?: 0f
            val time = backStackEntry.arguments?.getLong("time") ?: 0L
            val encodedPath = backStackEntry.arguments?.getString("path") ?: "N/A"

            val path = java.net.URLDecoder.decode(encodedPath, "UTF-8").let {
                if (it == "N/A" || it.isBlank()) null else it
            }

            ResultScreen(
                navController = navController,
                reps = reps,
                accuracy = accuracy,
                timeInSeconds = time,
                path = path
            )
        }
    }
}

// --- Preview 함수들 ---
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

@Preview(showBackground = true)
@Composable
fun PreviewHomeTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 0,
            onTabSelected = {},
            onExerciseClick = {_,_ ->},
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
            onExerciseClick = {_, _ ->},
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
            onExerciseClick = {_ , _ ->},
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
            onExerciseClick = {_, _ ->},
            onLogout = {}
        )
    }
}