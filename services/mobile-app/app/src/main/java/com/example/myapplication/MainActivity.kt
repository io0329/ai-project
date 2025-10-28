package com.example.myapplication

import android.util.Log
import androidx.compose.ui.tooling.preview.Preview
import android.os.Bundle
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.items
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import okhttp3.OkHttpClient
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

// 색상 테마
val PrimaryBlue = Color(0xFF2196F3)
val PrimaryPurple = Color(0xFF9C27B0)
val AccentOrange = Color(0xFFFF6B35)
val AccentGreen = Color(0xFF4CAF50)
val AccentYellow = Color(0xFFFFB300)
val DarkBackground = Color(0xFF1A1A2E)
val CardBackground = Color(0xFF16213E)
val LightGray = Color(0xFFF5F5F5)
val MediumGray = Color(0xFFE0E0E0)

// API 데이터 클래스들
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



// Retrofit API 인터페이스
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

// Retrofit 클라이언트
object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:8080/"  // ✅ 슬래시 추가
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
            ExerciseData(2, "Y - Exercise", "엎드린 자세", true, 100),
            ExerciseData(3, "니푸쉬업", "엎드린 자세", true, 150),
            ExerciseData(4, "굿모닝", "선 자세", false, null),
            ExerciseData(5, "푸시업", "엎드린 자세", false, null),
            ExerciseData(6, "힙쓰러스트", "누운 자세", true, 200),
            ExerciseData(7, "시저크로스", "누운 자세", false, null),
            ExerciseData(8, "바이시클 크런치", "누운 자세", false, null),
            ExerciseData(9, "크런치", "누운 자세", false, null),
            ExerciseData(10, "크로스 런지", "선 자세", true, 180),
            ExerciseData(11, "사이드 런지", "선 자세", false, null),
            ExerciseData(12, "스텝 백워드 다이나믹 런지", "선 자세", true, 220),
            ExerciseData(13, "스텝 포워드 다이나믹 런지", "선 자세", true, 220),
            ExerciseData(14, "스탠딩 사이드 크런치", "선 자세", false, null),
            ExerciseData(15, "라잉 레그 레이즈", "누운 자세", true, 190)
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
                    MileageShopItem("서서", "스쿼트", 100),
                    MileageShopItem("서서", "스탠딩 니업", 400)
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

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FitnessApp()
            }
        }
    }
}

data class Quest(val title: String, val reward: Int, val completed: Boolean)
data class ExerciseItem(val name: String, val locked: Boolean, val cost: Int)
data class MileageHistory(val date: String, val amount: Int, val type: String, val description: String)

