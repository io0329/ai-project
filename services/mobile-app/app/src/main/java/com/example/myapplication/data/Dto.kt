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

// ✅ 아이디 찾기 전용 응답 (data 래퍼 없음)
data class FindIdVerifyResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("login_id")  // ✅ 최상위에 있음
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
    // 1. "유저 해금 ID" (예: 89, 95, 또는 null)
    //    이전 로그에서 null이 오는 것을 확인했으므로 Nullable(Int?)로 변경
    @SerializedName("user_exercise_id")
    val userExerciseId: Int?,

    // 2. "마스터 운동 ID" (예: 50, 52, 15)
    //    이것이 RecordScreen에서 필터링을 위해 'exerciseId'로 사용해야 하는 값입니다.
    //    서버에서 이 필드를 추가했으므로 매핑합니다.
    @SerializedName("exercise_id")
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

    // (이전에 충돌을 일으켰던 중복 getter는 제거되었습니다.)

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

// Dto.kt 파일에 이 부분을 추가하세요.

// ==================== 운동 기록 (Records) ====================

// GET /api/users/me/records 응답 (데이터 래퍼)
data class ExerciseRecordsResponse(
    @SerializedName("total_pages")
    val totalPages: Int,
    @SerializedName("records")
    val records: List<ExerciseRecordItem>
)

// GET /api/users/me/records 응답 (개별 아이템)
data class ExerciseRecordItem(
    @SerializedName("record_id")
    val recordId: Long,
    @SerializedName("exercise_name")
    val exerciseName: String,
    @SerializedName("exercise_category")
    val exerciseCategory: String,
    @SerializedName("started_at")
    val startedAt: String,
    @SerializedName("total_duration_sec")
    val totalDurationSec: Int,
    @SerializedName("total_count")
    val totalCount: Int,
    @SerializedName("avg_accuracy")
    val avgAccuracy: Double,
    @SerializedName("video_path") // RecordViewModel에서 hasVideo 추론을 위해 필요
    val videoPath: String?
)

// POST /api/users/me/records 요청
// (이전 curl 명령어에서 사용한 JSON 본문)
data class CreateRecordRequest(
    @SerializedName("user_exercise_id")
    val userExerciseId: Long,
    @SerializedName("started_at")
    val startedAt: String,
    @SerializedName("total_duration_sec")
    val totalDurationSec: Int,
    @SerializedName("total_count")
    val totalCount: Int,
    @SerializedName("avg_accuracy")
    val avgAccuracy: Double,
    @SerializedName("save_path")
    val savePath: String
)

// POST /api/users/me/records 응답
// (RecordController.java에서 정의한 RecordResponseDto)
data class CreateRecordResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: CreateRecordData?
)

data class CreateRecordData(
    @SerializedName("record_id")
    val recordId: Long // 저장된 기록의 ID
)
// ==================== 통계 (Statistics) ====================

// ==================== 통계 (Statistics) ====================

data class StatisticsResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("result_code")
    val resultCode: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("period")
    val period: String,
    @SerializedName("stats_data")
    val statsData: List<StatsDataItem>
)

data class StatsDataItem(
    @SerializedName("date")
    val date: String,

    @SerializedName("avg_accuracy")
    val avgAccuracy: Float? = null,

    @SerializedName("total_count")
    val totalCount: Int? = null,

    @SerializedName("total_duration_sec")
    val totalDurationSec: Int? = null
)