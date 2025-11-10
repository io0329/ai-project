package com.example.myapplication.navigation

// FitnessApp에서 사용하던 화면 경로("start", "home" 등)를 상수로 관리합니다.
object AppRoutes {
    // 1. 그래프 (묶음)
    const val AUTH_GRAPH = "auth_graph" // 인증 묶음

    // 2. 인증 화면
    const val START = "start"
    const val SIGNUP = "signup"
    const val FIND_ID = "findId"
    const val CHANGE_PASSWORD = "changePassword"

    // 3. 메인 화면 (HomeScreen)
    const val HOME = "home"

    // 4. 상세 및 카메라 화면
    const val EXERCISE_DETAIL_BASE = "exerciseDetail"
    const val EXERCISE_CAMERA_BASE = "exerciseCamera"

    // 5. 파라미터를 포함한 전체 경로
    const val EXERCISE_DETAIL_ROUTE = "$EXERCISE_DETAIL_BASE/{exerciseName}"
    const val EXERCISE_CAMERA_ROUTE = "$EXERCISE_CAMERA_BASE/{exerciseName}/{modeId}"
}