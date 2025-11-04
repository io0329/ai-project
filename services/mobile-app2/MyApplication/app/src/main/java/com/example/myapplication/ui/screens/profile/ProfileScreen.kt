package com.example.myapplication.ui.screens.profile

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch
import java.util.*

@Composable
fun ProfileTab(onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // 상태 관리 - ✅ UserInfo로 변경
    var userInfo by remember { mutableStateOf<UserInfo?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // 다이얼로그 상태
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showLogoutSuccessDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showInquiryMenuDialog by remember { mutableStateOf(false) }
    var showInquiryWriteDialog by remember { mutableStateOf(false) }
    var showInquiryListDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    // 수정 관련
    var editingField by remember { mutableStateOf("") }
    var editValue by remember { mutableStateOf("") }
    var editSexValue by remember { mutableStateOf(0) }

    // 문의사항 작성
    var inquiryTitle by remember { mutableStateOf("") }
    var inquiryContent by remember { mutableStateOf("") }
    var inquiryType by remember { mutableStateOf("QNA") }

    // 문의사항 내역
    var inquiries by remember { mutableStateOf<List<InquiryItem>>(emptyList()) }

    // 초기 데이터 로드 - ✅ 수정
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val token = RetrofitClient.accessToken ?: ""
                val response = RetrofitClient.apiService.getUserInfo("Bearer $token")

                // ✅ response.userInfo로 직접 접근
                if (response.success && response.userInfo != null) {
                    userInfo = response.userInfo
                }
                isLoading = false
            } catch (e: retrofit2.HttpException) {
                isLoading = false
                if (e.code() == 403 || e.code() == 401) {
                    android.util.Log.w("ProfileTab", "⚠️ 인증 에러")
                }
            } catch (e: Exception) {
                isLoading = false
                android.util.Log.e("ProfileTab", "사용자 정보 로드 실패", e)
            }
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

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
                        // 아이디
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("아이디", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    userInfo?.loginId ?: "",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Divider()

                        // 생년월일
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("생년월일", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    userInfo?.birthDate ?: "",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = {
                                editingField = "생년월일"
                                editValue = userInfo?.birthDate ?: ""
                                showEditDialog = true
                            }) {
                                Text("수정", fontSize = 14.sp, color = PrimaryBlue)
                            }
                        }

                        Divider()

                        // 별명
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("별명", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    userInfo?.nickname ?: "",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = {
                                editingField = "별명"
                                editValue = userInfo?.nickname ?: ""
                                showEditDialog = true
                            }) {
                                Text("수정", fontSize = 14.sp, color = PrimaryBlue)
                            }
                        }

                        Divider()

                        // 성별
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("성별", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    if (userInfo?.sex == 1) "남성" else "여성",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = {
                                editingField = "성별"
                                editSexValue = userInfo?.sex ?: 0
                                showEditDialog = true
                            }) {
                                Text("수정", fontSize = 14.sp, color = PrimaryBlue)
                            }
                        }

                        Divider()

                        // 이메일
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("이메일", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    userInfo?.email ?: "미등록",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Divider()

                        // 마일리지
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("보유 마일리지", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    "${userInfo?.balanceMileage ?: 0} P",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { showInquiryMenuDialog = true },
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

    // 로그아웃 다이얼로그
    if (showLogoutDialog) {
        var isLoggingOut by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("로그아웃") },
            text = { Text("로그아웃 하시겠습니까?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        isLoggingOut = true
                        scope.launch {
                            try {
                                val token = RetrofitClient.accessToken ?: ""
                                val response = RetrofitClient.apiService.logout("Bearer $token")

                                isLoggingOut = false
                                showLogoutDialog = false
                                if (response.success) {
                                    RetrofitClient.accessToken = null
                                    showLogoutSuccessDialog = true
                                }
                            } catch (e: Exception) {
                                isLoggingOut = false
                                showLogoutDialog = false
                                RetrofitClient.accessToken = null
                                showLogoutSuccessDialog = true
                            }
                        }
                    },
                    enabled = !isLoggingOut
                ) {
                    if (isLoggingOut) {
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
                    enabled = !isLoggingOut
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

    // 수정 다이얼로그
    if (showEditDialog) {
        when (editingField) {
            "생년월일" -> {
                LaunchedEffect(Unit) {
                    val calendar = Calendar.getInstance()
                    val currentDate = userInfo?.birthDate?.split("-") ?: listOf("2000", "1", "1")
                    calendar.set(
                        currentDate[0].toIntOrNull() ?: 2000,
                        (currentDate[1].toIntOrNull() ?: 1) - 1,
                        currentDate[2].toIntOrNull() ?: 1
                    )

                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day)
                            scope.launch {
                                try {
                                    val token = RetrofitClient.accessToken ?: ""
                                    val response = RetrofitClient.apiService.updateUserInfo(
                                        "Bearer $token",
                                        UpdateUserInfoRequestDto(birthDate = selectedDate)
                                    )

                                    if (response.success && response.updatedUserInfo != null) {
                                        val updated = response.updatedUserInfo
                                        userInfo = userInfo?.copy(
                                            birthDate = updated.birthDate,
                                            balanceMileage = updated.balanceMileage
                                        )
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("ProfileTab", "생년월일 수정 실패", e)
                                }
                            }
                            showEditDialog = false
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).apply {
                        setOnCancelListener { showEditDialog = false }
                        show()
                    }
                }
            }
            "별명" -> {
                AlertDialog(
                    onDismissRequest = { showEditDialog = false },
                    title = { Text("별명 수정") },
                    text = {
                        Column {
                            Text("새로운 별명을 입력하세요")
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
                            scope.launch {
                                try {
                                    val token = RetrofitClient.accessToken ?: ""
                                    val response = RetrofitClient.apiService.updateUserInfo(
                                        "Bearer $token",
                                        UpdateUserInfoRequestDto(nickname = editValue)
                                    )

                                    if (response.success && response.updatedUserInfo != null) {
                                        userInfo = userInfo?.copy(
                                            nickname = response.updatedUserInfo.nickname
                                        )
                                    }
                                    showEditDialog = false
                                } catch (e: Exception) {
                                    android.util.Log.e("ProfileTab", "별명 수정 실패", e)
                                    showEditDialog = false
                                }
                            }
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
            "성별" -> {
                AlertDialog(
                    onDismissRequest = { showEditDialog = false },
                    title = { Text("성별 수정") },
                    text = {
                        Column {
                            Text("성별을 선택하세요")
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { editSexValue = 1 },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (editSexValue == 1) PrimaryBlue else MediumGray
                                    )
                                ) {
                                    Text("남성")
                                }
                                Button(
                                    onClick = { editSexValue = 0 },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (editSexValue == 0) PrimaryBlue else MediumGray
                                    )
                                ) {
                                    Text("여성")
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            scope.launch {
                                try {
                                    val token = RetrofitClient.accessToken ?: ""
                                    val response = RetrofitClient.apiService.updateUserInfo(
                                        "Bearer $token",
                                        UpdateUserInfoRequestDto(sex = editSexValue)
                                    )

                                    if (response.success && response.updatedUserInfo != null) {
                                        userInfo = userInfo?.copy(sex = response.updatedUserInfo.sex)
                                    }
                                    showEditDialog = false
                                } catch (e: Exception) {
                                    android.util.Log.e("ProfileTab", "성별 수정 실패", e)
                                    showEditDialog = false
                                }
                            }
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
        }
    }

    // 문의사항 메뉴 다이얼로그
    if (showInquiryMenuDialog) {
        AlertDialog(
            onDismissRequest = { showInquiryMenuDialog = false },
            title = { Text("문의사항") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            showInquiryMenuDialog = false
                            showInquiryWriteDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("문의사항 작성")
                    }
                    Button(
                        onClick = {
                            showInquiryMenuDialog = false
                            scope.launch {
                                try {
                                    val token = RetrofitClient.accessToken ?: ""
                                    val response = RetrofitClient.apiService.getInquiries("Bearer $token")

                                    if (response.success && response.data != null) {
                                        inquiries = response.data.inquiries
                                        showInquiryListDialog = true
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("ProfileTab", "문의사항 로드 실패", e)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                    ) {
                        Text("문의사항 내역")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInquiryMenuDialog = false }) {
                    Text("닫기")
                }
            }
        )
    }

    // 문의사항 작성 다이얼로그
    if (showInquiryWriteDialog) {
        AlertDialog(
            onDismissRequest = { showInquiryWriteDialog = false },
            title = { Text("문의사항 작성") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("문의 유형", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("QNA", "REPORT", "FEEDBACK").forEach { type ->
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
                    scope.launch {
                        try {
                            val token = RetrofitClient.accessToken ?: ""
                            val request = CreateInquiryRequestDto(
                                category = inquiryType,
                                title = inquiryTitle,
                                content = inquiryContent
                            )
                            val response = RetrofitClient.apiService.createInquiry(
                                "Bearer $token",
                                request
                            )

                            if (response.success) {
                                inquiryTitle = ""
                                inquiryContent = ""
                                inquiryType = "QNA"
                            }
                            showInquiryWriteDialog = false
                        } catch (e: Exception) {
                            android.util.Log.e("ProfileTab", "문의사항 작성 실패", e)
                            showInquiryWriteDialog = false
                        }
                    }
                }) {
                    Text("전송")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInquiryWriteDialog = false }) {
                    Text("취소")
                }
            }
        )
    }

    // 문의사항 내역 다이얼로그
    if (showInquiryListDialog) {
        AlertDialog(
            onDismissRequest = { showInquiryListDialog = false },
            title = { Text("문의사항 내역") },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(inquiries) { inquiry ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        inquiry.category,
                                        fontSize = 12.sp,
                                        color = PrimaryBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        inquiry.status,
                                        fontSize = 12.sp,
                                        color = if (inquiry.status == "답변 완료") AccentGreen else AccentOrange
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    inquiry.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    inquiry.createdAt,
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInquiryListDialog = false }) {
                    Text("닫기")
                }
            }
        )
    }

    // 회원탈퇴 다이얼로그
    if (showWithdrawDialog) {
        var isWithdrawing by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("회원탈퇴") },
            text = { Text("정말로 탈퇴하시겠습니까?\n탈퇴 시 모든 데이터가 삭제됩니다.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        isWithdrawing = true
                        scope.launch {
                            try {
                                val token = RetrofitClient.accessToken ?: ""
                                val response = RetrofitClient.apiService.deleteAccount("Bearer $token")

                                isWithdrawing = false
                                showWithdrawDialog = false
                                if (response.success) {
                                    RetrofitClient.accessToken = null
                                    onLogout()
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("ProfileTab", "회원탈퇴 실패", e)
                                isWithdrawing = false
                                showWithdrawDialog = false
                            }
                        }
                    },
                    enabled = !isWithdrawing
                ) {
                    if (isWithdrawing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("탈퇴", color = Color.Red)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showWithdrawDialog = false },
                    enabled = !isWithdrawing
                ) {
                    Text("취소")
                }
            }
        )
    }
}