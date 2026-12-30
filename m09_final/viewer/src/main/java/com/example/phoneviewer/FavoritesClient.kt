package com.example.phoneviewer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.net.Uri
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

private val URI: Uri = Uri.parse("content://com.example.phonehelper.favorites/favorites")
private const val ACTION_CHANGED = "com.example.phonehelper.action.FAVORITES_CHANGED"
private const val PERMISSION = "com.example.phonehelper.permission.READ_FAVORITES"

// ContentProvider: 지금 값을 조회하고, 바뀌었다는 알림이 오면 다시 조회합니다. null은 조회할 수 없다는 뜻입니다
fun favorites(context: Context): Flow<List<String>?> = callbackFlow {
    val observer = object : ContentObserver(null) {
        override fun onChange(selfChange: Boolean) { trySend(Unit) }
    }
    context.contentResolver.registerContentObserver(URI, true, observer)
    trySend(Unit)  // 처음 한 번은 바로 조회
    awaitClose { context.contentResolver.unregisterContentObserver(observer) }
}.conflate().map { query(context) }
    // 상대 앱이 없거나 권한을 못 받으면 등록과 조회에서 SecurityException이 납니다
    .catch { e -> if (e is SecurityException) emit(null) else throw e }
    .flowOn(Dispatchers.IO)

private fun query(context: Context): List<String>? {
    // 조회 도중 상대 프로세스가 죽으면 null이 올 수 있습니다
    val cursor = context.contentResolver.query(URI, null, null, null, null) ?: return null
    return cursor.use { c ->
        val column = c.getColumnIndexOrThrow("package_name")
        buildList { while (c.moveToNext()) add(c.getString(column)) }
    }
}

// 브로드캐스트: "무엇이 바뀌었다"는 소식만 받습니다. 등록해 둔 동안 온 것만 옵니다
fun changes(context: Context): Flow<String> = callbackFlow {
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, intent: Intent) {
            val name = intent.getStringExtra("package_name")
            val on = intent.getBooleanExtra("favorite", false)
            trySend("$name ${if (on) "추가" else "해제"}")
        }
    }
    // 다른 앱의 방송을 받으므로 EXPORTED. 대신 보낸 쪽도 같은 권한이 있어야 받습니다
    ContextCompat.registerReceiver(
        context, receiver, IntentFilter(ACTION_CHANGED), PERMISSION, null,
        ContextCompat.RECEIVER_EXPORTED,
    )
    awaitClose { context.unregisterReceiver(receiver) }
}
