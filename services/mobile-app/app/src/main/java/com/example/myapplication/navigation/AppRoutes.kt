package com.example.myapplication.navigation

object AppRoutes {
    // 1. 그래프 (묶음)
    const val AUTH_GRAPH = "auth_graph"

    // 2. 인증 화면
    const val START = "start"
    const val SIGNUP = "signup"
    const val FIND_ID = "findId"
    const val CHANGE_PASSWORD = "changePassword"

    // 3. 메인 화면
    const val HOME = "home"

    // ⭐️ 가이드 화면 추가
    const val GUIDE = "guide"
    const val GUIDE_ROUTE = "$GUIDE?fromLogin={fromLogin}"

    // 4. 상세 및 카메라 화면
    const val EXERCISE_DETAIL_BASE = "exerciseDetail"
    const val EXERCISE_CAMERA_BASE = "exerciseCamera"
    const val RESULT_SCREEN_BASE = "result"

    const val RESULT_SCREEN_ROUTE = "$RESULT_SCREEN_BASE?" +
            "reps={reps}&" +
            "accuracy={accuracy}&" +
            "time={time}&" +
            "path={path}"

    const val EXERCISE_DETAIL_ROUTE = "$EXERCISE_DETAIL_BASE/{exerciseName}/{userExerciseId}"
    const val EXERCISE_CAMERA_ROUTE = "$EXERCISE_CAMERA_BASE/{exerciseName}/{modeId}"
}