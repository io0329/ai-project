package com.example.myapplication.network

import com.example.myapplication.data.*
import retrofit2.http.*

interface ApiService {
    // ==================== 인증 ====================

    @POST("api/auth/signup")
    suspend fun signup(@Body request: SignupRequest): ApiResponse<Unit>

    @POST("api/auth/signup/verify-email")
    suspend fun verifyEmail(
        @Body request: EmailVerificationRequest,
        @Query("login_id") loginId: String
    ): ApiResponse<Unit>

    @POST("api/auth/check-id")
    suspend fun checkId(@Body request: IdCheckRequest): ApiResponse<Unit>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginData>

    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String): ApiResponse<Unit>

    @POST("api/auth/password-reset/request")
    suspend fun requestPasswordReset(@Body request: PasswordResetRequest): ApiResponse<Unit>

    @POST("api/auth/password-reset/request/verify-email")
    suspend fun verifyPasswordResetEmail(
        @Body request: PasswordResetVerifyRequest,
        @Query("login_id") loginId: String,
        @Query("email") email: String
    ): ApiResponse<Unit>

    @POST("api/auth/password-reset/confirm")
    suspend fun confirmPasswordReset(
        @Query("login_id") loginId: String,
        @Query("email") email: String,
        @Body request: PasswordResetConfirmRequest
    ): ApiResponse<Unit>

    @POST("api/auth/find-id")
    suspend fun findId(@Body request: FindIdRequest): ApiResponse<Unit>

    @POST("api/auth/find-id/verify-email")
    suspend fun findIdVerify(
        @Body request: FindIdVerifyRequest,
        @Query("email") email: String
    ): FindIdVerifyResponse  // ✅ ApiResponse<FindIdResponse> → FindIdVerifyResponse

    // ==================== 회원 정보 ====================

    @GET("api/users/me")
    suspend fun getUserInfo(
        @Header("Authorization") token: String
    ): UserInfoApiResponse

    @PUT("api/users/me")
    suspend fun updateUserInfo(
        @Header("Authorization") token: String,
        @Body request: UpdateUserInfoRequestDto
    ): UpdateUserInfoApiResponse

    @PUT("api/users/me/password")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Body request: Map<String, String>
    ): ApiResponse<Unit>

    @DELETE("api/users/me")
    suspend fun deleteAccount(
        @Header("Authorization") token: String
    ): ApiResponse<Unit>

    // ==================== 운동 ====================

    @GET("api/users/me/exercises")
    suspend fun getExercises(
        @Header("Authorization") token: String,
        @Query("page") page: Int? = null
    ): ExerciseListResponse

    @POST("api/users/me/records")
    suspend fun createRecord(
        @Header("Authorization") token: String,
        @Body request: RecordCreateRequest
    ): ApiResponse<Unit>

    // ==================== 마일리지 ====================

    @GET("api/users/me/mileage")
    suspend fun getMyMileage(
        @Header("Authorization") token: String
    ): CurrentMileageResponse

    @GET("api/users/me/mileage_ledger")
    suspend fun getMileageHistory(
        @Header("Authorization") token: String
    ): MileageHistoryResponse

    @GET("api/users/me/mileage_shop")
    suspend fun getMileageShop(
        @Header("Authorization") token: String
    ): MileageShopResponse

    @POST("api/users/me/mileage/spend")
    suspend fun spendMileage(
        @Header("Authorization") token: String,
        @Body request: MileageSpendRequest
    ): MileageSpendResponse

    // ==================== 퀘스트/챌린지 ====================

    @GET("api/users/me/challenges")
    suspend fun getChallenges(
        @Header("Authorization") token: String
    ): ChallengesResponse

    // ==================== 문의사항 ====================

    @POST("api/users/me/inquiries")
    suspend fun createInquiry(
        @Header("Authorization") token: String,
        @Body request: CreateInquiryRequestDto
    ): CreateInquiryResponse

    @GET("api/users/me/inquiries")
    suspend fun getInquiries(
        @Header("Authorization") token: String
    ): InquiriesResponse


    // ==================== 운동 기록 ====================

    /**
     * GET /api/users/me/records
     * 운동 기록 목록 조회 (RecordViewModel에서 사용)
     */
    @GET("api/users/me/records")
    suspend fun getExerciseRecords(
        @Header("Authorization") token: String,
        @Query("page") page: Int?,
        @Query("exercise_id") exerciseId: Long?
    ): ApiResponse<ExerciseRecordsResponse> // 1번에서 추가한 DTO 사용

    /**
     * POST /api/users/me/records
     * 운동 기록 저장
     */
    @POST("api/users/me/records")
    suspend fun saveExerciseRecord(
        @Header("Authorization") token: String,
        @Body request: CreateRecordRequest // 1번에서 추가한 DTO 사용
    ): CreateRecordResponse // 1번에서 추가한 커스텀 DTO 사용

    @GET("api/users/me/stats")
    suspend fun getStatistics(
        @Header("Authorization") token: String,
        @Query("period") period: String,  // "weekly" or "monthly"
        @Query("exercise_id") exerciseId: Int?,
        @Query("type") type: String?  // "accuracy", "count", "duration"
    ): StatisticsResponse
    }

