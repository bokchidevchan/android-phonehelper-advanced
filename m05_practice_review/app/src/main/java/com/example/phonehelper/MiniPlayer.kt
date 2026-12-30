package com.example.phonehelper

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun MiniPlayer(vm: PlayerViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    MiniPlayerContent(state, vm::onEvent)
}

@Composable
fun MiniPlayerContent(state: PlayerState, onEvent: (PlayerEvent) -> Unit) {
    Surface(tonalElevation = 3.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (state.connected) state.title else "연결 중...", Modifier.weight(1f))
            Button(
                onClick = { onEvent(PlayerEvent.NextClicked) },
                enabled = state.connected,
            ) { Text("다음") }
            Button(
                onClick = { onEvent(PlayerEvent.PlayPauseClicked) },
                enabled = state.connected,
            ) { Text(if (state.isPlaying) "일시정지" else "재생") }
        }
    }
}
