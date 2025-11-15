package com.example.myapplication.ui.screens.auth
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.text.ifEmpty
import androidx.compose.material3.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.ui.components.DatePickerDialog
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar

// ⭐️ SharedPreferences 키 상수
private const val PREFS_NAME = "PerfectFitPrefs"
private const val KEY_USER_ID_PREFIX = "has_logged_in_"

// ⭐️ 최초 로그인 체크 함수
private fun isFirstLogin(context: Context, userId: String): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return !prefs.getBoolean(KEY_USER_ID_PREFIX + userId, false)
}

// ⭐️ 로그인 완료 후 호출하는 함수
private fun markUserAsLoggedIn(context: Context, userId: String) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putBoolean(KEY_USER_ID_PREFIX + userId, true).apply()
}

@Composable
fun StartScreen(
    onLogin: (isFirstLogin: Boolean) -> Unit,  // ⭐️ 최초 로그인 여부 전달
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
    var isFirstTimeLogin by remember { mutableStateOf(false) }  // ⭐️ 최초 로그인 여부 저장
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }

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
                                            val mockResponse = RetrofitClient.createMockLoginResponse(success = true)
                                            RetrofitClient.accessToken = mockResponse.data?.accessToken
                                            mockResponse
                                        } else {
                                            val response = RetrofitClient.apiService.login(LoginRequest(id, password))

                                            Log.d("Login", "=== 로그인 응답 ===")
                                            Log.d("Login", "success: ${response.success}")
                                            Log.d("Login", "data: ${response.data}")

                                            if (response.success && response.data != null) {
                                                val token = response.data.accessToken
                                                RetrofitClient.accessToken = token

                                                Log.d("Login", "✅ 토큰 저장됨: ${token.take(20)}...")
                                                Log.d("Login", "✅ RetrofitClient.accessToken: ${RetrofitClient.accessToken?.take(20)}...")
                                            } else {
                                                Log.e("Login", "❌ 로그인 실패: ${response.message}")
                                            }

                                            response
                                        }

                                        isLoading = false
                                        if (response.success) {
                                            // ⭐️ 최초 로그인 체크
                                            isFirstTimeLogin = isFirstLogin(context, id)

                                            // ⭐️ 로그인 완료 마킹
                                            markUserAsLoggedIn(context, id)

                                            Log.d("Login", "✅ 최초 로그인 여부: $isFirstTimeLogin")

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
            text = {
                Text(
                    if (isFirstTimeLogin) "로그인에 성공했습니다.\n앱 사용법을 안내해드리겠습니다."
                    else "로그인에 성공했습니다."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLoginDialog = false
                    onLogin(isFirstTimeLogin)  // ⭐️ 최초 로그인 여부 전달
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
                    onValueChange = { /* readOnly */ },
                    label = { Text("생년월일") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            // ⭐️ 1. indication을 null로 변경하여 리플 효과 제거
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            showDatePicker = true
                        },
                    enabled = true,
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Text("📅")
                        }
                    }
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
        // ⭐️ 1. 현재 Context에서 Activity를 찾음
        val activity = LocalContext.current.findActivity()

        if (activity != null) {
            DatePickerDialog(
                activity = activity, // ⭐️ 2. 찾은 Activity를 전달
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
        } else {
            // ⭐️ 3. Activity를 못 찾으면 다이얼로그를 닫음
            showDatePicker = false
        }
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
                                    "${remainingTime / 60}:${
                                        String.format(
                                            "%02d",
                                            remainingTime % 60
                                        )
                                    }",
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
                                        RetrofitClient.createMockFindIdVerifyResponse(  // ✅ 새 함수 사용
                                            success = true,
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
                                        foundId = response.loginId  // ✅ 직접 접근

                                        if (foundId.isEmpty()) {
                                            errorMessage = "아이디를 찾을 수 없습니다."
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
                                        RetrofitClient.createMockResponse<Unit>(
                                            success = true,
                                            message = "이메일 인증이 완료되었습니다."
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
                                        }
                                    else {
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

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

