package com.example.phonehelper

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlin.concurrent.thread

// Hilt가 객체를 만들고 보관하는 출발점
@HiltAndroidApp
class HelperApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // 파일을 읽는 일이라 메인 스레드에서 하지 않습니다
        thread { logLastAnr(this) }
    }
}
