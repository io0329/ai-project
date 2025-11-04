package com.example.myapplication.network
import android.util.Log
import com.example.myapplication.data.ApiResponse
import com.example.myapplication.data.CompleteQuestData
import com.example.myapplication.data.CompleteQuestResponse
import com.example.myapplication.data.DailyQuest
import com.example.myapplication.data.DailyQuestsData
import com.example.myapplication.data.DailyQuestsResponse
import com.example.myapplication.data.ExerciseData
import com.example.myapplication.data.ExerciseListResponse
import com.example.myapplication.data.MileageHistoryData
import com.example.myapplication.data.MileageHistoryItem
import com.example.myapplication.data.MileageHistoryResponse
import com.example.myapplication.data.MileagePurchaseData
import com.example.myapplication.data.MileagePurchaseResponse
import com.example.myapplication.data.MileageShopData
import com.example.myapplication.data.MileageShopItem
import com.example.myapplication.data.MileageShopResponse
import com.example.myapplication.data.UserInfoData
import com.example.myapplication.data.UserInfoResponse
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "http://192.168.219.184:8080/"  // ✅ 슬래시 추가
    const val USE_MOCK_MODE = false
    var accessToken: String? = null

    // ✅ 토큰 만료 콜백 추가
    var onTokenExpired: (() -> Unit)? = null

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
            try {
                val response = chain.proceed(request)

                // ✅ 403/401 에러 감지 시 토큰 만료 처리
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

        .create()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }

    fun createMockResponse(success: Boolean = true, message: String = "성공", loginId: String? = null, resetToken: String? = null): ApiResponse {
        val dataMap = if (success) {
            val baseMap = mutableMapOf<String, Any>("access_token" to "mock_token_12345", "nickname" to "테스트유저")
            if (loginId != null) {
                baseMap["login_id"] = loginId
            }
            if (resetToken != null) {
                baseMap["reset_token"] = resetToken
            }
            baseMap
        } else null

        return ApiResponse(
            success = success,
            result_code = if (success) 200 else 400,
            message = message,
            data = dataMap,
            login_id = loginId
        )
    }

    fun createMockExerciseList(): ExerciseListResponse {
        val exercises = listOf(
            ExerciseData(1, "스탠딩 니업", "선 자세", false, null),
            ExerciseData(2, "Y - Exercise", "엎드린 자세", false, null),
            ExerciseData(3, "니푸쉬업", "엎드린 자세", false, 150),
            ExerciseData(4, "굿모닝", "선 자세", false, null),
            ExerciseData(5, "푸시업", "엎드린 자세", false, null),
            ExerciseData(6, "힙쓰러스트", "누운 자세", false, 200),
            ExerciseData(7, "시저크로스", "누운 자세", false, null),
            ExerciseData(8, "바이시클 크런치", "누운 자세", false, null),
            ExerciseData(9, "크런치", "누운 자세", false, null),
            ExerciseData(10, "크로스 런지", "선 자세", false, 180),
            ExerciseData(11, "사이드 런지", "선 자세", false, null),
            ExerciseData(12, "스텝 백워드 다이나믹 런지", "선 자세", false, 220),
            ExerciseData(13, "스텝 포워드 다이나믹 런지", "선 자세", true, 220),
            ExerciseData(14, "스탠딩 사이드 크런치", "선 자세", false, null),
            ExerciseData(15, "라잉 레그 레이즈", "누운 자세", false, 190)
        )
        return ExerciseListResponse(
            success = true,
            result_code = 200,
            message = "운동 목록 조회 성공",
            exercises = exercises
        )
    }

    fun createMockMileageShop(): MileageShopResponse {
        return MileageShopResponse(
            success = true,
            result_code = 200,
            message = "마일리지 상점 조회 성공",
            data = MileageShopData(
                mileage_shop = listOf(
                    MileageShopItem(1, "서서", "스쿼트", 100),
                    MileageShopItem(2, "서서", "스탠딩 니업", 400),
                    MileageShopItem(3, "엎드린 자세", "Y - Exercise", 100), // (예시 ID)
                    MileageShopItem(4, "엎드린 자세", "니푸쉬업", 150)  // (예시 ID
                )
            )
        )
    }

    fun createMockMileageHistory(): MileageHistoryResponse {
        return MileageHistoryResponse(
            success = true,
            result_code = 200,
            message = "마일리지 내역 조회 성공",
            data = MileageHistoryData(
                mileage_history = listOf(
                    MileageHistoryItem("적립", 100, "출석체크 미션 완료", "2025-10-27 09:15:00"),
                    MileageHistoryItem("적립", 50, "스탠딩 니업 운동 완료", "2025-10-26 18:30:00"),
                    MileageHistoryItem("사용", -150, "'니푸쉬업' 운동 구매", "2025-10-26 10:20:00"),
                    MileageHistoryItem("적립", 75, "푸시업 운동 완료", "2025-10-25 14:45:00"),
                    MileageHistoryItem("적립", 100, "일일 퀘스트 완료", "2025-10-25 20:00:00"),
                    MileageHistoryItem("사용", -200, "'힙쓰러스트' 운동 구매", "2025-10-24 11:30:00"),
                    MileageHistoryItem("적립", 50, "굿모닝 운동 완료", "2025-10-24 09:10:00"),
                    MileageHistoryItem("적립", 100, "출석체크 미션 완료", "2025-10-24 08:00:00"),
                    MileageHistoryItem("사용", -100, "'Y - Exercise' 운동 구매", "2025-10-23 15:00:00"),
                    MileageHistoryItem("적립", 50, "크런치 운동 완료", "2025-10-23 19:20:00")
                )
            )
        )
    }

    fun createMockMileagePurchase(exerciseName: String): MileagePurchaseResponse {
        return MileagePurchaseResponse(
            success = true,
            result_code = 200,
            message = "'$exerciseName' 운동이 성공적으로 구매되었습니다.",
            data = MileagePurchaseData(new_balance_mileage = 12000)
        )
    }

    fun createMockUserInfo(): UserInfoResponse {
        return UserInfoResponse(
            success = true,
            result_code = 200,
            message = "사용자 정보 조회 성공",
            data = UserInfoData(
                nickname = "운동왕김철수",
                mileage = 1500,
                email = "user@example.com",
                birth_date = "1990-01-01"

            )
        )
    }
    fun createMockDailyQuests(): DailyQuestsResponse {
        return DailyQuestsResponse(
            success = true,
            result_code = 200,
            message = "일일 퀘스트 조회 성공",
            data = DailyQuestsData(
                quests = listOf(
                    DailyQuest(
                        quest_id = 1,
                        title = "앱 접속하기",
                        description = "오늘 앱에 접속",
                        reward = 10,
                        is_completed = true,
                        progress = 1,
                        required = 1
                    ),
                    DailyQuest(
                        quest_id = 2,
                        title = "운동 2회 완료",
                        description = "임의 운동 2회 완료하기",
                        reward = 30,
                        is_completed = false,
                        progress = 0,
                        required = 2
                    ),
                    DailyQuest(
                        quest_id = 3,
                        title = "선 자세 운동 하기",
                        description = "선 자세 운동 1회 완료",
                        reward = 20,
                        is_completed = false,
                        progress = 0,
                        required = 1
                    ),
                    DailyQuest(
                        quest_id = 4,
                        title = "정확도 85% 이상",
                        description = "운동 정확도 85% 이상 달성",
                        reward = 50,
                        is_completed = false,
                        progress = 0,
                        required = 1
                    )
                ),
                total_earned_today = 10
            )
        )
    }

    fun createMockCompleteQuest(questId: Int, reward: Int): CompleteQuestResponse {
        return CompleteQuestResponse(
            success = true,
            result_code = 200,
            message = "퀘스트 완료! ${reward}P를 획득했습니다.",
            data = CompleteQuestData(
                new_balance_mileage = 1500 + reward,
                earned_mileage = reward
            )
        )
    }
}