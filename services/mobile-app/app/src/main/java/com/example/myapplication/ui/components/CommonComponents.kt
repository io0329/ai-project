package com.example.myapplication.ui.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*

@Composable
fun DatePickerDialog(
    activity: Activity, // ⭐️ 2. Activity 파라미터를 맨 위에 추가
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
                                            .clickable(
                                                onClick = { year = y },
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() }
                                            )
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
                                            .clickable(
                                                onClick = { month = m },
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() }
                                            )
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
                                            .clickable(
                                                onClick = { day = d },
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() }
                                            )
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