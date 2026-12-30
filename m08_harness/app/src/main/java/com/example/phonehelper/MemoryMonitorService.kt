package com.example.phonehelper

import android.app.ActivityManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Process
import android.os.RemoteCallbackList
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// 매니페스트의 android:process=":remote" 때문에 앱과 다른 프로세스에서 돕니다
class MemoryMonitorService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // 다른 프로세스의 콜백 목록. 상대 프로세스가 죽으면 알아서 빼 줍니다
    private val callbacks = RemoteCallbackList<IMemoryCallback>()

    // 이 안의 함수는 Binder 스레드에서 불립니다(메인 스레드가 아님)
    private val binder = object : IMemoryMonitor.Stub() {
        override fun getPid(): Int = Process.myPid()
        override fun register(callback: IMemoryCallback) { callbacks.register(callback) }
        override fun unregister(callback: IMemoryCallback) { callbacks.unregister(callback) }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("Ipc", "서비스 onCreate, pid=${Process.myPid()}")
        scope.launch {
            while (true) {
                send(usedPercent())
                delay(1000)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    private fun send(percent: Int) {
        val n = callbacks.beginBroadcast()
        for (i in 0 until n) {
            // 부르는 순간 상대가 죽었을 수 있어 실패를 잡습니다
            runCatching { callbacks.getBroadcastItem(i).onMemory(percent) }
        }
        callbacks.finishBroadcast()
    }

    private fun usedPercent(): Int {
        val info = ActivityManager.MemoryInfo()
        getSystemService(ActivityManager::class.java).getMemoryInfo(info)
        return ((info.totalMem - info.availMem) * 100 / info.totalMem).toInt()
    }

    override fun onDestroy() {
        scope.cancel()
        callbacks.kill()
        super.onDestroy()
    }
}
