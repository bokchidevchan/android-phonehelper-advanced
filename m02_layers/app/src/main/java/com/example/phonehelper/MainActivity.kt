package com.example.phonehelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.phonehelper.ui.HelperScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint  // 이 Activity 안에서 Hilt가 만든 객체를 쓸 수 있습니다
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { HelperScreen() } }
    }
}
