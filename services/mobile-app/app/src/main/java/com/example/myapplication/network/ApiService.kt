package com.example.myapplication.network
import com.example.myapplication.data.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("api/auth/signup")
    suspend fun signup(@Body request: SignupRequest): ApiResponse

    @POST("api/auth/signup/verify-email")
    suspend fun verifyEmail(
        @Body request: EmailVerificationRequest,
        @Query("login_id") loginId: String
    ): ApiResponse

    @POST("api/auth/check-id")
    suspend fun checkId(@Body request: IdCheckRequest): ApiResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse

    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String): ApiResponse

    @POST("api/auth/password-reset/request")
    suspend fun requestPasswordReset(@Body request: PasswordResetRequest): ApiResponse

    @POST("api/auth/password-reset/request/verify-email")
    suspend fun verifyPasswordResetEmail(
        @Body request: PasswordResetVerifyRequest,
        @Query("login_id") loginId: String,
        @Query("email") email: String
    ): ApiResponse

    @POST("api/auth/password-reset/confirm")
    suspend fun confirmPasswordReset(
        @Query("login_id") loginId: String,    // Query 추가!
        @Query("email") email: String,         // Query 추가!
        @Body request: PasswordResetConfirmRequest
    ): ApiResponse

    @POST("api/auth/find-id")
    suspend fun findId(@Body request: FindIdRequest): ApiResponse

    @POST("api/auth/find-id/verify-email")
    suspend fun findIdVerify(
        @Body request: FindIdVerifyRequest,
        @Query("email") email: String
    ): ApiResponse

    @GET("api/users/me")
    suspend fun getUserInfo(
        @Header("Authorization") token: String
    ): UserInfoResponse

    @GET("api/users/me/exercises")
    suspend fun getExercises(
        @Header("Authorization") token: String,
        @Query("category") category: String? = null
    ): ExerciseListResponse

    @GET("api/users/me/mileage_shop")
    suspend fun getMileageShop(
        @Header("Authorization") token: String
    ): MileageShopResponse

    @GET("api/users/me/mileage_ledger")  // POST → GET, history → mileage_ledger
    suspend fun getMileageHistory(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1
    ): MileageHistoryResponse

    @POST("api/users/me/mileage/spend")  // purchase → spend
    suspend fun spendMileage(  // 함수명 변경
        @Header("Authorization") token: String,
        @Body request: MileagePurchaseRequest
    ): MileagePurchaseResponse
    @GET("api/users/me/quests/daily")
    suspend fun getDailyQuests(
        @Header("Authorization") token: String
    ): DailyQuestsResponse

    @POST("api/users/me/quests/daily/complete")
    suspend fun completeQuest(
        @Header("Authorization") token: String,
        @Body request: CompleteQuestRequest
    ): CompleteQuestResponse
}