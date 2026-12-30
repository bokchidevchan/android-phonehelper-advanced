package com.example.phonehelper.data

import android.content.Context
import android.content.Intent
import com.example.phonehelper.domain.AppItem
import com.example.phonehelper.domain.AppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// 안드로이드의 PackageManager를 쓰는 진짜 구현. 이 폴더 밖에서는 di만 이 이름을 압니다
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
}
