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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// 문제 세 개를 일부러 심어 둔 화면: 멈춤(ANR), 메모리 누수, 불필요한 다시 그리기
@AndroidEntryPoint
class LabActivity : ComponentActivity() {
    @Inject lateinit var hub: TickHub
    private val tick = mutableIntStateOf(0)
    private val listener = TickHub.Listener { tick.intValue = it }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hub.addListener(listener)
        setContent { MaterialTheme { LabScreen(tick.intValue, onReport = ::makeReport) } }
    }

    override fun onStop() {
        super.onStop()
        if (isFinishing) hub.removeListener(listener)
    }

    private fun makeReport() {
        val report = readBigLog()
        Log.d("Lab", "보고서 $report")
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
        LabRow("화면", tagsOf("화면"))
        LabRow("배터리", tagsOf("배터리"))
        LabRow("저장 공간", tagsOf("저장 공간"))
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
