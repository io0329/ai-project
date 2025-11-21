package com.example.myapplication.network

import com.example.myapplication.data.*
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "http://ceprj.gachon.ac.kr:60007"
    const val USE_MOCK_MODE = false
    var accessToken: String? = null
    var onTokenExpired: (() -> Unit)? = null

    // ✅ 로깅 인터셉터 추가
    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("OkHttp", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)  // ✅ 추가
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
            try {
                val response = chain.proceed(request)
                if (response.code == 403 || response.code == 401) {
                    Log.e("RetrofitClient", "토큰 만료 또는 인증 실패 감지: ${response.code}")
                    onTokenExpired?.invoke()
                }
                response
            } catch (e: Exception) {
                throw e
            }
        }
        .build()

    private val gson = com.google.gson.GsonBuilder()
        .setLenient()  // ✅ 추가
        .create()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }


// ==================== Mock 응답 함수들 ====================

    // 범용 ApiResponse Mock
    fun <T> createMockResponse(
        success: Boolean = true,
        message: String = "성공",
        data: T? = null
    ): ApiResponse<T> {
        return ApiResponse(
            success = success,
            resultCode = if (success) 200 else 400,
            message = message,
            data = data
        )
    }

    // 로그인 Mock
    fun createMockLoginResponse(success: Boolean = true): ApiResponse<LoginData> {
        val loginData = if (success) {
            LoginData(
                accessToken = "mock_token_12345",
                userInfo = LoginUserInfo(
                    id = 1,
                    loginId = "test_user",
                    nickname = "테스트유저"
                )
            )
        } else null

        return createMockResponse(
            success = success,
            message = if (success) "로그인 성공" else "로그인 실패",
            data = loginData
        )
    }

// RetrofitClient.kt의 Mock 함수들 부분에 추가

    // ✅ 아이디 찾기 Mock (새 구조)
    fun createMockFindIdVerifyResponse(
        success: Boolean = true,
        loginId: String = "user123"
    ): FindIdVerifyResponse {
        return FindIdVerifyResponse(
            success = success,
            resultCode = if (success) 200 else 400,
            message = if (success) "아이디 찾기가 완료되었습니다." else "인증 실패",
            loginId = loginId
        )
    }

    // 회원 정보 조회 Mock (userInfo 직접)
    fun createMockUserInfo(): UserInfoApiResponse {
        return UserInfoApiResponse(
            success = true,
            resultCode = 200,
            message = "회원 정보 조회 성공",
            userInfo = UserInfo(  // ✅ Wrapper 제거, UserInfo 직접 사용
                id = 1,
                loginId = "test_user",
                nickname = "운동왕김철수",
                birthDate = "1995-08-04",
                email = "test@example.com",
                sex = 1,
                balanceMileage = 1500,
                createdAt = "2025-01-01 00:00:00"
            )
        )
    }

    // 운동 목록 Mock - exercises 직접 반환
    fun createMockExerciseList(): ExerciseListResponse {
        return ExerciseListResponse(
            success = true,
            resultCode = 200,
            message = "운동 목록 조회 성공",
            exercises = listOf(
                // ========== STAND (서서) ==========
                ExerciseData(
                    userExerciseId = 101, // ✅ [수정] userExerciseId 추가
                    exerciseId = 1,
                    category = "STAND",
                    name = "스탠딩 니업",
                    isUnlocked = true
                ),
                ExerciseData(
                    userExerciseId = 102, // ✅ [수정] userExerciseId 추가
                    exerciseId = 4,
                    category = "STAND",
                    name = "굿모닝",
                    isUnlocked = true
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 10,
                    category = "STAND",
                    name = "크로스 런지",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 11,
                    category = "STAND",
                    name = "사이드 런지",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 12,
                    category = "STAND",
                    name = "스텝 백워드 다이나믹 런지",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 13,
                    category = "STAND",
                    name = "스텝 포워드 다이나믹 런지",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 14,
                    category = "STAND",
                    name = "스탠딩 사이드 크런치",
                    isUnlocked = false
                ),

                // ========== SIT (앉아서) ==========
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 2,
                    category = "SIT",
                    name = "Y - Exercise",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 3,
                    category = "SIT",
                    name = "니푸쉬업",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 5,
                    category = "SIT",
                    name = "푸시업",
                    isUnlocked = false
                ),

                // ========== LIE (누워서) ==========
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 6,
                    category = "LIE",
                    name = "힙쓰러스트",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 7,
                    category = "LIE",
                    name = "시저크로스",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 8,
                    category = "LIE",
                    name = "바이시클 크런치",
                    isUnlocked = false
                ),
                ExerciseData(
                    userExerciseId = 103, // ✅ [수정] userExerciseId 추가
                    exerciseId = 9,
                    category = "LIE",
                    name = "크런치",
                    isUnlocked = true
                ),
                ExerciseData(
                    userExerciseId = null, // ✅ [수정] userExerciseId 추가
                    exerciseId = 15,
                    category = "LIE",
                    name = "라잉 레그 레이즈",
                    isUnlocked = false
                )
            )
        )
    }

    fun createMockMileageShop(): MileageShopResponse {
        return MileageShopResponse(
            success = true,
            resultCode = 200,
            message = "마일리지 상점 조회 성공",
            data = MileageShopData(
                mileageShop = listOf(
                    MileageShopItem(
                        exerciseId = 1,
                        userExerciseId = 101,
                        category = "서서",
                        exercise = "스쿼트",
                        amount = 100
                    ),
                    MileageShopItem(
                        exerciseId = 2,
                        userExerciseId = 102,
                        category = "서서",
                        exercise = "스탠딩 니업",
                        amount = 400
                    ),
                    MileageShopItem(
                        exerciseId = 3,
                        userExerciseId = 103,
                        category = "엎드린 자세",
                        exercise = "Y - Exercise",
                        amount = 100
                    ),
                    MileageShopItem(
                        exerciseId = 4,
                        userExerciseId = 104,
                        category = "엎드린 자세",
                        exercise = "니푸쉬업",
                        amount = 150
                    ),
                    MileageShopItem(
                        exerciseId = 5,
                        userExerciseId = 105,
                        category = "서서",
                        exercise = "굿모닝",
                        amount = 200
                    )
                )
            )
        )
    }

    // 마일리지 내역 Mock
    fun createMockMileageHistory(): MileageHistoryResponse {
        return MileageHistoryResponse(
            success = true,
            resultCode = 200,
            message = "마일리지 내역 조회 성공",
            data = MileageHistoryData(
                mileageHistory = listOf(
                    MileageHistoryItem(type = "적립", amount = 100, reason = "출석체크 미션 완료", date = "2025-10-27 09:15:00"),
                    MileageHistoryItem(type = "적립", amount = 50, reason = "스탠딩 니업 운동 완료", date = "2025-10-26 18:30:00"),
                    MileageHistoryItem(type = "사용", amount = -150, reason = "'니푸쉬업' 운동 구매", date = "2025-10-26 10:20:00"),
                    MileageHistoryItem(type = "적립", amount = 75, reason = "푸시업 운동 완료", date = "2025-10-25 14:45:00"),
                    MileageHistoryItem(type = "적립", amount = 100, reason = "일일 퀘스트 완료", date = "2025-10-25 20:00:00"),
                    MileageHistoryItem(type = "사용", amount = -200, reason = "'힙쓰러스트' 운동 구매", date = "2025-10-24 11:30:00"),
                    MileageHistoryItem(type = "적립", amount = 50, reason = "굿모닝 운동 완료", date = "2025-10-24 09:10:00"),
                    MileageHistoryItem(type = "적립", amount = 100, reason = "출석체크 미션 완료", date = "2025-10-24 08:00:00"),
                    MileageHistoryItem(type = "사용", amount = -100, reason = "'Y - Exercise' 운동 구매", date = "2025-10-23 15:00:00"),
                    MileageHistoryItem(type = "적립", amount = 50, reason = "크런치 운동 완료", date = "2025-10-23 19:20:00")
                )
            )
        )
    }

    // 마일리지 사용 Mock
    fun createMockMileageSpend(exerciseName: String): MileageSpendResponse {
        return MileageSpendResponse(
            success = true,
            resultCode = 200,
            message = "'$exerciseName' 운동이 성공적으로 구매되었습니다.",
            data = MileageSpendData(newBalanceMileage = 12000)
        )
    }

