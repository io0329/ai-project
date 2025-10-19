package com.example.myapplication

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
import okhttp3.logging.HttpLoggingInterceptor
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
    val code: String
)

data class IdCheckRequest(
    val login_id: String
)

data class LoginRequest(
    val login_id: String,
    val password: String
)

data class PasswordChangeRequest(
    val login_id: String,
    val email: String
)

data class PasswordConfirmRequest(
    val newPassword: String,
    val confirmPassword: String
)

data class FindIdRequest(
    val email: String
)

data class ApiResponse(
    val success: Boolean,
    val result_code: Int,
    val message: String,
    val data: Map<String, Any>? = null,
    val login_id: String? = null
)

// Retrofit API 인터페이스
interface ApiService {
    @POST("api/auth/signup")
    suspend fun signup(@Body request: SignupRequest): ApiResponse

    @POST("api/auth/verify-email")
    suspend fun verifyEmail(@Body request: EmailVerificationRequest): ApiResponse

    @POST("api/auth/check-id")
    suspend fun checkId(@Body request: IdCheckRequest): ApiResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse

    @POST("api/auth/logout")
    suspend fun logout(): ApiResponse

    @POST("api/auth/password-reset-request")
    suspend fun requestPasswordReset(@Body request: PasswordChangeRequest): ApiResponse

    @POST("api/auth/password-reset-confirm")
    suspend fun confirmPasswordReset(@Body request: PasswordConfirmRequest): ApiResponse

    @POST("api/auth/find-id")
    suspend fun findId(@Body request: FindIdRequest): ApiResponse

    @POST("api/auth/find-id-verify")
    suspend fun findIdVerify(@Body request: EmailVerificationRequest): ApiResponse
}

