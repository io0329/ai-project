package com.example.myapplication.data
import com.google.gson.annotations.SerializedName

// ==================== 인증 (Auth) ====================

data class SignupRequest(
    val login_id: String,
    val password: String,
    val nickname: String,
    val email: String,
    val birth_date: String,
    val sex: Int
)

data class LoginData(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("user_info")
    val userInfo: LoginUserInfo? = null
)

data class LoginUserInfo(
    @SerializedName("id")
    val id: Long,
    @SerializedName("login_id")
    val loginId: String,
    @SerializedName("nickname")
    val nickname: String
)

data class EmailVerificationRequest(
    val code: Int
)

data class IdCheckRequest(
    val login_id: String
)

data class LoginRequest(
    val login_id: String,
    val password: String
)

data class PasswordResetRequest(
    val login_id: String,
    val email: String
)

data class PasswordResetVerifyRequest(
    val code: Int
)

data class PasswordResetConfirmRequest(
    val newPassword: String,
    val confirmPassword: String
)

data class FindIdRequest(
    val email: String
)

data class FindIdVerifyRequest(
    val code: Int
)

data class FindIdResponse(
    @SerializedName("login_id")
    val loginId: String
)

// ==================== 공통 (Common) ====================

data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: T?
)

// ==================== 회원 정보 ====================

// GET /api/users/me 응답
data class UserInfoApiResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("user_info")  // ✅ JSON의 user_info
    val userInfo: UserInfo?  // ✅ Kotlin 변수명
)

data class UserInfo(
    @SerializedName("id")
    val id: Long,
    @SerializedName("login_id")
    val loginId: String,
    @SerializedName("nickname")
    val nickname: String,
    @SerializedName("birth_date")
    val birthDate: String,
    @SerializedName("email")
    val email: String?,
    @SerializedName("sex")
    val sex: Int,
    @SerializedName("balance_mileage")
    val balanceMileage: Int,
    @SerializedName("created_at")
    val createdAt: String
)

// PUT /api/users/me 요청
data class UpdateUserInfoRequestDto(
    @SerializedName("nickname")
    val nickname: String? = null,
    @SerializedName("birth_date")
    val birthDate: String? = null,
    @SerializedName("sex")
    val sex: Int? = null
)

// PUT /api/users/me 응답 (updated_user_info 래핑)
data class UpdateUserInfoApiResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("updated_user_info")
    val updatedUserInfo: UpdatedUserInfo?
)

data class UpdatedUserInfo(
    @SerializedName("id")
    val id: Long,
    @SerializedName("login_id")
    val loginId: String,
    @SerializedName("nickname")
    val nickname: String,
    @SerializedName("birth_date")
    val birthDate: String,
    @SerializedName("sex")
    val sex: Int,
    @SerializedName("balance_mileage")
    val balanceMileage: Int
)

// ==================== 운동 (Exercise) ====================

// GET /api/users/me/exercises 응답
data class ExerciseListResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("exercises")  // ✅ data 래퍼 없이 직접 exercises
    val exercises: List<ExerciseData>
)



data class ExerciseData(
    @SerializedName("user_exercise_id")  // ✅ 실제 API는 user_exercise_id를 사용
    val exerciseId: Int,
    @SerializedName("category")
    val category: String,
    @SerializedName("exercise")
    val name: String,
    @SerializedName("is_unlocked")
    val isUnlocked: Boolean
) {
    val isLocked: Boolean
        get() = !isUnlocked

    val exercise: String
        get() = name

    val userExerciseId: Int
        get() = exerciseId

    // priceMileage는 is_unlocked로 대체 (해금된 운동은 가격이 0)
    val priceMileage: Int
        get() = if (isUnlocked) 0 else 100
}

// ==================== 마일리지 ====================

// GET /api/users/me/mileage 응답
data class CurrentMileageResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: CurrentMileageData?
)

data class CurrentMileageData(
    @SerializedName("balance_mileage")
    val balanceMileage: Int
)

// GET /api/users/me/mileage_ledger 응답
data class MileageHistoryResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: MileageHistoryData?
)

data class MileageHistoryData(
    @SerializedName("mileage_history")
    val mileageHistory: List<MileageHistoryItem>
)

data class MileageHistoryItem(
    @SerializedName("type")
    val type: String,
    @SerializedName("amount")
    val amount: Int,
    @SerializedName("reason")
    val reason: String,
    @SerializedName("date")
    val date: String
)

// GET /api/users/me/mileage_shop 응답
data class MileageShopResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: MileageShopData?
)

data class MileageShopData(
    @SerializedName("mileage_shop")
    val mileageShop: List<MileageShopItem>
)


    data class MileageShopItem(
@SerializedName("exercise_id")
val exerciseId: Int,
@SerializedName("user_exercise_id")  // ✅ 추가
val userExerciseId: Int,
@SerializedName("category")
val category: String,
@SerializedName("exercise")
val exercise: String,
@SerializedName("amount")
val amount: Int

)

// POST /api/users/me/mileage/spend 요청
data class MileageSpendRequest(
    @SerializedName("user_exercise_id")
    val userExerciseId: Int
)

// POST /api/users/me/mileage/spend 응답
data class MileageSpendResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: MileageSpendData?
)

data class MileageSpendData(
    @SerializedName("new_balance_mileage")
    val newBalanceMileage: Int
)

// ==================== 퀘스트/챌린지 ====================

// GET /api/users/me/challenges 응답
data class ChallengesResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("challenges")
    val challenges: List<Challenge>
)

data class Challenge(
    @SerializedName("quest_title")
    val questTitle: String,
    @SerializedName("quest_type")
    val questType: String,
    @SerializedName("target_value")
    val targetValue: Int,
    @SerializedName("current_value")
    val currentValue: Int,
    @SerializedName("reward_mileage")
    val rewardMileage: Int,
    @SerializedName("status")
    val status: String  // COMPLETED, IN_PROGRESS
) {
    // ✅ 완료 여부 계산 프로퍼티
    val isCompleted: Boolean
        get() = status == "COMPLETED"
}



// ==================== 문의사항 ====================

// GET /api/users/me/inquiries 응답
data class InquiriesResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: InquiriesData?
)

data class InquiriesData(
    @SerializedName("inquiries")
    val inquiries: List<InquiryItem>
)

data class InquiryItem(
    @SerializedName("inquiry_id")
    val inquiryId: Long,
    @SerializedName("category")
    val category: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("created_at")
    val createdAt: String
)

// POST /api/users/me/inquiries 요청
data class CreateInquiryRequestDto(
    @SerializedName("category")
    val category: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("content")
    val content: String
)

// POST /api/users/me/inquiries 응답
data class CreateInquiryResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: CreateInquiryData?
)

data class CreateInquiryData(
    @SerializedName("inquiry_id")
    val inquiryId: Long
)

// ==================== UI용 모델 ====================

data class ExerciseRecord(
    val posture: String,
    val name: String,
    val count: Int,
    val time: String,
    val accuracy: Int,
    val datetime: String,
    val hasVideo: Boolean = false
)


data class RecordCreateRequest(
    val user_exercise_id: Long,      // 예: 92
    val started_at: String,          // "yyyy-MM-dd HH:mm:ss"
    val total_duration_sec: Long,    // 예: 290
    val total_count: Int,            // 예: 20
    val avg_accuracy: Double,        // 예: 85.5 (퍼센트)
    val save_path: String?           // 예: ".../videos/1.mp4"
)