@Composable
fun FitnessApp() {
    var currentScreen by remember { mutableStateOf("start") }
    var selectedTab by remember { mutableStateOf(0) }
    var selectedExercise by remember { mutableStateOf("") }

    when (currentScreen) {
        "start" -> StartScreen(
            onLogin = { currentScreen = "home" },
            onSignup = { currentScreen = "signup" },
            onFindId = { currentScreen = "findId" },
            onChangePassword = { currentScreen = "changePassword" }
        )
        "signup" -> SignupScreen(onBack = { currentScreen = "start" })
        "findId" -> FindIdScreen(onBack = { currentScreen = "start" })
        "changePassword" -> ChangePasswordScreen(onBack = { currentScreen = "start" })
        "home" -> HomeScreen(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            onExerciseClick = { exercise ->
                selectedExercise = exercise
                currentScreen = "exerciseDetail"
            },
            onLogout = { currentScreen = "start" }
        )
        "exerciseDetail" -> ExerciseDetailScreen(
            exerciseName = selectedExercise,
            onBack = { currentScreen = "home" },
            onModeSelected = { mode ->
                currentScreen = "exercise_$mode"
            }
        )
        "exercise_교정" -> ExerciseCorrectionMode(
            exerciseName = selectedExercise,
            onBack = { currentScreen = "exerciseDetail" }
        )
        "exercise_기록" -> ExerciseRecordMode(
            exerciseName = selectedExercise,
            onBack = { currentScreen = "exerciseDetail" }
        )
        "exercise_경쟁" -> ExerciseCompetitionMode(
            exerciseName = selectedExercise,
            onBack = { currentScreen = "exerciseDetail" }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartScreen(
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    onFindId: () -> Unit,
    onChangePassword: () -> Unit
) {
    var id by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showLoginDialog by remember { mutableStateOf(false) }
    var showLoginFailDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PrimaryBlue, PrimaryPurple)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "PerfectFit",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 48.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.9f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = id,
                        onValueChange = { id = it },
                        label = { Text("아이디") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = MediumGray
                        ),
                        enabled = !isLoading
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("비밀번호") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = MediumGray
                        ),
                        enabled = !isLoading
                    )

                    Button(
                        onClick = {
                            if (id.isNotEmpty() && password.isNotEmpty()) {
                                isLoading = true
                                scope.launch {
                                    try {
                                        val response = if (RetrofitClient.USE_MOCK_MODE) {
                                            kotlinx.coroutines.delay(1000)
                                            val mockResponse = RetrofitClient.createMockResponse(
                                                success = true,
                                                message = "로그인 성공"
                                            )
                                            RetrofitClient.accessToken = mockResponse.data?.get("access_token") as? String
                                            mockResponse
                                        } else {
                                            val response = RetrofitClient.apiService.login(
                                                LoginRequest(id, password)
                                            )
                                            if (response.success) {
                                                val token = response.data?.get("access_token") as? String
                                                RetrofitClient.accessToken = token
                                                Log.d("Login", "Login success!")
                                                Log.d("Login", "Token received: $token")  // 🔴 추가!
                                                Log.d("Login", "Token saved: ${RetrofitClient.accessToken}")  // 🔴 추가!
                                            }
                                            response
                                        }

                                        isLoading = false
                                        if (response.success) {
                                            showLoginDialog = true
                                        } else {
                                            errorMessage = response.message
                                            showLoginFailDialog = true
                                        }
                                    } catch (e: Exception) {
                                        isLoading = false
                                        errorMessage = "서버 연결에 실패했습니다: ${e.message}"
                                        showLoginFailDialog = true
                                    }
                                }
                            } else {
                                errorMessage = "아이디와 비밀번호를 입력해주세요."
                                showLoginFailDialog = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange
                        ),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                        } else {
                            Text("로그인", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onSignup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen
                        ),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        Text("회원가입", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(onClick = onFindId, enabled = !isLoading) {
                    Text("아이디 찾기", color = Color.White, fontSize = 14.sp)
                }
                Text("|", color = Color.White)
                TextButton(onClick = onChangePassword, enabled = !isLoading) {
                    Text("비밀번호 변경", color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }

    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            title = { Text("로그인 성공") },
            text = { Text("로그인에 성공했습니다.") },
            confirmButton = {
                TextButton(onClick = {
                    showLoginDialog = false
                    onLogin()
                }) {
                    Text("확인")
                }
            }
        )
    }

    if (showLoginFailDialog) {
        AlertDialog(
            onDismissRequest = { showLoginFailDialog = false },
            title = { Text("로그인 실패") },
            text = { Text(errorMessage.ifEmpty { "아이디 또는 비밀번호를 확인해주세요." }) },
            confirmButton = {
                TextButton(onClick = {
                    showLoginFailDialog = false
                }) {
                    Text("확인")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(onBack: () -> Unit) {
    var showSuccessDialog by remember { mutableStateOf(false) }
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var birthdate by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf(-1) } // -1: 미선택, 0: 남성, 1: 여성
    var email by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var isIdChecked by remember { mutableStateOf(false) }
    var isEmailVerified by remember { mutableStateOf(false) }
    var showCodeInput by remember { mutableStateOf(false) }
    var sentCode by remember { mutableStateOf(0) }
    var remainingTime by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showIdCheckSuccessDialog by remember { mutableStateOf(false) }
    var showEmailSentDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // 날짜 선택을 위한 상태
    var selectedYear by remember { mutableStateOf(2000) }
    var selectedMonth by remember { mutableStateOf(1) }
    var selectedDay by remember { mutableStateOf(1) }

    LaunchedEffect(remainingTime) {
        if (remainingTime > 0) {
            kotlinx.coroutines.delay(1000L)
            remainingTime--
        } else if (showCodeInput && !isEmailVerified) {
            sentCode = 0
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("회원가입") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 아이디 입력 및 중복 확인
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = userId,
                        onValueChange = {
                            userId = it
                            isIdChecked = false
                        },
                        label = { Text("아이디") },
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    )
                    Button(
                        onClick = {
                            if (userId.isEmpty()) {
                                errorMessage = "아이디를 입력해주세요."
                                showErrorDialog = true
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    val response = if (RetrofitClient.USE_MOCK_MODE) {
                                        kotlinx.coroutines.delay(1000)
                                        RetrofitClient.createMockResponse(
                                            success = true,
                                            message = "사용 가능한 아이디입니다."
                                        )
                                    } else {
                                        RetrofitClient.apiService.checkId(IdCheckRequest(userId))
                                    }

                                    isLoading = false
                                    if (response.success) {
                                        isIdChecked = true
                                        showIdCheckSuccessDialog = true
                                    } else {
                                        errorMessage = response.message
                                        showErrorDialog = true
                                    }
                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "아이디 중복 확인에 실패했습니다: ${e.message}"
                                    showErrorDialog = true
                                }
                            }
                        },
                        modifier = Modifier
                            .height(56.dp)
                            .align(Alignment.Bottom),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isIdChecked) AccentGreen else PrimaryBlue
                        ),
                        enabled = !isLoading && userId.isNotEmpty()
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(if (isIdChecked) "확인완료" else "중복체크")
                        }
                    }
                }
            }

            // 비밀번호 입력
            item {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("비밀번호") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    supportingText = {
                        Text("6자 이상 입력해주세요", fontSize = 12.sp, color = Color.Gray)
                    }
                )
            }

            // 생년월일 선택 (달력)
            item {
                OutlinedTextField(
                    value = birthdate,
                    onValueChange = { },
                    label = { Text("생년월일") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true },
                    enabled = false,
                    readOnly = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledBorderColor = MediumGray,
                        disabledLabelColor = Color.Gray
                    ),
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Text("📅", fontSize = 20.sp)
                        }
                    },
                    placeholder = { Text("날짜를 선택해주세요") }
                )
            }

            // 별명 입력
            item {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("별명") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }

            // 성별 선택 (버튼)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "성별",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { gender = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (gender == 0) PrimaryBlue else Color.LightGray
                            ),
                            enabled = !isLoading
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("👨", fontSize = 24.sp)
                                Text(
                                    "남성",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (gender == 0) Color.White else Color.Gray
                                )
                            }
                        }

                        Button(
                            onClick = { gender = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (gender == 1) PrimaryPurple else Color.LightGray
                            ),
                            enabled = !isLoading
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("👩", fontSize = 24.sp)
                                Text(
                                    "여성",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (gender == 1) Color.White else Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            // 이메일 입력 및 인증
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            isEmailVerified = false
                            showCodeInput = false
                            remainingTime = 0
                        },
                        label = { Text("이메일") },
                        modifier = Modifier.weight(1f),
                        enabled = !isEmailVerified && !isLoading,
                        placeholder = { Text("example@email.com") }
                    )
                    Button(
                        onClick = {
                            if (!isIdChecked) {
                                errorMessage = "먼저 아이디 중복체크를 해주세요."
                                showErrorDialog = true
                                return@Button
                            }
                            if (email.isEmpty() || userId.isEmpty() || password.isEmpty() ||
                                nickname.isEmpty() || birthdate.isEmpty() || gender == -1) {
                                errorMessage = "모든 필드를 입력해주세요."
                                showErrorDialog = true
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    val response = if (RetrofitClient.USE_MOCK_MODE) {
                                        kotlinx.coroutines.delay(1000)
                                        sentCode = 123456
                                        RetrofitClient.createMockResponse(
                                            success = true,
                                            message = "회원가입 요청이 완료되었습니다. 이메일을 확인하여 인증코드를 입력해주세요"
                                        )
                                    } else {
                                        RetrofitClient.apiService.signup(
                                            SignupRequest(
                                                login_id = userId,
                                                password = password,
                                                nickname = nickname,
                                                email = email,
                                                birth_date = birthdate,
                                                sex = gender
                                            )
                                        )
                                    }

                                    isLoading = false
                                    if (response.success) {
                                        showCodeInput = true
                                        remainingTime = 180
                                        showEmailSentDialog = true
                                    } else {
                                        errorMessage = response.message
                                        showErrorDialog = true
                                    }
                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "회원가입 요청에 실패했습니다: ${e.message}"
                                    showErrorDialog = true
                                }
                            }
                        },
                        modifier = Modifier
                            .height(56.dp)
                            .align(Alignment.Bottom),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEmailVerified) AccentGreen else PrimaryBlue
                        ),
                        enabled = !isEmailVerified && email.isNotEmpty() && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(if (isEmailVerified) "인증완료" else "코드전송")
                        }
                    }
                }
            }

            // 인증코드 입력
            if (showCodeInput && !isEmailVerified) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = verificationCode,
                            onValueChange = { verificationCode = it },
                            label = { Text("인증코드") },
                            modifier = Modifier.weight(1f),
                            trailingIcon = {
                                if (remainingTime > 0) {
                                    Text(
                                        "${remainingTime / 60}:${String.format("%02d", remainingTime % 60)}",
                                        color = if (remainingTime <= 30) Color.Red else AccentOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text("만료", color = Color.Red, fontWeight = FontWeight.Bold)
                                }
                            },
                            enabled = !isLoading,
                            placeholder = { Text("6자리 숫자") }
                        )
                        Button(
                            onClick = {
                                if (verificationCode.isEmpty()) {
                                    errorMessage = "인증코드를 입력해주세요."
                                    showErrorDialog = true
                                    return@Button
                                }
                                val codeInt = verificationCode.toIntOrNull()
                                if (codeInt == null) {
                                    errorMessage = "인증코드는 숫자만 입력 가능합니다."
                                    showErrorDialog = true
                                    return@Button
                                }
                                isLoading = true
                                scope.launch {
                                    try {
                                        val response = if (RetrofitClient.USE_MOCK_MODE) {
                                            kotlinx.coroutines.delay(800)
                                            if (codeInt == sentCode) {
                                                RetrofitClient.createMockResponse(
                                                    success = true,
                                                    message = "이메일 인증이 완료되었습니다."
                                                )
                                            } else {
                                                RetrofitClient.createMockResponse(
                                                    success = false,
                                                    message = "인증코드가 일치하지 않습니다."
                                                )
                                            }
                                        } else {
                                            RetrofitClient.apiService.verifyEmail(
                                                EmailVerificationRequest(codeInt),
                                                userId
                                            )
                                        }

                                        isLoading = false
                                        if (response.success && remainingTime > 0) {
                                            isEmailVerified = true
                                            remainingTime = 0
                                            showSuccessDialog = true
                                        } else {
                                            errorMessage = response.message
                                            showErrorDialog = true
                                        }
                                    } catch (e: Exception) {
                                        isLoading = false
                                        errorMessage = "인증 코드 확인에 실패했습니다: ${e.message}"
                                        showErrorDialog = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .height(56.dp)
                                .align(Alignment.Bottom),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentGreen
                            ),
                            enabled = remainingTime > 0 && !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("확인")
                            }
                        }
                    }
                }
            }

            // 이메일 인증 완료 표시
            if (isEmailVerified) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "✓ 이메일 인증이 완료되었습니다.",
                            fontSize = 14.sp,
                            color = AccentGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 완료 버튼
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (isEmailVerified) {
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = isIdChecked && isEmailVerified && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("완료", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // 날짜 선택 다이얼로그
    if (showDatePicker) {
        DatePickerDialog(
            selectedYear = selectedYear,
            selectedMonth = selectedMonth,
            selectedDay = selectedDay,
            onDateSelected = { year, month, day ->
                selectedYear = year
                selectedMonth = month
                selectedDay = day
                birthdate = String.format("%04d-%02d-%02d", year, month, day)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    // 아이디 중복 확인 성공 다이얼로그
    if (showIdCheckSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showIdCheckSuccessDialog = false },
            title = { Text("아이디 중복 확인") },
            text = { Text("사용 가능한 아이디입니다.") },
            confirmButton = {
                TextButton(onClick = { showIdCheckSuccessDialog = false }) {
                    Text("확인")
                }
            }
        )
    }

    // 이메일 발송 다이얼로그
    if (showEmailSentDialog) {
        AlertDialog(
            onDismissRequest = { showEmailSentDialog = false },
            title = { Text("인증 코드 발송") },
            text = {
                Column {
                    Text("이메일로 인증 코드가 발송되었습니다.")
                    if (RetrofitClient.USE_MOCK_MODE) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "테스트 모드: 인증코드는 $sentCode 입니다",
                            color = AccentOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEmailSentDialog = false }) {
                    Text("확인")
                }
            }
        )
    }

    // 회원가입 완료 다이얼로그
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("회원가입 완료") },
            text = { Text("회원가입이 완료되었습니다.") },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onBack()
                }) {
                    Text("확인")
                }
            }
        )
    }

    // 오류 다이얼로그
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("오류") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("확인")
                }
            }
        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindIdScreen(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var showResultDialog by remember { mutableStateOf(false) }
    var isEmailVerified by remember { mutableStateOf(false) }
    var showCodeInput by remember { mutableStateOf(false) }
    var remainingTime by remember { mutableStateOf(0) }
    var foundId by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showEmailSentDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(remainingTime) {
        if (remainingTime > 0) {
            kotlinx.coroutines.delay(1000L)
            remainingTime--
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("아이디 찾기") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("가입시 등록한 이메일을 입력하세요", modifier = Modifier.padding(bottom = 24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        isEmailVerified = false
                        showCodeInput = false
                        remainingTime = 0
                    },
                    label = { Text("이메일") },
                    modifier = Modifier.weight(1f),
                    enabled = !isEmailVerified && !isLoading
                )
                Button(
                    onClick = {
                        if (email.isEmpty()) {
                            errorMessage = "이메일을 입력해주세요."
                            showErrorDialog = true
                            return@Button
                        }
                        isLoading = true
                        scope.launch {
                            try {
                                val response = if (RetrofitClient.USE_MOCK_MODE) {
                                    kotlinx.coroutines.delay(1000)
                                    RetrofitClient.createMockResponse(
                                        success = true,
                                        message = "인증 코드가 발송되었습니다."
                                    )
                                } else {
                                    RetrofitClient.apiService.findId(FindIdRequest(email))
                                }

                                isLoading = false
                                if (response.success) {
                                    showCodeInput = true
                                    remainingTime = 180
                                    showEmailSentDialog = true
                                } else {
                                    errorMessage = response.message
                                    showErrorDialog = true
                                }
                            } catch (e: retrofit2.HttpException) {
                                isLoading = false
                                errorMessage = when (e.code()) {
                                    400 -> "잘못된 요청입니다. 이메일을 확인해주세요."
                                    404 -> "해당 이메일로 가입된 계정이 없습니다."
                                    else -> "아이디 찾기에 실패했습니다 (${e.code()}): ${e.message()}"
                                }
                                showErrorDialog = true
                            } catch (e: Exception) {
                                isLoading = false
                                errorMessage = "서버 연결에 실패했습니다: ${e.message}"
                                showErrorDialog = true
                            }
                        }
                    },
                    modifier = Modifier.height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEmailVerified) AccentGreen else PrimaryBlue
                    ),
                    enabled = !isEmailVerified && email.isNotEmpty() && !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(if (isEmailVerified) "인증완료" else "코드전송")
                    }
                }
            }

            if (showCodeInput && !isEmailVerified) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = verificationCode,
                        onValueChange = { verificationCode = it },
                        label = { Text("인증코드") },
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            if (remainingTime > 0) {
                                Text(
                                    "${remainingTime / 60}:${String.format("%02d", remainingTime % 60)}",
                                    color = if (remainingTime <= 30) Color.Red else AccentOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text("만료", color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        },
                        enabled = !isLoading,
                        placeholder = { Text("6자리 숫자") }
                    )
                    Button(
                        onClick = {
                            if (verificationCode.isEmpty()) {
                                errorMessage = "인증코드를 입력해주세요."
                                showErrorDialog = true
                                return@Button
                            }
                            val codeInt = verificationCode.toIntOrNull()
                            if (codeInt == null) {
                                errorMessage = "인증코드는 숫자만 입력 가능합니다."
                                showErrorDialog = true
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    val response = if (RetrofitClient.USE_MOCK_MODE) {
                                        kotlinx.coroutines.delay(800)
                                        RetrofitClient.createMockResponse(
                                            success = true,
                                            message = "아이디 확인 성공",
                                            loginId = "user123"
                                        )
                                    } else {
                                        RetrofitClient.apiService.findIdVerify(
                                            FindIdVerifyRequest(codeInt),
                                            email
                                        )
                                    }

                                    isLoading = false
                                    if (response.success && remainingTime > 0) {
                                        isEmailVerified = true
                                        remainingTime = 0
                                        // login_id가 최상위에 있거나 data 안에 있을 수 있음
                                        foundId = response.login_id
                                            ?: response.data?.get("login_id") as? String
                                                    ?: ""

                                        if (foundId.isEmpty()) {
                                            errorMessage = "아이디를 찾을 수 없습니다. 서버 응답을 확인해주세요."
                                            showErrorDialog = true
                                        } else {
                                            showResultDialog = true
                                        }
                                    } else {
                                        errorMessage = if (remainingTime <= 0) {
                                            "인증 시간이 만료되었습니다."
                                        } else {
                                            response.message
                                        }
                                        showErrorDialog = true
                                    }
                                } catch (e: retrofit2.HttpException) {
                                    isLoading = false
                                    errorMessage = when (e.code()) {
                                        400 -> "잘못된 인증 코드입니다."
                                        401 -> "인증 코드가 일치하지 않습니다."
                                        404 -> "해당 이메일로 가입된 계정이 없습니다."
                                        else -> "인증 코드 확인에 실패했습니다 (${e.code()}): ${e.message()}"
                                    }
                                    showErrorDialog = true
                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "인증 코드 확인에 실패했습니다: ${e.message}"
                                    showErrorDialog = true
                                }
                            }
                        },
                        modifier = Modifier.height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen
                        ),
                        enabled = remainingTime > 0 && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("확인")
                        }
                    }
                }
            }

            if (isEmailVerified) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "✓ 이메일 인증이 완료되었습니다.",
                        fontSize = 14.sp,
                        color = AccentGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showEmailSentDialog) {
        AlertDialog(
            onDismissRequest = { showEmailSentDialog = false },
            title = { Text("인증 코드 발송") },
            text = { Text("이메일로 인증 코드가 발송되었습니다.") },
            confirmButton = {
                TextButton(onClick = { showEmailSentDialog = false }) {
                    Text("확인")
                }
            }
        )
    }

    if (showResultDialog) {
        AlertDialog(
            onDismissRequest = { showResultDialog = false },
            title = { Text("아이디 찾기") },
            text = { Text("일치하는 계정을 찾았습니다.\n회원님의 아이디는 $foundId 입니다.") },
            confirmButton = {
                TextButton(onClick = {
                    showResultDialog = false
                    onBack()
                }) {
                    Text("확인")
                }
            }
        )
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("오류") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("확인")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(onBack: () -> Unit) {
    var loginId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var verifiedCode by remember { mutableStateOf<Int?>(null) }  // 인증 완료된 코드 저장
    var resetToken by remember { mutableStateOf<String?>(null) }  // 비밀번호 재설정 토큰
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var isEmailVerified by remember { mutableStateOf(false) }
    var showCodeInput by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf("") }
    var remainingTime by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showEmailSentDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(remainingTime) {
        if (remainingTime > 0) {
            kotlinx.coroutines.delay(1000L)
            remainingTime--
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("비밀번호 변경") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("아이디와 이메일을 입력하세요", modifier = Modifier.padding(bottom = 24.dp))

            OutlinedTextField(
                value = loginId,
                onValueChange = { loginId = it },
                label = { Text("아이디") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !isEmailVerified && !isLoading
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        isEmailVerified = false
                        showCodeInput = false
                        remainingTime = 0
                    },
                    label = { Text("이메일") },
                    modifier = Modifier.weight(1f),
                    enabled = !isEmailVerified && !isLoading
                )
                Button(
                    onClick = {
                        if (loginId.isEmpty() || email.isEmpty()) {
                            errorMessage = "아이디와 이메일을 입력해주세요."
                            showErrorDialog = true
                            return@Button
                        }
                        isLoading = true
                        scope.launch {
                            try {
                                val response = if (RetrofitClient.USE_MOCK_MODE) {
                                    kotlinx.coroutines.delay(1000)
                                    RetrofitClient.createMockResponse(
                                        success = true,
                                        message = "인증 코드가 발송되었습니다."
                                    )
                                } else {
                                    RetrofitClient.apiService.requestPasswordReset(
                                        PasswordResetRequest(loginId, email)
                                    )
                                }

                                isLoading = false
                                if (response.success) {
                                    showCodeInput = true
                                    remainingTime = 180
                                    showEmailSentDialog = true
                                } else {
                                    errorMessage = response.message
                                    showErrorDialog = true
                                }
                            } catch (e: retrofit2.HttpException) {
                                isLoading = false
                                errorMessage = when (e.code()) {
                                    400 -> "잘못된 요청입니다. 아이디와 이메일을 확인해주세요."
                                    404 -> "일치하는 계정이 없습니다."
                                    else -> "비밀번호 재설정 요청에 실패했습니다 (${e.code()}): ${e.message()}"
                                }
                                showErrorDialog = true
                            } catch (e: Exception) {
                                isLoading = false
                                errorMessage = "서버 연결에 실패했습니다: ${e.message}"
                                showErrorDialog = true
                            }
                        }
                    },
                    modifier = Modifier.height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEmailVerified) AccentGreen else PrimaryBlue
                    ),
                    enabled = !isEmailVerified && loginId.isNotEmpty() && email.isNotEmpty() && !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(if (isEmailVerified) "인증완료" else "코드전송")
                    }
                }
            }

            if (showCodeInput && !isEmailVerified) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = verificationCode,
                        onValueChange = { verificationCode = it },
                        label = { Text("인증코드") },
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            if (remainingTime > 0) {
                                Text(
                                    "${remainingTime / 60}:${String.format("%02d", remainingTime % 60)}",
                                    color = if (remainingTime <= 30) Color.Red else AccentOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text("만료", color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        },
                        enabled = !isLoading,
                        placeholder = { Text("6자리 숫자") }
                    )
                    Button(
                        onClick = {
                            if (verificationCode.isEmpty()) {
                                errorMessage = "인증코드를 입력해주세요."
                                showErrorDialog = true
                                return@Button
                            }
                            val codeInt = verificationCode.toIntOrNull()
                            if (codeInt == null) {
                                errorMessage = "인증코드는 숫자만 입력 가능합니다."
                                showErrorDialog = true
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    val response = if (RetrofitClient.USE_MOCK_MODE) {
                                        kotlinx.coroutines.delay(800)
                                        RetrofitClient.createMockResponse(
                                            success = true,
                                            message = "이메일 인증이 완료되었습니다.",
                                            resetToken = "mock_reset_token_${System.currentTimeMillis()}"
                                        )
                                    } else {
                                        RetrofitClient.apiService.verifyPasswordResetEmail(
                                            PasswordResetVerifyRequest(codeInt),
                                            loginId,
                                            email
                                        )
                                    }

                                    isLoading = false
                                    if (response.success && remainingTime > 0) {
                                        isEmailVerified = true
                                        remainingTime = 0
                                        verifiedCode = codeInt  // 인증 완료된 코드 저장

                                        // 🔥 수정: 서버 응답에서 토큰을 찾아서 저장 (다양한 필드명 시도)
                                        android.util.Log.d("PasswordReset", "서버 응답 데이터: ${response.data}")

                                        resetToken = response.data?.get("reset_token") as? String
                                            ?: response.data?.get("verification_token") as? String
                                                    ?: response.data?.get("token") as? String
                                                    ?: response.data?.get("auth_token") as? String
                                                    ?: response.data?.get("access_token") as? String

                                        // 토큰을 찾지 못한 경우 로그 (디버깅용)
                                        if (resetToken == null) {
                                            android.util.Log.w("PasswordReset",
                                                "경고: 서버 응답에서 토큰을 찾을 수 없습니다. " +
                                                        "response.data의 모든 키: ${response.data?.keys}")
                                        } else {
                                            android.util.Log.d("PasswordReset", "토큰 저장 완료")
                                        }
                                    } else {
                                        errorMessage = if (remainingTime <= 0) {
                                            "인증 시간이 만료되었습니다."
                                        } else {
                                            response.message
                                        }
                                        showErrorDialog = true
                                    }
                                } catch (e: retrofit2.HttpException) {
                                    isLoading = false
                                    // 에러 응답 본문 확인 (디버깅용)
                                    val errorBody = try {
                                        e.response()?.errorBody()?.string()
                                    } catch (ex: Exception) {
                                        null
                                    }
                                    android.util.Log.e("PasswordReset", "HTTP 에러 (${e.code()}): $errorBody")

                                    errorMessage = when (e.code()) {
                                        400 -> "잘못된 인증 코드입니다."
                                        401 -> "인증 코드가 일치하지 않습니다."
                                        404 -> "일치하는 계정이 없습니다."
                                        else -> "인증 코드 확인에 실패했습니다 (${e.code()}): ${e.message()}"
                                    }
                                    showErrorDialog = true
                                } catch (e: Exception) {
                                    isLoading = false
                                    android.util.Log.e("PasswordReset", "예외 발생", e)
                                    errorMessage = "인증 코드 확인에 실패했습니다: ${e.message}"
                                    showErrorDialog = true
                                }
                            }
                        },
                        modifier = Modifier.height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen
                        ),
                        enabled = remainingTime > 0 && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("확인")
                        }
                    }
                }
            }

            if (isEmailVerified) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "✓ 이메일 인증이 완료되었습니다.",
                        fontSize = 14.sp,
                        color = AccentGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        passwordError = ""
                    },
                    label = { Text("새 비밀번호") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    isError = passwordError.isNotEmpty(),
                    enabled = !isLoading
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        passwordError = ""
                    },
                    label = { Text("새 비밀번호 확인") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    isError = passwordError.isNotEmpty(),
                    enabled = !isLoading
                )

                if (passwordError.isNotEmpty()) {
                    Text(
                        passwordError,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Button(
                onClick = {
                    if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                        passwordError = "비밀번호를 입력해주세요."
                    } else if (newPassword != confirmPassword) {
                        passwordError = "비밀번호가 일치하지 않습니다."
                    } else if (newPassword.length < 6) {
                        passwordError = "비밀번호는 6자 이상이어야 합니다."
                    } else if (verifiedCode == null) {
                        passwordError = "이메일 인증을 먼저 완료해주세요."
                    } else {
                        isLoading = true
                        scope.launch {
                            try {
                                val response = if (RetrofitClient.USE_MOCK_MODE) {
                                    kotlinx.coroutines.delay(1000)
                                    RetrofitClient.createMockResponse(
                                        success = true,
                                        message = "비밀번호가 성공적으로 변경되었습니다."
                                    )
                                } else {
                                    android.util.Log.d("PasswordReset",
                                        "비밀번호 변경 요청 시작\n" +
                                                "- 인증 코드: $verifiedCode\n" +
                                                "- 아이디: $loginId\n" +
                                                "- 이메일: $email\n" +
                                                "- 새 비밀번호 길이: ${newPassword.length}")

                                    RetrofitClient.apiService.confirmPasswordReset(
                                        loginId = loginId,              // Query로 전달!
                                        email = email,                  // Query로 전달!
                                        request = PasswordResetConfirmRequest(
                                            newPassword = newPassword,
                                            confirmPassword = confirmPassword
                                        )
                                    )
                                }

                                isLoading = false
                                if (response.success) {
                                    android.util.Log.d("PasswordReset", "비밀번호 변경 성공!")
                                    showSuccessDialog = true
                                } else {
                                    android.util.Log.w("PasswordReset", "비밀번호 변경 실패: ${response.message}")
                                    errorMessage = response.message
                                    showErrorDialog = true
                                }
                            } catch (e: retrofit2.HttpException) {
                                isLoading = false
                                val responseBody = try {
                                    e.response()?.errorBody()?.string() ?: ""
                                } catch (ex: Exception) {
                                    ""
                                }

                                android.util.Log.e("PasswordReset", "HTTP 에러 발생\n" +
                                        "- 상태 코드: ${e.code()}\n" +
                                        "- 응답 본문: $responseBody")

                                errorMessage = when (e.code()) {
                                    400 -> "잘못된 요청입니다. 입력 정보를 확인해주세요.\n\n서버 응답: $responseBody"
                                    403 -> {
                                        """
        ⚠️ 권한 오류 (403)
        
        현재 상태:
        • 인증 코드: ${if (verifiedCode != null) "있음 (값: $verifiedCode)" else "없음"}
        • 아이디: $loginId
        • 이메일: $email
        
        📋 문제:
        이메일 인증 코드가 유효하지 않거나 만료되었습니다.
        
        💡 해결 방법:
        1. 이메일 인증을 다시 진행해주세요
        2. 인증 코드를 정확히 입력했는지 확인해주세요
        
        서버 응답: $responseBody
        """.trimIndent()
                                    }
                                    404 -> "사용자를 찾을 수 없습니다.\n\n서버 응답: $responseBody"
                                    else -> "비밀번호 변경 실패 (${e.code()})\n\n서버 응답: $responseBody"
                                }
                                showErrorDialog = true
                            } catch (e: Exception) {
                                isLoading = false
                                android.util.Log.e("PasswordReset", "예외 발생", e)
                                errorMessage = "비밀번호 변경에 실패했습니다:\n${e.message}"
                                showErrorDialog = true
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = isEmailVerified && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White
                    )
                } else {
                    Text("비밀번호 변경", fontSize = 18.sp)
                }
            }
        }
    }

    if (showEmailSentDialog) {
        AlertDialog(
            onDismissRequest = { showEmailSentDialog = false },
            title = { Text("인증 코드 발송") },
            text = { Text("이메일로 인증 코드가 발송되었습니다.") },
            confirmButton = {
                TextButton(onClick = { showEmailSentDialog = false }) {
                    Text("확인")
                }
            }
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("비밀번호 변경 완료") },
            text = { Text("비밀번호가 성공적으로 변경되었습니다.") },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onBack()
                }) {
                    Text("확인")
                }
            }
        )
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("오류") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("확인")
                }
            }
        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onExerciseClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    val tabTitles = listOf("홈", "운동목록", "마일리지", "기록확인", "회원정보")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tabTitles[selectedTab]) }
            )
        },
        bottomBar = {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    icon = { Text("🏠", fontSize = 20.sp) },
                    text = { Text("홈", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    icon = { Text("🏃", fontSize = 20.sp) },
                    text = { Text("운동목록", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    icon = { Text("💰", fontSize = 20.sp) },
                    text = { Text("마일리지", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { onTabSelected(3) },
                    icon = { Text("📊", fontSize = 20.sp) },
                    text = { Text("기록확인", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 4,
                    onClick = { onTabSelected(4) },
                    icon = { Text("👤", fontSize = 20.sp) },
                    text = { Text("회원정보", fontSize = 12.sp) }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeTab(onTabSelected = onTabSelected)
                1 -> ExerciseListTab(onExerciseClick, onTabSelected)
                2 -> MileageTab(onExerciseClick)
                3 -> RecordTab()
                4 -> ProfileTab(onLogout)
            }
        }
    }
}

@Composable
fun HomeTab(onTabSelected: (Int) -> Unit) {
    var userNickname by remember { mutableStateOf("사용자") }
    var userMileage by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var dailyQuests by remember { mutableStateOf<List<DailyQuest>>(emptyList()) }
    var totalEarnedToday by remember { mutableStateOf(0) }
    var isQuestsLoading by remember { mutableStateOf(true) }
    var isCompletingQuest by remember { mutableStateOf(false) }
    var showMileageRewardDialog by remember { mutableStateOf(false) }
    var rewardAmount by remember { mutableStateOf(0) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // 사용자 정보 로드
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(500)
                    RetrofitClient.createMockUserInfo()
                } else {
                    val token = RetrofitClient.accessToken
                    if (token.isNullOrEmpty()) {
                        Log.e("HomeTab", "토큰이 없습니다!")
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("HomeTab", "사용자 정보 요청 시작")
                    RetrofitClient.apiService.getUserInfo("Bearer $token")
                }

                if (response.success) {
                    userNickname = response.data.nickname
                    userMileage = response.data.mileage
                    Log.d("HomeTab", "사용자 정보 로드 성공")
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                isLoading = false
                Log.e("HomeTab", "HTTP 에러: ${e.code()}", e)
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("HomeTab", "⚠️ 인증 에러 - Mock 데이터로 전환")
                    userNickname = "운동왕김철수"
                    userMileage = 1500
                }
            } catch (e: Exception) {
                isLoading = false
                Log.e("HomeTab", "사용자 정보 로드 실패", e)
            }
        }

        // 일일 퀘스트 로드
        scope.launch {
            try {
                val questsResponse = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(300)
                    RetrofitClient.createMockDailyQuests()
                } else {
                    val token = RetrofitClient.accessToken
                    if (token.isNullOrEmpty()) {
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("HomeTab", "일일 퀘스트 요청 시작")
                    RetrofitClient.apiService.getDailyQuests("Bearer $token")
                }

                if (questsResponse.success) {
                    dailyQuests = questsResponse.data.quests
                    totalEarnedToday = questsResponse.data.total_earned_today
                    Log.d("HomeTab", "퀘스트 로드 성공: ${dailyQuests.size}개")
                }
                isQuestsLoading = false
            } catch (e: retrofit2.HttpException) {
                isQuestsLoading = false
                Log.e("HomeTab", "HTTP 에러: ${e.code()}", e)
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("HomeTab", "⚠️ 인증 에러 - Mock 데이터로 전환")
                }
            } catch (e: Exception) {
                isQuestsLoading = false
                Log.e("HomeTab", "퀘스트 로드 실패", e)
            }
        }
    }

    // 퀘스트 완료 함수
    fun completeQuest(quest: DailyQuest) {
        if (quest.is_completed || quest.progress < quest.required) {
            return
        }

        isCompletingQuest = true
        scope.launch {
            try {
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(800)
                    RetrofitClient.createMockCompleteQuest(quest.quest_id, quest.reward)
                } else {
                    val token = RetrofitClient.accessToken ?: ""
                    RetrofitClient.apiService.completeQuest(
                        "Bearer $token",
                        CompleteQuestRequest(quest.quest_id)
                    )
                }

                isCompletingQuest = false
                if (response.success) {
                    userMileage = response.data.new_balance_mileage
                    rewardAmount = response.data.earned_mileage

                    dailyQuests = dailyQuests.map {
                        if (it.quest_id == quest.quest_id) {
                            it.copy(is_completed = true)
                        } else {
                            it
                        }
                    }
                    totalEarnedToday += rewardAmount

                    showMileageRewardDialog = true
                } else {
                    errorMessage = response.message
                    showErrorDialog = true
                }
            } catch (e: retrofit2.HttpException) {
                isCompletingQuest = false
                errorMessage = when (e.code()) {
                    400 -> "이미 완료된 퀘스트입니다."
                    403 -> "퀘스트 조건을 만족하지 않았습니다."
                    404 -> "퀘스트를 찾을 수 없습니다."
                    else -> "퀘스트 완료에 실패했습니다 (${e.code()})"
                }
                showErrorDialog = true
            } catch (e: Exception) {
                isCompletingQuest = false
                errorMessage = "퀘스트 완료에 실패했습니다: ${e.message}"
                showErrorDialog = true
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 사용자 인사 카드
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PrimaryBlue, PrimaryPurple)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("안녕하세요!", fontSize = 16.sp, color = Color.White.copy(alpha = 0.9f))
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("${userNickname}님", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        Text("👤", fontSize = 56.sp)
                    }
                }
            }
        }

        // 마일리지 카드
        item {
            Card(
                onClick = { onTabSelected(2) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AccentYellow
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("내 마일리지", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("${String.format("%,d", userMileage)}P", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    Text("💰", fontSize = 48.sp)
                }
            }
        }

        // 오늘의 운동 결과
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("오늘의 운동 결과", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentOrange.copy(alpha = 0.1f))
                                .padding(16.dp)
                        ) {
                            Text("횟수", fontSize = 12.sp, color = Color.Gray)
                            Text("45회", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AccentOrange)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentGreen.copy(alpha = 0.1f))
                                .padding(16.dp)
                        ) {
                            Text("시간", fontSize = 12.sp, color = Color.Gray)
                            Text("25분", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryBlue.copy(alpha = 0.1f))
                                .padding(16.dp)
                        ) {
                            Text("정확도", fontSize = 12.sp, color = Color.Gray)
                            Text("87%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                    }
                }
            }
        }

        // 일일 퀘스트 카드
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "📋 일일 퀘스트",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (!isQuestsLoading) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = AccentGreen.copy(alpha = 0.2f)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "오늘 획득: +${totalEarnedToday}P",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentGreen,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isQuestsLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        dailyQuests.forEach { quest ->
                            QuestItem(
                                quest = quest,
                                onClaimReward = { completeQuest(quest) },
                                isCompleting = isCompletingQuest
                            )
                            if (quest != dailyQuests.last()) {
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // 마일리지 획득 다이얼로그
    if (showMileageRewardDialog) {
        AlertDialog(
            onDismissRequest = { showMileageRewardDialog = false },
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🎉", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("퀘스트 완료!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "+${rewardAmount}P",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "마일리지를 획득했습니다!",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "현재 마일리지: ${String.format("%,d", userMileage)}P",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showMileageRewardDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    )
                ) {
                    Text("확인")
                }
            }
        )
    }

    // 오류 다이얼로그
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("오류") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("확인")
                }
            }
        )
    }
}
// ============================================
// 🎯 QuestItem 컴포넌트 (HomeTab 다음에 추가)
// ============================================

