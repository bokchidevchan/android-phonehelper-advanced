package com.example.phonehelper

import android.os.Process
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class StatusViewModel @Inject constructor(client: MemoryMonitorClient) : ViewModel() {
    // 화면이 안 보인 지 5초가 지나면 모으기를 멈추고, 그때 awaitClose가 돕니다
    // 뒤로 나가면 ViewModel이 지워지므로 기다리지 않고 바로 돕니다
    val memory: StateFlow<RemoteMemory> = client.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemoteMemory.Connecting)
}

@Composable
fun StatusScreen(onBack: () -> Unit, vm: StatusViewModel = hiltViewModel()) {
    val memory by vm.memory.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("뒤로") }
        Text("기기 상태", style = MaterialTheme.typography.headlineSmall)
        Text("앱 프로세스 pid ${Process.myPid()}")
        when (val m = memory) {
            RemoteMemory.Connecting -> Text("원격 서비스에 연결 중...")
            RemoteMemory.Disconnected -> Text("원격 서비스 연결 끊김")
            is RemoteMemory.Connected -> {
                Text("원격 프로세스 pid ${m.pid}")
                Text("메모리 사용 ${m.usedPercent?.let { "$it%" } ?: "기다리는 중"}")
            }
        }
    }
}
