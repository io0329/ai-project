package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController // ⭐️ 1. Import
import com.example.myapplication.navigation.AppNavHost     // ⭐️ 2. Import (FitnessApp 아님)
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme { // (테마 이름은 실제 프로젝트에 맞게 확인)

                // 3. NavController 생성
                val navController = rememberNavController()

                // 4. ⭐️ AppNavHost 호출 (오류가 나는 FitnessApp() 대신)
                AppNavHost(navController = navController)
            }
        }
    }
}