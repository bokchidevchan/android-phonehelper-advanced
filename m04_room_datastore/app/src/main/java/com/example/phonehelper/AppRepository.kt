package com.example.phonehelper

import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ViewModel은 이 약속만 압니다. 테스트에서는 가짜 구현으로 바꿔 끼웁니다
interface AppRepository {
    suspend fun load(): List<AppItem>
    suspend fun find(packageName: String): AppItem?
}

class InstalledAppRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppRepository {
    override suspend fun load(): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, 0)  // 아이콘이 있는 앱 목록
            .map { AppItem(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .filter { it.packageName != context.packageName }  // 내 앱은 빼기
            .distinctBy { it.packageName }  // 아이콘이 둘인 앱은 하나만
            .sortedBy { it.label.lowercase() }
    }

    override suspend fun find(packageName: String): AppItem? =
        load().find { it.packageName == packageName }  // 지워진 앱이면 null
}
