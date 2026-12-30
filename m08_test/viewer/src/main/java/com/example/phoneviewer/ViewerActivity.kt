package com.example.phoneviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class ViewerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ViewerScreen() } }
    }
}

@Composable
fun ViewerScreen() {
    val context = LocalContext.current.applicationContext
    val list by remember { favorites(context) }.collectAsStateWithLifecycle(emptyList())
    // 조회는 화면이 다시 보일 때 새로 하면 되지만, 방송은 지나가면 끝이라 뒤에 있을 때도 받습니다
    val change by remember { changes(context) }.collectAsState("아직 없음")
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Text("즐겨찾기 뷰어", style = MaterialTheme.typography.headlineSmall)
        Text("마지막 방송: $change")
        val names = list
        if (names == null) {
            Text("조회할 수 없습니다. 내 폰 도우미를 설치한 뒤 뷰어를 다시 실행하세요", Modifier.padding(top = 16.dp))
        } else {
            Text("조회한 즐겨찾기 ${names.size}개", Modifier.padding(top = 16.dp))
            names.forEach { Text(it) }
        }
    }
}
