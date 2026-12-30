package com.example.phonehelper

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.RemoteException
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

sealed interface RemoteMemory {
    data object Connecting : RemoteMemory
    data class Connected(val pid: Int, val usedPercent: Int?) : RemoteMemory
    data object Disconnected : RemoteMemory
}

class MemoryMonitorClient @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    // 모으기 시작하면 연결하고, 그만 모으면 awaitClose에서 해제까지 합니다
    fun observe(): Flow<RemoteMemory> = callbackFlow {
        trySend(RemoteMemory.Connecting)
        var monitor: IMemoryMonitor? = null
        var pid = 0  // register보다 먼저 정해지므로 콜백은 늘 정해진 값을 봅니다

        val callback = object : IMemoryCallback.Stub() {
            override fun onMemory(usedPercent: Int) {  // Binder 스레드에서 불립니다
                trySend(RemoteMemory.Connected(pid, usedPercent))
            }
        }
        // 원격 프로세스가 죽는 순간 Binder 스레드에서 불립니다
        val death = IBinder.DeathRecipient { Log.d("Ipc", "linkToDeath: 원격 프로세스 종료") }

        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                Log.d("Ipc", "onServiceConnected")
                try {
                    binder.linkToDeath(death, 0)
                    val service = IMemoryMonitor.Stub.asInterface(binder)
                    pid = service.pid
                    service.register(callback)
                    monitor = service
                    trySend(RemoteMemory.Connected(pid, null))
                } catch (e: RemoteException) {
                    trySend(RemoteMemory.Disconnected)  // 연결되자마자 죽은 경우
                }
            }

            // 상대가 죽었을 때만 불립니다. 우리가 unbind 했을 때는 불리지 않습니다
            override fun onServiceDisconnected(name: ComponentName) {
                Log.d("Ipc", "onServiceDisconnected")
                monitor = null
                trySend(RemoteMemory.Disconnected)
            }
        }
        val intent = Intent(context, MemoryMonitorService::class.java)
        val bound = context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        if (!bound) trySend(RemoteMemory.Disconnected)

        awaitClose {
            Log.d("Ipc", "awaitClose: 콜백 해제, unbind")
            monitor?.let { service ->
                runCatching { service.unregister(callback) }
                service.asBinder().unlinkToDeath(death, 0)
            }
            context.unbindService(connection)
        }
    }
}