@Composable
fun QuestItem(
    quest: DailyQuest,
    onClaimReward: () -> Unit,
    isCompleting: Boolean
) {
    val canClaim = quest.progress >= quest.required && !quest.is_completed
    val progressPercentage = (quest.progress.toFloat() / quest.required.toFloat()).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (quest.is_completed) AccentGreen.copy(alpha = 0.1f)
                else if (canClaim) AccentYellow.copy(alpha = 0.1f)
                else LightGray
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 아이콘
            Text(
                if (quest.is_completed) "✅" else if (canClaim) "🎁" else "⬜",
                fontSize = 24.sp
            )

            // 퀘스트 정보
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    quest.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (quest.is_completed) Color.Gray else Color.Black
                )
                Text(
                    quest.description,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                // 진행도 바
                if (!quest.is_completed) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.Gray.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressPercentage)
                                .background(
                                    if (canClaim) AccentGreen else PrimaryBlue
                                )
                        )
                    }
                    Text(
                        "${quest.progress}/${quest.required}",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // 보상 버튼
        if (quest.is_completed) {
            Text(
                "완료",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGreen
            )
        } else if (canClaim) {
            Button(
                onClick = onClaimReward,
                enabled = !isCompleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen
                ),
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                if (isCompleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("+${quest.reward}P", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Text(
                "+${quest.reward}P",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
        }
    }
}
@Composable
fun ExerciseListTab(onExerciseClick: (String) -> Unit, onTabSelected: (Int) -> Unit) {
    var expandedCategory by remember { mutableStateOf<String?>(null) }
    var exerciseList by remember { mutableStateOf<List<ExerciseData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val token = RetrofitClient.accessToken
    Log.d("ExerciseList", "🔑 사용 중인 토큰: $token")
    if (token.isNullOrEmpty()) {
        Log.e("ExerciseList", "토큰이 없습니다!")
        throw Exception("토큰이 없습니다.")
    }
    Log.d("ExerciseList", "API 호출 시작")
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(500)
                    RetrofitClient.createMockExerciseList()
                } else {
                    val token = RetrofitClient.accessToken
                    Log.d("ExerciseList", "🔑 토큰: $token")
                    if (token.isNullOrEmpty()) {
                        Log.e("ExerciseList", "토큰이 없습니다!")
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("ExerciseList", "API 호출 시작")
                    RetrofitClient.apiService.getExercises("Bearer $token")
                }

                Log.d("ExerciseList", "API Response - success: ${response.success}, result_code: ${response.result_code}")
                Log.d("ExerciseList", "Total exercises received: ${response.exercises.size}")

                if (response.success) {
                    response.exercises.forEach {
                        Log.d("ExerciseList", "Exercise: ${it.name}, category: ${it.category}, is_locked: ${it.is_locked}")
                    }
                    exerciseList = response.exercises.map { exercise ->
                        exercise.copy(
                            category = when (exercise.category.uppercase()) {
                                "STAND" -> "선 자세"
                                "LIE" -> "누운 자세"
                                "PRONE" -> "엎드린 자세"
                                else -> exercise.category
                            }
                        )
                    }
                    Log.d("ExerciseList", "Exercise list updated with ${exerciseList.size} exercises")
                } else {
                    Log.e("ExerciseList", "Failed to get exercises: ${response.message}")
                    errorMessage = "운동 목록을 불러오는데 실패했습니다"
                    showErrorDialog = true
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                Log.e("ExerciseList", "HTTP 에러: ${e.code()}", e)
                isLoading = false
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("ExerciseList", "⚠️ 인증 에러 - Mock 데이터로 전환")
                    exerciseList = RetrofitClient.createMockExerciseList().exercises
                } else {
                    errorMessage = when (e.code()) {
                        404 -> "서버를 찾을 수 없습니다."
                        500 -> "서버 오류가 발생했습니다."
                        else -> "네트워크 오류 (${e.code()})"
                    }
                    showErrorDialog = true
                }
            } catch (e: Exception) {
                Log.e("ExerciseList", "Exception: ${e.message}", e)
                errorMessage = "운동 목록을 불러오는데 실패했습니다"
                showErrorDialog = true
                isLoading = false
            }
        }
    }

    val exercisesByCategory = exerciseList.groupBy { it.category }

    val categoryEmojis = mapOf(
        "선 자세" to "🧍",
        "엎드린 자세" to "🤸",
        "누운 자세" to "🛏️"
    )

    val categoryColors = mapOf(
        "선 자세" to AccentOrange,
        "엎드린 자세" to AccentGreen,
        "누운 자세" to PrimaryBlue
    )

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGray)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 🔥 수정: forEach 대신 items() 사용
            items(exercisesByCategory.entries.toList()) { (category, exercises) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedCategory = if (expandedCategory == category) null else category
                                }
                                .background(
                                    categoryColors[category]?.copy(alpha = 0.15f) ?: Color.Gray.copy(alpha = 0.15f)
                                )
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    categoryEmojis[category] ?: "",
                                    fontSize = 32.sp
                                )
                                Text(
                                    category,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = categoryColors[category] ?: Color.Gray
                                )
                            }
                            Text(
                                if (expandedCategory == category) "▲" else "▼",
                                fontSize = 18.sp,
                                color = Color.Gray
                            )
                        }


                        if (expandedCategory == category) {
                            LazyRow(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(exercises) { exercise ->
                                    Card(
                                        onClick = {
                                            if (exercise.is_locked) {
                                                onTabSelected(2)
                                            } else {
                                                onExerciseClick(exercise.name)
                                            }
                                        },
                                        modifier = Modifier
                                            .width(140.dp)
                                            .height(120.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (exercise.is_locked)
                                                Color.Gray.copy(alpha = 0.3f)
                                            else
                                                categoryColors[category]?.copy(alpha = 0.2f) ?: Color.Gray.copy(alpha = 0.2f)
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                if (exercise.is_locked) {
                                                    Text("🔒", fontSize = 36.sp)
                                                    Text(
                                                        "${exercise.unlock_cost}P",
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AccentOrange
                                                    )
                                                }
                                                Text(
                                                    exercise.name,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (exercise.is_locked) Color.Gray else Color.Black,
                                                    modifier = Modifier.padding(horizontal = 8.dp),
                                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompetitionVideoSelectScreen(
    exerciseName: String,
    onBack: () -> Unit,
    onVideoSelected: () -> Unit
) {
    var selectedRecordIndex by remember { mutableStateOf<Int?>(null) }

    val myVideoRecords = listOf(
        ExerciseRecord("선 자세", "스탠딩 니업", 30, "15분", 85, "2024.12.10 14:30", hasVideo = true),
        ExerciseRecord("선 자세", "굿모닝", 28, "14분", 82, "2024.12.08 16:20", hasVideo = true),
        ExerciseRecord("엎드린 자세", "푸시업", 35, "16분", 88, "2024.12.05 10:15", hasVideo = true),
        ExerciseRecord("누운 자세", "크런치", 25, "12분", 88, "2024.12.09 10:20", hasVideo = true),
        ExerciseRecord("누운 자세", "힙쓰러스트", 15, "8분", 95, "2024.12.07 09:15", hasVideo = true),
        ExerciseRecord("선 자세", "크로스 런지", 18, "9분", 92, "2024.12.03 14:30", hasVideo = true)
    ).filter { it.name == exerciseName }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$exerciseName - 내 기록 영상 선택") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightGray)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "내가 저장한 운동 영상",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "과거 기록과 경쟁해보세요!",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryBlue.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "${myVideoRecords.size}개",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (myVideoRecords.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("📹", fontSize = 48.sp)
                            Text(
                                "저장된 영상이 없습니다",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "기록 모드에서 운동을 저장해주세요",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(myVideoRecords.size) { index ->
                        val record = myVideoRecords[index]
                        Card(
                            onClick = { selectedRecordIndex = index },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedRecordIndex == index)
                                    PrimaryBlue.copy(alpha = 0.2f)
                                else
                                    Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("🎥", fontSize = 20.sp)
                                        Text(
                                            "[${record.posture}] ${record.name}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        record.datetime,
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 4.dp, start = 28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 28.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("횟수", fontSize = 10.sp, color = Color.Gray)
                                            Text("${record.count}회", fontSize = 14.sp, color = AccentOrange, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("시간", fontSize = 10.sp, color = Color.Gray)
                                            Text(record.time, fontSize = 14.sp, color = AccentGreen, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("정확도", fontSize = 10.sp, color = Color.Gray)
                                            Text("${record.accuracy}%", fontSize = 14.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                if (selectedRecordIndex == index) {
                                    Text("✓", fontSize = 32.sp, color = PrimaryBlue)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onVideoSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(top = 16.dp),
                enabled = selectedRecordIndex != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("이 영상과 경쟁하기", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MileageTab(onExerciseClick: (String) -> Unit) {

    var showHistoryDialog by remember { mutableStateOf(false) }
    var showUnlockDialog by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf("") }
    var selectedExerciseId by remember { mutableStateOf(0) }
    var exerciseList by remember { mutableStateOf<List<ExerciseData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var mileageHistory by remember { mutableStateOf<List<MileageHistoryItem>>(emptyList()) }
    var currentMileage by remember { mutableStateOf(0) }
    var isHistoryLoading by remember { mutableStateOf(false) }
    var isPurchasing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                // 사용자 정보 가져오기
                val userInfoResponse = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(300)
                    RetrofitClient.createMockUserInfo()
                } else {
                    val token = RetrofitClient.accessToken
                    if (token.isNullOrEmpty()) {
                        Log.w("MileageTab", "토큰이 없습니다!")
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("MileageTab", "사용자 정보 요청")
                    RetrofitClient.apiService.getUserInfo("Bearer $token")
                }

                if (userInfoResponse.success) {
                    currentMileage = userInfoResponse.data.mileage
                    Log.d("MileageTab", "마일리지: $currentMileage")
                } else {
                    Log.w("MileageTab", "사용자 정보 로드 실패 - Mock 데이터 사용")
                    currentMileage = 1500
                }

                // 운동 목록 가져오기
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(500)
                    RetrofitClient.createMockExerciseList()
                } else {
                    val token = RetrofitClient.accessToken
                    Log.d("MileageTab", "🔑 토큰: $token")
                    if (token.isNullOrEmpty()) {
                        throw Exception("토큰이 없습니다.")
                    }
                    RetrofitClient.apiService.getExercises("Bearer $token")
                }

                Log.d("MileageTab", "API Response - success: ${response.success}, result_code: ${response.result_code}")
                Log.d("MileageTab", "Total exercises received: ${response.exercises.size}")

                if (response.success) {
                    // 🔥 카테고리 변환 로직 추가
                    val allExercises = response.exercises.map { exercise ->
                        exercise.copy(
                            category = when (exercise.category.uppercase()) {
                                "STAND" -> "선 자세"
                                "LIE" -> "누운 자세"
                                "PRONE" -> "엎드린 자세"
                                else -> exercise.category
                            }
                        )
                    }

                    // 변환된 데이터에서 잠긴 운동만 필터링
                    exerciseList = allExercises.filter { it.is_locked }

                    Log.d("MileageTab", "✅ 전체 운동: ${allExercises.size}개")
                    Log.d("MileageTab", "✅ 잠긴 운동: ${exerciseList.size}개")

                    exerciseList.forEach {
                        Log.d("MileageTab", "운동: ${it.name}, 카테고리: ${it.category}, 가격: ${it.unlock_cost}")
                    }

                    if (exerciseList.isEmpty()) {
                        Log.w("MileageTab", "No locked exercises found! All exercises are unlocked.")
                    }

                } else {
                    Log.e("MileageTab", "Failed to get exercises: ${response.message}")
                    errorMessage = "데이터를 불러오는데 실패했습니다"
                    showErrorDialog = true
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                Log.e("MileageTab", "HTTP Exception: ${e.code()}", e)
                isLoading = false
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("MileageTab", "⚠️ 인증 에러 - Mock 데이터로 전환")
                    currentMileage = 1500
                    exerciseList = RetrofitClient.createMockExerciseList()
                        .exercises.filter { it.is_locked }
                    Log.d("MileageTab", "✅ 잠긴 운동: ${exerciseList.size}개")
                } else {
                    errorMessage = when (e.code()) {
                        404 -> "서버를 찾을 수 없습니다."
                        500 -> "서버 오류가 발생했습니다."
                        else -> "네트워크 오류 (${e.code()})"
                    }
                    showErrorDialog = true
                }
            } catch (e: Exception) {
                Log.e("MileageTab", "Exception: ${e.message}", e)
                errorMessage = "데이터를 불러오는데 실패했습니다"
                showErrorDialog = true
                isLoading = false
            }
        }
    }
    // 마일리지 내역 불러오기
    fun loadMileageHistory() {
        scope.launch {
            isHistoryLoading = true
            try {
                val response = if (RetrofitClient.USE_MOCK_MODE) {
                    kotlinx.coroutines.delay(500)
                    RetrofitClient.createMockMileageHistory()
                } else {
                    val token = RetrofitClient.accessToken
                    if (token.isNullOrEmpty()) {
                        throw Exception("토큰이 없습니다.")
                    }
                    Log.d("MileageHistory", "마일리지 내역 요청")
                    RetrofitClient.apiService.getMileageHistory("Bearer $token")
                }

                Log.d("MileageHistory", "API Response - success: ${response.success}, result_code: ${response.result_code}")

                if (response.success) {
                    mileageHistory = response.data.mileage_history
                    Log.d("MileageHistory", "History loaded: ${mileageHistory.size} items")
                } else {
                    Log.e("MileageHistory", "Failed: ${response.message}")
                }
                isHistoryLoading = false
            } catch (e: retrofit2.HttpException) {
                isHistoryLoading = false
                val errorBody = e.response()?.errorBody()?.string()
                Log.e("MileageHistory", "HTTP Error ${e.code()}: $errorBody")
                if (e.code() == 403 || e.code() == 401) {
                    Log.w("MileageHistory", "⚠️ 인증 에러 - Mock 데이터로 전환")
                    mileageHistory = RetrofitClient.createMockMileageHistory()
                        .data.mileage_history
                } else {
                    errorMessage = when (e.code()) {
                        404 -> "마일리지 내역을 찾을 수 없습니다."
                        else -> "마일리지 내역 로드 실패 (${e.code()})"
                    }
                    showErrorDialog = true
                }
            } catch (e: Exception) {
                isHistoryLoading = false
                errorMessage = "마일리지 내역을 불러오는데 실패했습니다"
                showErrorDialog = true
                Log.e("MileageHistory", "Exception: ${e.message}", e)
            }
        }
    }


    val mileageHistoryList = listOf(
        MileageHistory("2024.12.01", 50, "획득", "운동 완료"),
        MileageHistory("2024.12.03", 50, "획득", "운동 완료"),
        MileageHistory("2024.12.05", -100, "사용", "Y - Exercise 해금"),
        MileageHistory("2024.12.07", 30, "획득", "일일 퀘스트 완료")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(24.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(AccentYellow, AccentOrange)
                        )
                    )
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("내 마일리지", fontSize = 18.sp, color = Color.White.copy(alpha = 0.9f))
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = Color.White,
                            strokeWidth = 3.dp
                        )
                    } else {
                        Text("${String.format("%,d", currentMileage)}P", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Text("해금 가능한 운동", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(exerciseList) { exercise ->
                    Card(
                        onClick = {
                            selectedExercise = exercise.name
                            selectedExerciseId = exercise.exercise_id
                            showUnlockDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔒", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                                Text(exercise.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("${exercise.unlock_cost}P", fontSize = 20.sp, color = AccentOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                loadMileageHistory()
                showHistoryDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PrimaryBlue
            )
        ) {
            Text("마일리지 내역", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("마일리지 내역") },
            text = {
                if (isHistoryLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(if (mileageHistory.isNotEmpty()) mileageHistory else mileageHistoryList.map {
                            MileageHistoryItem(
                                type = it.type,
                                amount = it.amount,
                                reason = it.description,
                                date = it.date
                            )
                        }) { history ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(history.date, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(history.reason, fontSize = 12.sp, color = Color.Gray)
                                }
                                Text(
                                    if (history.amount > 0) "+${history.amount}P" else "${history.amount}P",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (history.amount > 0) AccentGreen else Color.Red
                                )
                            }
                            Divider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("확인")
                }
            }
        )
    }

    if (showUnlockDialog) {
        AlertDialog(
            onDismissRequest = { showUnlockDialog = false },
            title = { Text("운동 해금") },
            text = {
                val exercise = exerciseList.find { it.exercise_id == selectedExerciseId }
                Text("$selectedExercise 운동을 ${exercise?.unlock_cost ?: 0}P에 해금하시겠습니까?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isPurchasing = true
                        scope.launch {
                            try {
                                val response = if (RetrofitClient.USE_MOCK_MODE) {
                                    kotlinx.coroutines.delay(1000)
                                    RetrofitClient.createMockMileagePurchase(selectedExercise)
                                } else {
                                    val token = RetrofitClient.accessToken ?: ""
                                    RetrofitClient.apiService.spendMileage(  // purchaseExercise → spendMileage
                                        "Bearer $token",
                                        MileagePurchaseRequest(selectedExerciseId)
                                    )
                                }

                                isPurchasing = false
                                if (response.success) {
                                    currentMileage = response.data.new_balance_mileage
                                    exerciseList = exerciseList.filter { it.exercise_id != selectedExerciseId }
                                    showUnlockDialog = false
                                    onExerciseClick(selectedExercise)
                                } else {
                                    errorMessage = response.message
                                    showErrorDialog = true
                                    showUnlockDialog = false
                                }
                            } catch (e: Exception) {
                                isPurchasing = false
                                errorMessage = "운동 해금에 실패했습니다: ${e.message}"
                                showErrorDialog = true
                                showUnlockDialog = false
                            }
                        }
                    },
                    enabled = !isPurchasing
                ) {
                    if (isPurchasing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    } else {
                        Text("해금")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUnlockDialog = false },
                    enabled = !isPurchasing
                ) {
                    Text("취소")
                }
            }
        )
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("오류") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("확인")
                }
            }
        )
    }
}

data class ExerciseRecord(
    val posture: String,
    val name: String,
    val count: Int,
    val time: String,
    val accuracy: Int,
    val datetime: String,
    val hasVideo: Boolean = false
)

@Composable
fun RecordTab() {
    var selectedView by remember { mutableStateOf("변화추이") }
    var selectedExercise by remember { mutableStateOf("전체") }
    var selectedMetric by remember { mutableStateOf("횟수") }
    var selectedMonth by remember { mutableStateOf(12) }
    var selectedDate by remember { mutableStateOf("2024.12.10") }
    var showDatePicker by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var showVideoDialog by remember { mutableStateOf(false) }
    var selectedVideoRecord by remember { mutableStateOf<ExerciseRecord?>(null) }

    val sampleRecords = listOf(
        ExerciseRecord("선 자세", "스탠딩 니업", 30, "15분", 85, "2024.12.10 14:30", hasVideo = true),
        ExerciseRecord("엎드린 자세", "푸시업", 20, "10분", 90, "2024.12.10 15:00", hasVideo = false),
        ExerciseRecord("선 자세", "굿모닝", 25, "12분", 88, "2024.12.09 10:20", hasVideo = true),
        ExerciseRecord("누운 자세", "크런치", 40, "18분", 82, "2024.12.08 16:45", hasVideo = false),
        ExerciseRecord("누운 자세", "힙쓰러스트", 15, "8분", 95, "2024.12.07 09:15", hasVideo = true)
    )

    val exerciseNames = listOf("전체", "스탠딩 니업", "푸시업", "굿모닝")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedView = "변화추이" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedView == "변화추이") AccentOrange else MediumGray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("변화추이", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { selectedView = "운동기록조회" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedView == "운동기록조회") AccentOrange else MediumGray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("운동기록 조회", fontWeight = FontWeight.Bold)
            }
        }

        when (selectedView) {
            "변화추이" -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text("운동 선택", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exerciseNames.forEach { exercise ->
                            Button(
                                onClick = { selectedExercise = exercise },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedExercise == exercise) PrimaryBlue else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(exercise, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text("측정 항목", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("횟수", "시간", "정확도").forEach { metric ->
                            Button(
                                onClick = { selectedMetric = metric },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedMetric == metric) AccentGreen else MediumGray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(metric, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (selectedMonth > 1) selectedMonth-- }) {
                            Text("◀", fontSize = 24.sp, color = PrimaryBlue)
                        }
                        Text(
                            "2024년 ${selectedMonth}월",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        IconButton(onClick = { if (selectedMonth < 12) selectedMonth++ }) {
                            Text("▶", fontSize = 24.sp, color = PrimaryBlue)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "$selectedExercise - $selectedMetric (${selectedMonth}월)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                repeat(7) { index ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        val height = (50 + index * 20).dp
                                        Box(
                                            modifier = Modifier
                                                .width(30.dp)
                                                .height(height)
                                                .padding(bottom = 4.dp)
                                        ) {
                                            Card(
                                                modifier = Modifier.fillMaxSize(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = PrimaryBlue
                                                ),
                                                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                            ) {}
                                        }
                                        Text("${index * 5 + 1}일", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "운동기록조회" -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Card(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("📅", fontSize = 20.sp)
                                Text("날짜 선택:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(selectedDate, fontSize = 14.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                            }
                            Text("▼", color = Color.Gray)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(sampleRecords) { record ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                "[${record.posture}] ${record.name}",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (record.hasVideo) {
                                                Text("🎥", fontSize = 16.sp)
                                            }
                                        }
                                        if (record.hasVideo) {
                                            Button(
                                                onClick = {
                                                    selectedVideoRecord = record
                                                    showVideoDialog = true
                                                },
                                                modifier = Modifier.height(32.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = AccentGreen
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                            ) {
                                                Text("▶ 재생", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Text(
                                                record.datetime,
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                    if (!record.hasVideo) {
                                        Text(
                                            record.datetime,
                                            fontSize = 12.sp,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("횟수", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Text("${record.count}회", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AccentOrange)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("시간", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Text(record.time, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("정확도", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Text("${record.accuracy}%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { if (currentPage > 1) currentPage-- }) {
                            Text("◀", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                        Text("$currentPage / 5", modifier = Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold)
                        TextButton(onClick = { if (currentPage < 5) currentPage++ }) {
                            Text("▶", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        AlertDialog(
            onDismissRequest = { showDatePicker = false },
            title = { Text("날짜 선택") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("날짜를 선택하세요", fontSize = 14.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))

                    listOf(
                        "2024.12.10",
                        "2024.12.09",
                        "2024.12.08",
                        "2024.12.07",
                        "2024.12.06"
                    ).forEach { date ->
                        Card(
                            onClick = {
                                selectedDate = date
                                showDatePicker = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedDate == date) PrimaryBlue.copy(alpha = 0.2f) else Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(date, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                if (selectedDate == date) {
                                    Text("✓", fontSize = 20.sp, color = PrimaryBlue)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("닫기")
                }
            }
        )
    }

    if (showVideoDialog && selectedVideoRecord != null) {
        AlertDialog(
            onDismissRequest = {
                showVideoDialog = false
                selectedVideoRecord = null
            },
            title = { Text("운동 영상") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF2C2C2E)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("▶", fontSize = 48.sp, color = Color.White)
                                Text(
                                    "운동 영상 재생",
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "[${selectedVideoRecord!!.posture}] ${selectedVideoRecord!!.name}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            selectedVideoRecord!!.datetime,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("횟수", fontSize = 10.sp, color = Color.Gray)
                                Text("${selectedVideoRecord!!.count}회", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("시간", fontSize = 10.sp, color = Color.Gray)
                                Text(selectedVideoRecord!!.time, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("정확도", fontSize = 10.sp, color = Color.Gray)
                                Text("${selectedVideoRecord!!.accuracy}%", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showVideoDialog = false
                    selectedVideoRecord = null
                }) {
                    Text("닫기")
                }
            }
        )
    }
}

@Composable
fun ProfileTab(onLogout: () -> Unit) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showLogoutSuccessDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var showInquiryDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var editingField by remember { mutableStateOf("") }
    var editValue by remember { mutableStateOf("") }
    var inquiryTitle by remember { mutableStateOf("") }
    var inquiryContent by remember { mutableStateOf("") }
    var inquiryType by remember { mutableStateOf("QnA") }

    var userId by remember { mutableStateOf("user123") }
    var birthdate by remember { mutableStateOf("19990101") }
    var nickname by remember { mutableStateOf("운동왕김철수") }
    var userGender by remember { mutableStateOf("남성") }
    var userEmail by remember { mutableStateOf("fitness@example.com") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(24.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "👤",
                        fontSize = 48.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("아이디", fontSize = 12.sp, color = Color.Gray)
                                Text(userId, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("생년월일", fontSize = 12.sp, color = Color.Gray)
                                Text(birthdate, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = {
                                editingField = "생년월일"
                                editValue = birthdate
                                showEditDialog = true
                            }) {
                                Text("수정", fontSize = 14.sp, color = PrimaryBlue)
                            }
                        }

                        Divider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("별명", fontSize = 12.sp, color = Color.Gray)
                                Text(nickname, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = {
                                editingField = "별명"
                                editValue = nickname
                                showEditDialog = true
                            }) {
                                Text("수정", fontSize = 14.sp, color = PrimaryBlue)
                            }
                        }

                        Divider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("성별", fontSize = 12.sp, color = Color.Gray)
                                Text(userGender, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = {
                                editingField = "성별"
                                editValue = userGender
                                showEditDialog = true
                            }) {
                                Text("수정", fontSize = 14.sp, color = PrimaryBlue)
                            }
                        }

                        Divider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("이메일", fontSize = 12.sp, color = Color.Gray)
                                Text(userEmail, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { showGuideDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("가이드", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Button(
                onClick = { showInquiryDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("문의사항", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            OutlinedButton(
                onClick = { showWithdrawDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Red
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("회원탈퇴", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Gray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("로그아웃", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showLogoutDialog) {
        val scope = rememberCoroutineScope()
        var isLoading by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("로그아웃") },
            text = { Text("로그아웃 하시겠습니까?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        isLoading = true
                        scope.launch {
                            try {
                                val token = RetrofitClient.accessToken ?: ""
                                val response = if (RetrofitClient.USE_MOCK_MODE) {
                                    kotlinx.coroutines.delay(500)
                                    RetrofitClient.createMockResponse(
                                        success = true,
                                        message = "로그아웃 성공"
                                    )
                                } else {
                                    RetrofitClient.apiService.logout("Bearer $token")
                                }

                                isLoading = false
                                showLogoutDialog = false
                                if (response.success) {
                                    RetrofitClient.accessToken = null
                                    showLogoutSuccessDialog = true
                                }
                            } catch (e: Exception) {
                                isLoading = false
                                showLogoutDialog = false
                                RetrofitClient.accessToken = null
                                showLogoutSuccessDialog = true
                            }
                        }
                    },
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("확인")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    enabled = !isLoading
                ) {
                    Text("취소")
                }
            }
        )
    }

    if (showLogoutSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutSuccessDialog = false
                onLogout()
            },
            title = { Text("로그아웃 완료") },
            text = { Text("성공적으로 로그아웃되었습니다.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutSuccessDialog = false
                    onLogout()
                }) {
                    Text("확인")
                }
            }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("$editingField 수정") },
            text = {
                Column {
                    Text("새로운 $editingField 을(를) 입력하세요")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editValue,
                        onValueChange = { editValue = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when(editingField) {
                        "생년월일" -> birthdate = editValue
                        "별명" -> nickname = editValue
                        "성별" -> userGender = editValue
                    }
                    showEditDialog = false
                }) {
                    Text("저장")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("취소")
                }
            }
        )
    }

    if (showGuideDialog) {
        var currentPage by remember { mutableStateOf(0) }
        val totalPages = 3

        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = { Text("앱 사용 가이드") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // 가이드 내용
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when(currentPage) {
                                0 -> PrimaryBlue.copy(alpha = 0.1f)
                                1 -> AccentGreen.copy(alpha = 0.1f)
                                else -> AccentOrange.copy(alpha = 0.1f)
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when(currentPage) {
                                    0 -> "가이드 페이지 1\n\n앱 사용법을 \n안내합니다"
                                    1 -> "가이드 페이지 2\n\n운동 방법을\n설명합니다"
                                    else -> "가이드 페이지 3\n\n마일리지 사용법"
                                },
                                fontSize = 18.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    // 페이지 인디케이터
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(totalPages) { index ->
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (currentPage == index) PrimaryBlue
                                        else Color.Gray.copy(alpha = 0.3f)
                                    )
                            )
                        }
                    }

                    // 이전/다음 버튼
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = { if (currentPage > 0) currentPage-- },
                            enabled = currentPage > 0
                        ) {
                            Text("◀ 이전")
                        }

                        Text(
                            "${currentPage + 1} / $totalPages",
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )

                        TextButton(
                            onClick = { if (currentPage < totalPages - 1) currentPage++ },
                            enabled = currentPage < totalPages - 1
                        ) {
                            Text("다음 ▶")
                        }
                    }

                    // 다시 보지 않기 체크박스
                    var dontShowAgain by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = dontShowAgain,
                            onCheckedChange = { dontShowAgain = it }
                        )
                        Text("다시 보지 않기", fontSize = 14.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGuideDialog = false }) {
                    Text("닫기")
                }
            }
        )
    }
    if (showInquiryDialog) {
        AlertDialog(
            onDismissRequest = { showInquiryDialog = false },
            title = { Text("문의사항") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("문의 유형", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("QnA", "Report", "Feedback").forEach { type ->
                            Button(
                                onClick = { inquiryType = type },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (inquiryType == type) PrimaryBlue else MediumGray
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(type, fontSize = 12.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inquiryTitle,
                        onValueChange = { inquiryTitle = it },
                        label = { Text("제목") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = inquiryContent,
                        onValueChange = { inquiryContent = it },
                        label = { Text("내용") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        maxLines = 5
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    inquiryTitle = ""
                    inquiryContent = ""
                    inquiryType = "QnA"
                    showInquiryDialog = false
                }) {
                    Text("전송")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInquiryDialog = false }) {
                    Text("취소")
                }
            }
        )
    }

    if (showWithdrawDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("회원탈퇴") },
            text = { Text("정말로 탈퇴하시겠습니까?\n탈퇴 시 모든 데이터가 삭제됩니다.") },
            confirmButton = {
                TextButton(onClick = {
                    showWithdrawDialog = false
                    onLogout()
                }) {
                    Text("탈퇴", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) {
                    Text("취소")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exerciseName: String,
    onBack: () -> Unit,
    onModeSelected: (String) -> Unit
) {
    var showModeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exerciseName) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8E8E8))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏋️",
                            fontSize = 80.sp
                        )
                        Text(
                            text = "$exerciseName 예시 이미지",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "운동 설명",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    val description = """
                        $exerciseName 은(는) 효과적인 운동입니다.
                        
                        ✓ 주요 효과:
                        - 근력 강화
                        - 체력 향상
                        - 자세 교정
                        
                        ✓ 운동 방법:
                        1. 올바른 자세로 준비합니다
                        2. 천천히 동작을 수행합니다
                        3. 호흡을 유지합니다
                        4. 반복합니다
                    """.trimIndent()

                    Text(
                        text = description,
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { showModeDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("운동 시작하기", fontSize = 18.sp)
            }
        }
    }

    if (showModeDialog) {
        AlertDialog(
            onDismissRequest = { showModeDialog = false },
            title = { Text("모드 선택") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            showModeDialog = false
                            onModeSelected("교정")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("교정 모드")
                    }
                    Button(
                        onClick = {
                            showModeDialog = false
                            onModeSelected("기록")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("기록 모드")
                    }
                    Button(
                        onClick = {
                            showModeDialog = false
                            onModeSelected("경쟁")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("경쟁 모드")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showModeDialog = false }) {
                    Text("취소")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCorrectionMode(exerciseName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$exerciseName - 교정모드") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶ 예시 영상",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📹 내 카메라",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    )
                ) {
                    Text("시작", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseRecordMode(exerciseName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$exerciseName - 기록모드") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶ 예시 영상",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📹 내 카메라",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(bottom = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue
                    )
                ) {
                    Text("저장", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    )
                ) {
                    Text("시작", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCompetitionMode(exerciseName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$exerciseName - 경쟁모드") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← 뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶ 선택한 영상",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📹 내 카메라",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(bottom = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentYellow
                    )
                ) {
                    Text("영상선택", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    )
                ) {
                    Text("시작", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DatePickerDialog(
    selectedYear: Int,
    selectedMonth: Int,
    selectedDay: Int,
    onDateSelected: (Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var year by remember { mutableStateOf(selectedYear) }
    var month by remember { mutableStateOf(selectedMonth) }
    var day by remember { mutableStateOf(selectedDay) }

    val years = (1950..2024).toList().reversed()
    val months = (1..12).toList()
    val days = (1..31).toList()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "생년월일 선택",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 년도 선택
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("년", fontSize = 14.sp, color = Color.Gray)
                        Card(
                            modifier = Modifier
                                .height(180.dp)
                                .padding(4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = LightGray
                            )
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                items(years) { y ->
                                    Text(
                                        text = "$y",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { year = y }
                                            .background(
                                                if (year == y) PrimaryBlue.copy(alpha = 0.3f)
                                                else Color.Transparent
                                            )
                                            .padding(12.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        fontWeight = if (year == y) FontWeight.Bold else FontWeight.Normal,
                                        color = if (year == y) PrimaryBlue else Color.Black
                                    )
                                }
                            }
                        }
                    }

                    // 월 선택
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("월", fontSize = 14.sp, color = Color.Gray)
                        Card(
                            modifier = Modifier
                                .height(180.dp)
                                .padding(4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = LightGray
                            )
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                items(months) { m ->
                                    Text(
                                        text = "$m",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { month = m }
                                            .background(
                                                if (month == m) AccentGreen.copy(alpha = 0.3f)
                                                else Color.Transparent
                                            )
                                            .padding(12.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        fontWeight = if (month == m) FontWeight.Bold else FontWeight.Normal,
                                        color = if (month == m) AccentGreen else Color.Black
                                    )
                                }
                            }
                        }
                    }

                    // 일 선택
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("일", fontSize = 14.sp, color = Color.Gray)
                        Card(
                            modifier = Modifier
                                .height(180.dp)
                                .padding(4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = LightGray
                            )
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                items(days) { d ->
                                    Text(
                                        text = "$d",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { day = d }
                                            .background(
                                                if (day == d) AccentOrange.copy(alpha = 0.3f)
                                                else Color.Transparent
                                            )
                                            .padding(12.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        fontWeight = if (day == d) FontWeight.Bold else FontWeight.Normal,
                                        color = if (day == d) AccentOrange else Color.Black
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 선택된 날짜 미리보기
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryBlue.copy(alpha = 0.1f)
                    )
                ) {
                    Text(
                        text = String.format("%04d년 %02d월 %02d일", year, month, day),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onDateSelected(year, month, day) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen
                )
            ) {
                Text("선택")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}
@Preview(showBackground = true)
@Composable
fun PreviewStartScreen() {
    MaterialTheme {
        StartScreen(onLogin = {}, onSignup = {}, onFindId = {}, onChangePassword = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSignupScreen() {
    MaterialTheme {
        SignupScreen(onBack = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewFindIdScreen() {
    MaterialTheme {
        FindIdScreen(onBack = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewChangePasswordScreen() {
    MaterialTheme {
        ChangePasswordScreen(onBack = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHomeTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 0,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewExerciseListTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 1,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMileageTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 2,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewRecordTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 3,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewProfileTab() {
    MaterialTheme {
        HomeScreen(
            selectedTab = 4,
            onTabSelected = {},
            onExerciseClick = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewExerciseDetailScreen() {
    MaterialTheme {
        ExerciseDetailScreen(
            exerciseName = "스탠딩 니업",
            onBack = {},
            onModeSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCompetitionVideoSelectScreen() {
    MaterialTheme {
        CompetitionVideoSelectScreen(
            exerciseName = "스탠딩 니업",
            onBack = {},
            onVideoSelected = {}
        )
    }
}