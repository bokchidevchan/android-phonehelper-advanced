package com.example.phonehelper

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log

// 시스템이 남긴 "앱이 끝난 이유" 기록에서 가장 최근 ANR을 찾아, 메인 스레드가 멈춘 위치를 Logcat에 남깁니다
fun logLastAnr(context: Context) {
    if (Build.VERSION.SDK_INT < 30) return
    if (Application.getProcessName() != context.packageName) return  // :remote 프로세스에서는 하지 않습니다
    val manager = context.getSystemService(ActivityManager::class.java)
    // ANR을 겪은 프로세스는 나중에 다른 이유로 끝나도 스레드 기록(트레이스)이 남습니다. "main" 스레드가 있는 것만 봅니다
    val trace = manager.getHistoricalProcessExitReasons(null, 0, 10)
        .mapNotNull { info -> info.traceInputStream?.bufferedReader()?.use { it.readText() } }
        .firstOrNull { "\"main\"" in it } ?: return
    Log.d("ExitLog", "지난 ANR의 메인 스레드")
    trace.substringAfter("\"main\"", "").substringBefore("\n\n").lineSequence()
        .map { it.trim() }.filter { it.startsWith("at ") }.take(12)
        .forEach { Log.d("ExitLog", it) }
}
