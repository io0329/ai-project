package com.example.myapplication.data
import com.google.gson.annotations.SerializedName
// --- 인증 (Auth) ---

data class SignupRequest(
    val login_id: String,
    val password: String,
    val nickname: String,
    val email: String,
    val birth_date: String,
    val sex: Int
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

// --- 공통 (Common) ---

data class ApiResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: Map<String, Any>? = null,
    val login_id: String? = null
)

// --- 운동 (Exercise) ---

data class ExerciseData(
    val exercise_id: Int,
    val name: String,
    val category: String,
    val is_locked: Boolean,
    val unlock_cost: Int?
)

data class ExerciseListResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val exercises: List<ExerciseData>
)

// --- 마일리지 (Mileage) ---

// 마일리지 구매 요청 (운동 구매)
data class MileagePurchaseRequest(
    val user_exercise_id: Int
)

// 마일리지 구매 응답
data class MileagePurchaseData(
    val new_balance_mileage: Int
)

data class MileagePurchaseResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: MileagePurchaseData
)

// 마일리지 상점 응답
data class MileageShopItem(
    // 이 필드는 서버 JSON에 없으므로 *반드시* Nullable로 받아야 합니다.
    @SerializedName("exercise_id")
    val exercise_id: Int? = null,

    @SerializedName("category")
    val category: String? = null, // 다른 필드도 안전하게 Nullable로 변경

    // JSON의 "exercise" 필드를 "name" 변수에 매핑
    @SerializedName("exercise")
    val name: String? = null,

    // JSON의 "amount" 필드를 "cost" 변수에 매핑
    @SerializedName("amount")
    val cost: Int? = null
)

data class MileageShopData(
    val mileage_shop: List<MileageShopItem>
)

data class MileageShopResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: MileageShopData
)

// 마일리지 내역 응답
data class MileageHistoryItem(
    val type: String,
    val amount: Int,
    val reason: String,
    val date: String
)

data class MileageHistoryData(
    val mileage_history: List<MileageHistoryItem>
)

data class MileageHistoryResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: MileageHistoryData
)

/**
 * 4. 마일리지 사용 (POST) 요청 시 Body에 담을 데이터 클래스
 * (curl -d '{"user_exercise_id": 5}')
 */
data class MileageSpendRequest(
    val user_exercise_id: Int
)


data class CurrentMileageResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: CurrentMileageData?
)

data class CurrentMileageData(
    val mileage: Int
)

// --- 사용자 정보 (User Info) ---

data class UserInfoData(
    val nickname: String,
    val mileage: Int,
    val email: String? = null,
    val birth_date: String? = null
)

data class UserInfoResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: UserInfoData
)

// --- 퀘스트 (Quest) ---

data class DailyQuest(
    val quest_id: Int,
    val title: String,
    val description: String,
    val reward: Int,
    val is_completed: Boolean,
    val progress: Int,
    val required: Int
)

data class DailyQuestsData(
    val quests: List<DailyQuest>,
    val total_earned_today: Int
)

data class DailyQuestsResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: DailyQuestsData
)

// 퀘스트 완료 요청
data class CompleteQuestRequest(
    val quest_id: Int
)

data class CompleteQuestData(
    val new_balance_mileage: Int,
    val earned_mileage: Int
)

data class CompleteQuestResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: CompleteQuestData
)

// --- UI용 모델 (Record Tab) ---

data class ExerciseRecord(
    val posture: String,
    val name: String,
    val count: Int,
    val time: String,
    val accuracy: Int,
    val datetime: String,
    val hasVideo: Boolean = false
)

// [제거됨] data class Quest(...)
// [제거됨] data class ExerciseItem(...)
// [제거됨] data class MileageHistory(...)