// RetrofitClient.kt 의 createMockChallenges 함수 수정

    fun createMockChallenges(): ChallengesResponse {
        return ChallengesResponse(
            success = true,
            resultCode = 200,
            message = "오늘의 챌린지 조회 성공",
            challenges = listOf(
                Challenge(
                    questTitle = "오늘의 첫 로그인",
                    questType = "LOGIN",
                    targetValue = 1,
                    currentValue = 1,
                    rewardMileage = 50,
                    status = "COMPLETED"
                ),
                Challenge(
                    questTitle = "스쿼트 30회 하기",
                    questType = "REPS",
                    targetValue = 30,
                    currentValue = 15,
                    rewardMileage = 100,
                    status = "IN_PROGRESS"
                ),
                Challenge(
                    questTitle = "선 자세 운동 하기",
                    questType = "CATEGORY",
                    targetValue = 1,
                    currentValue = 0,
                    rewardMileage = 75,
                    status = "IN_PROGRESS"
                ),
                Challenge(
                    questTitle = "정확도 85% 이상 달성",
                    questType = "ACCURACY",
                    targetValue = 85,
                    currentValue = 0,
                    rewardMileage = 120,
                    status = "IN_PROGRESS"
                )
            )
        )
    }

    // 문의사항 목록 Mock
    fun createMockInquiries(): InquiriesResponse {
        return InquiriesResponse(
            success = true,
            resultCode = 200,
            message = "문의 내역 조회 성공",
            data = InquiriesData(
                inquiries = listOf(
                    InquiryItem(
                        inquiryId = 25,
                        category = "REPORT",
                        title = "자세 분석 센서 오류 문의",
                        status = "답변 완료",
                        createdAt = "2025-10-05 11:20:00"
                    ),
                    InquiryItem(
                        inquiryId = 26,
                        category = "QNA",
                        title = "마일리지 사용법 질문",
                        status = "처리중",
                        createdAt = "2025-10-07 18:00:00"
                    )
                )
            )
        )
    }
}