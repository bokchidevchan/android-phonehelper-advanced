package com.example.phonehelper

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// 심어 둔 문제 세 개를 모두 고친 화면
@AndroidEntryPoint
class LabActivity : ComponentActivity() {
    @Inject lateinit var hub: TickHub
    private val tick = mutableIntStateOf(0)
    private val listener = TickHub.Listener { tick.intValue = it }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hub.observe(this, listener)  // 해제 조건을 따로 적지 않아도 됩니다
        setContent { MaterialTheme { LabScreen(tick.intValue, onReport = ::makeReport) } }
    }

    private fun makeReport() {
        lifecycleScope.launch {
            val report = withContext(Dispatchers.IO) { readBigLog() }  // 메인 스레드는 비워 둡니다
            Log.d("Lab", "보고서 $report")
        }
    }
}

// 큰 파일을 읽는 일을 흉내 냅니다. 20초 걸립니다
fun readBigLog(): String {
    Thread.sleep(20_000)
    return "완료"
}

@Composable
fun LabScreen(tick: Int, onReport: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Text("진단 실습", style = MaterialTheme.typography.headlineSmall)
        Text("켜진 지 ${tick}초")
        Button(onClick = onReport) { Text("보고서 만들기") }
        // 목록을 한 번만 만들어 기억해 두면 값이 그대로라 LabRow를 건너뜁니다
        for (name in listOf("화면", "배터리", "저장 공간")) {
            LabRow(name, remember(name) { tagsOf(name) })
        }
    }
}

// 부를 때마다 새 목록을 만듭니다
fun tagsOf(name: String): List<String> =
    if (name == "저장 공간") listOf("주의", "점검 1월") else listOf("정상", "점검 5월")

@Composable
fun LabRow(name: String, tags: List<String>) {
    SideEffect { Log.d("Recompose", "LabRow $name 다시 그림") }
    Text("$name  ${tags.joinToString(", ")}", Modifier.padding(vertical = 8.dp))
}
