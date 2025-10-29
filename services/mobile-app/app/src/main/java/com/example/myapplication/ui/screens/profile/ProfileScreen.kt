package com.example.myapplication.ui.screens.profile

import com.example.myapplication.data.*
import com.example.myapplication.network.RetrofitClient
import androidx.compose.foundation.background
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.navigation.HomeScreen
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch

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