package com.example.myapplication.data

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
        val newPassword: String,      // 필드명 변경!
        val confirmPassword: String   // 필드명 변경!
    )

    data class FindIdRequest(
        val email: String
    )

    data class FindIdVerifyRequest(
        val code: Int
    )

    data class ApiResponse(
        val success: Boolean,
        val result_code: Int,
        val message: String,
        val data: Map<String, Any>? = null,
        val login_id: String? = null
    )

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

    // 마일리지 구매 요청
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
        val category: String,
        val exercise: String,
        val amount: Int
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

    // 사용자 정보 응답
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

    data class Quest(
        val title: String,
        val reward: Int,
        val completed: Boolean
    )
    data class ExerciseItem(
        val name: String,
        val locked: Boolean,
        val cost: Int
    )
    data class MileageHistory(
        val date: String,
        val amount: Int,
        val type: String,
        val description: String)

    data class ExerciseRecord(
        val posture: String,
        val name: String,
        val count: Int,
        val time: String,
        val accuracy: Int,
        val datetime: String,
        val hasVideo: Boolean = false
    )
