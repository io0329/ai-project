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

    // ▼▼▼▼▼▼ 4개 API 함수 (수정/추가) ▼▼▼▼▼▼

    /**
     * 1. 현재 내 마일리지 조회 (GET /api/users/me/mileage)
     * (기존 getUserInfo 대신 사용)
     */
    @GET("api/users/me/mileage")
    suspend fun getMyMileage(
        @Header("Authorization") token: String // 수동 헤더 전달
    ): CurrentMileageResponse // 👈 2단계에서 Dto.kt에 추가할 클래스

    /**
     * 2. 마일리지 내역(장부) 조회 (GET /api/users/me/mileage_ledger)
     * (이미 사용 중이시지만, 헤더 파라미터가 정확한지 확인)
     */
    @GET("api/users/me/mileage_ledger")
    suspend fun getMileageHistory(
        @Header("Authorization") token: String
    ): MileageHistoryResponse // 👈 Dto.kt에 이미 있는 클래스

    /**
     * 3. 마일리지 상점 조회 (GET /api/users/me/mileage_shop)
     * (기존 getExercises 대신 사용)
     */
    @GET("api/users/me/mileage_shop")
    suspend fun getMileageShop(
        @Header("Authorization") token: String
    ): MileageShopResponse // 👈 2단계에서 Dto.kt에서 수정할 클래스

    /**
     * 4. 마일리지 사용 (POST /api/users/me/mileage/spend)
     * (이미 사용 중이시지만, 헤더 파라미터가 정확한지 확인)
     */
    @POST("api/users/me/mileage/spend")
    suspend fun spendMileage(
        @Header("Authorization") token: String, // 수동 헤더 전달
        @Body request: MileagePurchaseRequest
    ): MileagePurchaseResponse // 👈 Dto.kt에 이미 있는 클래스

    // ▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲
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