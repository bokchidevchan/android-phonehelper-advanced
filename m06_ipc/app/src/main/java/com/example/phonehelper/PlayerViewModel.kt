package com.example.phonehelper

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlayerState(
    val connected: Boolean = false,
    val title: String = "",
    val isPlaying: Boolean = false,
    val hasNext: Boolean = false,
)

sealed interface PlayerEvent {
    data object PlayPauseClicked : PlayerEvent
    data object NextClicked : PlayerEvent
}

@HiltViewModel
class PlayerViewModel @Inject constructor(
    @ApplicationContext context: Context,
) : ViewModel() {
    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    // 서비스에 연결하는 일은 시간이 걸려서 "나중에 올 결과"(Future)로 받습니다
    private val future = MediaController.Builder(
        context, SessionToken(context, ComponentName(context, PlaybackService::class.java)),
    ).buildAsync()
    private var controller: MediaController? = null

    // 알림에서 눌러도, 앱에서 눌러도 플레이어가 바뀌면 여기로 옵니다
    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = update(player)
    }

    init {
        future.addListener({
            try {
                controller = future.get().also {
                    it.addListener(listener)
                    update(it)
                }
            } catch (e: Exception) {
                Log.w("Player", "재생 서비스 연결 실패", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun onEvent(event: PlayerEvent) {
        val player = controller ?: return
        when (event) {
            PlayerEvent.PlayPauseClicked -> if (player.isPlaying) player.pause() else player.play()
            PlayerEvent.NextClicked -> player.seekToNextMediaItem()
        }
    }

    private fun update(player: Player) {
        _state.value = PlayerState(
            connected = true,
            title = player.mediaMetadata.title?.toString().orEmpty(),
            isPlaying = player.isPlaying,
            hasNext = player.hasNextMediaItem(),
        )
    }

    override fun onCleared() {
        controller?.removeListener(listener)
        MediaController.releaseFuture(future)  // 연결을 놓아야 서비스가 끝날 수 있습니다
    }
}
