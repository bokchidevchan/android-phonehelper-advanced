package com.example.phonehelper

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

// 화면이 없어도 살아 있는 재생기의 집. 알림과 포그라운드 전환은 MediaSessionService가 합니다
class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        Log.d("Player", "PlaybackService onCreate")
        val audio = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audio, true)  // true: 다른 앱이 소리를 내면 알아서 멈추거나 줄임
            .setHandleAudioBecomingNoisy(true)  // 이어폰이 빠지면 멈춤
            .build()
        player.setMediaItems(playlist())
        player.prepare()
        session = MediaSession.Builder(this, player).build()
    }

    // 화면(MediaController)이나 시스템이 연결을 요청하면 세션을 건넵니다
    override fun onGetSession(info: MediaSession.ControllerInfo): MediaSession? = session

    // 최근 앱 목록에서 밀어 없앴을 때. 재생 중이 아니면 서비스도 끝냅니다
    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = session?.player
        if (player == null || !player.isPlaying) stopSelf()
    }

    override fun onDestroy() {
        Log.d("Player", "PlaybackService onDestroy")
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }

    private fun playlist() = listOf(
        "아침" to R.raw.song_morning, "도로" to R.raw.song_road, "밤" to R.raw.song_night,
    ).map { (title, res) ->
        MediaItem.Builder()
            .setUri(Uri.parse("android.resource://$packageName/$res"))
            .setMediaMetadata(MediaMetadata.Builder().setTitle(title).build())
            .build()
    }
}
