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

    const val RESULT_SCREEN_BASE = "result"

    // ⭐️ 2. 파라미터를 포함한 전체 경로 추가
    // (경로에 파일 경로(slashes '/')가 포함되면 깨지므로, Query Parameter 방식을 사용합니다)
    const val RESULT_SCREEN_ROUTE = "$RESULT_SCREEN_BASE?" +
            "reps={reps}&" +
            "accuracy={accuracy}&" +
            "time={time}&" +
            "path={path}"

    // 5. 파라미터를 포함한 전체 경로
    // ⭐️ {userExerciseId} 파라미터를 경로에 추가
    const val EXERCISE_DETAIL_ROUTE = "$EXERCISE_DETAIL_BASE/{exerciseName}/{userExerciseId}"
    const val EXERCISE_CAMERA_ROUTE = "$EXERCISE_CAMERA_BASE/{exerciseName}/{modeId}"
}