// Retrofit 클라이언트
object RetrofitClient {
    private const val BASE_URL = "https://your-api-server.com/" // 실제 서버 URL로 변경 필요
    const val USE_MOCK_MODE = true // 테스트용: true로 설정하면 서버 없이 테스트 가능

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Mock 응답 생성
    fun createMockResponse(success: Boolean = true, message: String = "성공", loginId: String? = null): ApiResponse {
        return ApiResponse(
            success = success,
            result_code = if (success) 200 else 400,
            message = message,
            data = if (success) mapOf("access_token" to "mock_token_12345", "nickname" to "테스트유저") else null,
            login_id = loginId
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
                                        val response = RetrofitClient.apiService.login(
                                            LoginRequest(id, password)
                                        )
                                        isLoading = false
                                        if (response.success) {
                                            showLoginDialog = true
                                        } else {
                                            errorMessage = response.message
                                            showLoginFailDialog = true
                                        }
                                    } catch (e: Exception) {
                                        isLoading = false
                                        errorMessage = "서버 연결에 실패했습니다."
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
    var gender by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var isIdChecked by remember { mutableStateOf(false) }
    var isEmailVerified by remember { mutableStateOf(false) }
    var showCodeInput by remember { mutableStateOf(false) }
    var sentCode by remember { mutableStateOf("") }
    var remainingTime by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(remainingTime) {
        if (remainingTime > 0) {
            kotlinx.coroutines.delay(1000L)
            remainingTime--
        } else if (showCodeInput && !isEmailVerified) {
            sentCode = ""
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
                                    // Mock 모드 체크
                                    val response = if (RetrofitClient.USE_MOCK_MODE) {
                                        kotlinx.coroutines.delay(1000) // 서버 응답 시뮬레이션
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
                                    } else {
                                        errorMessage = response.message
                                        showErrorDialog = true
                                    }
                                } catch (e: java.net.UnknownHostException) {
                                    isLoading = false
                                    errorMessage = "서버에 연결할 수 없습니다.\n네트워크 연결을 확인해주세요."
                                    showErrorDialog = true
                                    android.util.Log.e("SignupScreen", "Network error: ${e.message}")
                                } catch (e: java.net.SocketTimeoutException) {
                                    isLoading = false
                                    errorMessage = "서버 응답 시간이 초과되었습니다."
                                    showErrorDialog = true
                                    android.util.Log.e("SignupScreen", "Timeout error: ${e.message}")
                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "오류가 발생했습니다: ${e.message}"
                                    showErrorDialog = true
                                    android.util.Log.e("SignupScreen", "Error: ${e.message}", e)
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

            item {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("비밀번호") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }

            item {
                OutlinedTextField(
                    value = birthdate,
                    onValueChange = { birthdate = it },
                    label = { Text("생년월일 (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }

            item {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("별명") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }

            item {
                OutlinedTextField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = { Text("성별 (0: 남성, 1: 여성)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }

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
                        enabled = !isEmailVerified && !isLoading
                    )
                    Button(
                        onClick = {
                            if (!isIdChecked) {
                                errorMessage = "먼저 아이디 중복체크를 해주세요."
                                showErrorDialog = true
                                return@Button
                            }
                            if (email.isEmpty() || userId.isEmpty() || password.isEmpty() || nickname.isEmpty() || birthdate.isEmpty()) {
                                errorMessage = "모든 필드를 입력해주세요."
                                showErrorDialog = true
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    // Mock 모드 체크
                                    val response = if (RetrofitClient.USE_MOCK_MODE) {
                                        kotlinx.coroutines.delay(1000)
                                        sentCode = "123456" // Mock 인증 코드
                                        RetrofitClient.createMockResponse(
                                            success = true,
                                            message = "회원가입 요청이 완료되었습니다. 이메일을 확인하여 인증코드를 확인해주세요"
                                        )
                                    } else {
                                        RetrofitClient.apiService.signup(
                                            SignupRequest(
                                                login_id = userId,
                                                password = password,
                                                nickname = nickname,
                                                email = email,
                                                birth_date = birthdate,
                                                sex = gender.toIntOrNull() ?: 0
                                            )
                                        )
                                    }

                                    isLoading = false
                                    if (response.success) {
                                        showCodeInput = true
                                        remainingTime = 180
                                        if (RetrofitClient.USE_MOCK_MODE) {
                                            errorMessage = "테스트 모드: 인증코드는 123456 입니다"
                                            showErrorDialog = true
                                        }
                                    } else {
                                        errorMessage = response.message
                                        showErrorDialog = true
                                    }
                                } catch (e: java.net.UnknownHostException) {
                                    isLoading = false
                                    errorMessage = "서버에 연결할 수 없습니다.\n네트워크 연결을 확인해주세요."
                                    showErrorDialog = true
                                    android.util.Log.e("SignupScreen", "Network error: ${e.message}")
                                } catch (e: java.net.SocketTimeoutException) {
                                    isLoading = false
                                    errorMessage = "서버 응답 시간이 초과되었습니다."
                                    showErrorDialog = true
                                    android.util.Log.e("SignupScreen", "Timeout error: ${e.message}")
                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "오류가 발생했습니다: ${e.message}"
                                    showErrorDialog = true
                                    android.util.Log.e("SignupScreen", "Error: ${e.message}", e)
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
                            enabled = !isLoading
                        )
                        Button(
                            onClick = {
                                if (verificationCode.isEmpty()) {
                                    errorMessage = "인증코드를 입력해주세요."
                                    showErrorDialog = true
                                    return@Button
                                }
                                isLoading = true
                                scope.launch {
                                    try {
                                        // Mock 모드 체크
                                        val response = if (RetrofitClient.USE_MOCK_MODE) {
                                            kotlinx.coroutines.delay(800)
                                            if (verificationCode == sentCode) {
                                                RetrofitClient.createMockResponse(
                                                    success = true,
                                                    message = "회원가입이 완료되었습니다."
                                                )
                                            } else {
                                                RetrofitClient.createMockResponse(
                                                    success = false,
                                                    message = "인증코드가 일치하지 않습니다."
                                                )
                                            }
                                        } else {
                                            RetrofitClient.apiService.verifyEmail(
                                                EmailVerificationRequest(verificationCode)
                                            )
                                        }

                                        isLoading = false
                                        if (response.success && remainingTime > 0) {
                                            isEmailVerified = true
                                            remainingTime = 0
                                        } else {
                                            errorMessage = response.message
                                            showErrorDialog = true
                                        }
                                    } catch (e: java.net.UnknownHostException) {
                                        isLoading = false
                                        errorMessage = "서버에 연결할 수 없습니다.\n네트워크 연결을 확인해주세요."
                                        showErrorDialog = true
                                        android.util.Log.e("SignupScreen", "Network error: ${e.message}")
                                    } catch (e: java.net.SocketTimeoutException) {
                                        isLoading = false
                                        errorMessage = "서버 응답 시간이 초과되었습니다."
                                        showErrorDialog = true
                                        android.util.Log.e("SignupScreen", "Timeout error: ${e.message}")
                                    } catch (e: Exception) {
                                        isLoading = false
                                        errorMessage = "인증 코드 확인에 실패했습니다: ${e.message}"
                                        showErrorDialog = true
                                        android.util.Log.e("SignupScreen", "Error: ${e.message}", e)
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

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { showSuccessDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = isIdChecked && isEmailVerified && !isLoading
                ) {
                    Text("가입하기", fontSize = 18.sp)
                }
            }
        }
    }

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
    var sentCode by remember { mutableStateOf("") }
    var remainingTime by remember { mutableStateOf(0) }
    var foundId by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(remainingTime) {
        if (remainingTime > 0) {
            kotlinx.coroutines.delay(1000L)
            remainingTime--
        } else if (showCodeInput && !isEmailVerified) {
            sentCode = ""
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
                        isLoading = true
                        scope.launch {
                            try {
                                val response = RetrofitClient.apiService.findId(
                                    FindIdRequest(email)
                                )
                                isLoading = false
                                if (response.success) {
                                    showCodeInput = true
                                    remainingTime = 180
                                } else {
                                    errorMessage = response.message
                                    showErrorDialog = true
                                }
                            } catch (e: Exception) {
                                isLoading = false
                                errorMessage = "서버 연결에 실패했습니다."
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
                        enabled = !isLoading
                    )
                    Button(
                        onClick = {
                            isLoading = true
                            scope.launch {
                                try {
                                    val response = RetrofitClient.apiService.findIdVerify(
                                        EmailVerificationRequest(verificationCode)
                                    )
                                    isLoading = false
                                    if (response.success && remainingTime > 0) {
                                        isEmailVerified = true
                                        remainingTime = 0
                                        foundId = response.login_id ?: ""
                                        showResultDialog = true
                                    } else {
                                        errorMessage = response.message
                                        showErrorDialog = true
                                    }
                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "인증 코드 확인에 실패했습니다."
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
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showSentDialog by remember { mutableStateOf(false) }
    var isEmailVerified by remember { mutableStateOf(false) }
    var showCodeInput by remember { mutableStateOf(false) }
    var sentCode by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var remainingTime by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(remainingTime) {
        if (remainingTime > 0) {
            kotlinx.coroutines.delay(1000L)
            remainingTime--
        } else if (showCodeInput && !isEmailVerified) {
            sentCode = ""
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
                        isLoading = true
                        scope.launch {
                            try {
                                val response = RetrofitClient.apiService.requestPasswordReset(
                                    PasswordChangeRequest(loginId, email)
                                )
                                isLoading = false
                                if (response.success) {
                                    showCodeInput = true
                                    remainingTime = 180
                                } else {
                                    errorMessage = response.message
                                    showErrorDialog = true
                                }
                            } catch (e: Exception) {
                                isLoading = false
                                errorMessage = "서버 연결에 실패했습니다."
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
                        enabled = !isLoading
                    )
                    Button(
                        onClick = {
                            if (remainingTime > 0) {
                                isEmailVerified = true
                                remainingTime = 0
                            }
                        },
                        modifier = Modifier.height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen
                        ),
                        enabled = remainingTime > 0 && !isLoading
                    ) {
                        Text("확인")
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
                    } else {
                        isLoading = true
                        scope.launch {
                            try {
                                val response = RetrofitClient.apiService.confirmPasswordReset(
                                    PasswordConfirmRequest(newPassword, confirmPassword)
                                )
                                isLoading = false
                                if (response.success) {
                                    showSentDialog = true
                                } else {
                                    errorMessage = response.message
                                    showErrorDialog = true
                                }
                            } catch (e: Exception) {
                                isLoading = false
                                errorMessage = "비밀번호 변경에 실패했습니다."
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

    if (showSentDialog) {
        AlertDialog(
            onDismissRequest = { showSentDialog = false },
            title = { Text("비밀번호 변경 완료") },
            text = { Text("비밀번호가 성공적으로 변경되었습니다.") },
            confirmButton = {
                TextButton(onClick = {
                    showSentDialog = false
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
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                            Text("운동왕김철수님", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text("👤", fontSize = 56.sp)
                    }
                }
            }
        }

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
                        Text("1,500P", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text("💰", fontSize = 48.sp)
                }
            }
        }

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
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("✅ 앱 접속하기 +10P", fontSize = 14.sp, modifier = Modifier.padding(vertical = 4.dp))
                    Text("⬜ 임의 운동 2회 완료 +30P", fontSize = 14.sp, modifier = Modifier.padding(vertical = 4.dp))
                    Text("⬜ 서서하는 운동 1회 하기 +20P", fontSize = 14.sp, modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
fun ExerciseListTab(onExerciseClick: (String) -> Unit, onTabSelected: (Int) -> Unit) {
    var expandedCategory by remember { mutableStateOf<String?>(null) }

    val exercises = mapOf(
        "서서" to listOf(
            ExerciseItem("스쿼트", false, 0),
            ExerciseItem("런지", false, 0),
            ExerciseItem("스탠딩 크런치", true, 100)
        ),
        "앉아서" to listOf(
            ExerciseItem("시티드 트위스트", false, 0),
            ExerciseItem("레그 레이즈", true, 150),
            ExerciseItem("힙 리프트", false, 0)
        ),
        "누워서" to listOf(
            ExerciseItem("푸시업", false, 0),
            ExerciseItem("플랭크", true, 200),
            ExerciseItem("레그 레이즈", false, 0)
        )
    )

    val categoryEmojis = mapOf(
        "서서" to "🧍",
        "앉아서" to "🪑",
        "누워서" to "🛏️"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        exercises.forEach { (category, exerciseList) ->
            item {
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
                                    when(category) {
                                        "서서" -> AccentOrange.copy(alpha = 0.15f)
                                        "앉아서" -> AccentGreen.copy(alpha = 0.15f)
                                        else -> PrimaryBlue.copy(alpha = 0.15f)
                                    }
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
                                    color = when(category) {
                                        "서서" -> AccentOrange
                                        "앉아서" -> AccentGreen
                                        else -> PrimaryBlue
                                    }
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
                                items(exerciseList) { exercise ->
                                    Card(
                                        onClick = {
                                            if (exercise.locked) {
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
                                            containerColor = if (exercise.locked)
                                                Color.Gray.copy(alpha = 0.3f)
                                            else
                                                when(category) {
                                                    "서서" -> AccentOrange.copy(alpha = 0.2f)
                                                    "앉아서" -> AccentGreen.copy(alpha = 0.2f)
                                                    else -> PrimaryBlue.copy(alpha = 0.2f)
                                                }
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                if (exercise.locked) {
                                                    Text("🔒", fontSize = 36.sp)
                                                    Text(
                                                        "${exercise.cost}P",
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AccentOrange
                                                    )
                                                }
                                                Text(
                                                    exercise.name,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (exercise.locked) Color.Gray else Color.Black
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
        ExerciseRecord("서서", "스쿼트", 30, "15분", 85, "2024.12.10 14:30", hasVideo = true),
        ExerciseRecord("서서", "스쿼트", 28, "14분", 82, "2024.12.08 16:20", hasVideo = true),
        ExerciseRecord("서서", "스쿼트", 35, "16분", 88, "2024.12.05 10:15", hasVideo = true),
        ExerciseRecord("서서", "런지", 25, "12분", 88, "2024.12.09 10:20", hasVideo = true),
        ExerciseRecord("누워서", "플랭크", 15, "8분", 95, "2024.12.07 09:15", hasVideo = true),
        ExerciseRecord("누워서", "플랭크", 18, "9분", 92, "2024.12.03 14:30", hasVideo = true)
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

    val lockedExercises = listOf(
        ExerciseItem("스탠딩 크런치", true, 100),
        ExerciseItem("레그 레이즈", true, 150),
        ExerciseItem("플랭크", true, 200)
    )

    val mileageHistoryList = listOf(
        MileageHistory("2024.12.01", 50, "획득", "운동 완료"),
        MileageHistory("2024.12.03", 50, "획득", "운동 완료"),
        MileageHistory("2024.12.05", -100, "사용", "스탠딩 크런치 해금"),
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
                    Text("1,500P", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Text("해금 가능한 운동", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(lockedExercises) { exercise ->
                Card(
                    onClick = {
                        selectedExercise = exercise.name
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
                        Text("${exercise.cost}P", fontSize = 20.sp, color = AccentOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { showHistoryDialog = true },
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
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mileageHistoryList) { history ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(history.date, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(history.description, fontSize = 12.sp, color = Color.Gray)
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
            text = { Text("$selectedExercise 운동을 해금하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = {
                    showUnlockDialog = false
                    onExerciseClick(selectedExercise)
                }) {
                    Text("해금")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnlockDialog = false }) {
                    Text("취소")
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
        ExerciseRecord("서서", "스쿼트", 30, "15분", 85, "2024.12.10 14:30", hasVideo = true),
        ExerciseRecord("누워서", "푸시업", 20, "10분", 90, "2024.12.10 15:00", hasVideo = false),
        ExerciseRecord("서서", "런지", 25, "12분", 88, "2024.12.09 10:20", hasVideo = true),
        ExerciseRecord("앉아서", "시티드 트위스트", 40, "18분", 82, "2024.12.08 16:45", hasVideo = false),
        ExerciseRecord("누워서", "플랭크", 15, "8분", 95, "2024.12.07 09:15", hasVideo = true)
    )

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
                        listOf("전체", "스쿼트", "푸시업", "런지").forEach { exercise ->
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
                                val response = RetrofitClient.apiService.logout()
                                isLoading = false
                                showLogoutDialog = false
                                if (response.success) {
                                    showLogoutSuccessDialog = true
                                }
                            } catch (e: Exception) {
                                isLoading = false
                                showLogoutDialog = false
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
        var dontShowAgain by remember { mutableStateOf(false) }
        val pagerState = rememberPagerState(pageCount = { 3 })

        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = { Text("앱 사용 가이드") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) { page ->
                        Card(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = when(page) {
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
                                    text = when(page) {
                                        0 -> "가이드 페이지 1\n\n앱 사용법을 \n안내합니다"
                                        1 -> "가이드 페이지 2\n\n운동 방법을\n설명합니다"
                                        else -> "가이드 페이지 3\n\n마일리지 사용법"
                                    },
                                    fontSize = 18.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(3) { index ->
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (pagerState.currentPage == index) PrimaryBlue
                                        else Color.Gray.copy(alpha = 0.3f)
                                    )
                            )
                        }
                    }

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
                            text = when(exerciseName) {
                                "스쿼트" -> "🏋️"
                                "푸시업" -> "💪"
                                "플랭크" -> "🦵"
                                else -> "🏃"
                            },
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
                    val description = when(exerciseName) {
                        "스쿼트" -> """
                            스쿼트는 하체 근력을 강화하는 대표적인 운동입니다.
                            
                            ✓ 주요 효과:
                            - 대퇴사두근, 햄스트링 강화
                            - 코어 근육 발달
                            - 균형 감각 향상
                            
                            ✓ 운동 방법:
                            1. 어깨 너비로 발을 벌립니다
                            2. 엉덩이를 뒤로 빼며 무릎을 구부립니다
                            3. 허벅지가 바닥과 평행할 때까지 내려갑니다
                            4. 천천히 일어섭니다
                        """.trimIndent()
                        "푸시업" -> """
                            푸시업은 상체 근력을 키우는 기본 운동입니다.
                            
                            ✓ 주요 효과:
                            - 가슴, 어깨, 삼두근 강화
                            - 코어 안정성 향상
                            - 상체 균형 발달
                            
                            ✓ 운동 방법:
                            1. 플랭크 자세로 시작합니다
                            2. 팔꿈치를 구부려 몸을 낮춥니다
                            3. 가슴이 바닥에 닿을 듯 내려갑니다
                            4. 팔을 펴며 올라옵니다
                        """.trimIndent()
                        "플랭크" -> """
                            플랭크는 코어 근력을 키우는 운동입니다.
                            
                            ✓ 주요 효과:
                            - 복근, 허리 근육 강화
                            - 자세 교정
                            - 코어 안정성 향상
                            
                            ✓ 운동 방법:
                            1. 팔꿈치로 바닥을 지탱합니다
                            2. 몸을 일직선으로 유지합니다
                            3. 복부에 힘을 줍니다
                            4. 자세를 유지합니다
                        """.trimIndent()
                        else -> "운동 설명이 없습니다."
                    }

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

@Preview(showBackground = true)
@Composable
fun PreviewStartScreen() {
    MaterialTheme {
        StartScreen(onLogin = {}, onSignup = {}, onFindId = {}, onChangePassword = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewStartScreenLoginFail() {
    MaterialTheme {
        var showLoginFailDialog by remember { mutableStateOf(true) }

        Box(modifier = Modifier.fillMaxSize()) {
            StartScreen(onLogin = {}, onSignup = {}, onFindId = {}, onChangePassword = {})

            if (showLoginFailDialog) {
                AlertDialog(
                    onDismissRequest = { showLoginFailDialog = false },
                    title = { Text("로그인 실패") },
                    text = { Text("아이디 또는 비밀번호를 확인해주세요.") },
                    confirmButton = {
                        TextButton(onClick = { showLoginFailDialog = false }) {
                            Text("확인")
                        }
                    }
                )
            }
        }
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
            exerciseName = "스쿼트",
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
            exerciseName = "스쿼트",
            onBack = {},
            onVideoSelected = {}
        )
    }
}