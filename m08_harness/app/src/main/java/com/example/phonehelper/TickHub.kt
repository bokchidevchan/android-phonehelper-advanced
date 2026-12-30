package com.example.phonehelper

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// 앱이 사는 동안 하나만 있는 알림 센터. 1초마다 등록된 리스너를 부릅니다
class TickHub(scope: CoroutineScope) {
    fun interface Listener { fun onTick(tick: Int) }

    private val listeners = mutableListOf<Listener>()
    val listenerCount: Int get() = listeners.size

    init {
        scope.launch {
            var tick = 0
            while (true) {
                delay(1000)
                tick++
                listeners.toList().forEach { it.onTick(tick) }
            }
        }
    }

    fun addListener(listener: Listener) {
        listeners += listener
        Log.d("Lab", "리스너 등록, 지금 ${listeners.size}개")
    }

    // 등록하면서 해제까지 예약합니다. 화면이 DESTROYED가 되면 이유와 상관없이 빠집니다
    fun observe(owner: LifecycleOwner, listener: Listener) {
        if (owner.lifecycle.currentState == Lifecycle.State.DESTROYED) return
        addListener(listener)
        owner.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) = removeListener(listener)
        })
    }

    fun removeListener(listener: Listener) {
        listeners -= listener
        Log.d("Lab", "리스너 해제, 지금 ${listeners.size}개")
    }
}
