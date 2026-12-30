package com.example.phonehelper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

class FakeAppRepository(var fail: Boolean = false) : AppRepository {
    private val apps = listOf(
        AppItem("Camera", "a"), AppItem("Chrome", "b"), AppItem("Maps", "c"))

    override suspend fun load(): List<AppItem> {
        if (fail) error("목록 실패")
        return apps
    }
    override suspend fun find(packageName: String) = apps.find { it.packageName == packageName }
}

class FakeFavoritesRepository : FavoritesRepository {
    override val favorites = MutableStateFlow(emptySet<String>())
    override suspend fun setFavorite(packageName: String, favorite: Boolean) {
        favorites.update { if (favorite) it + packageName else it - packageName }
    }
}

class FakeSettingsRepository : SettingsRepository {
    override val favoritesFirst = MutableStateFlow(false)
    override suspend fun setFavoritesFirst(value: Boolean) { favoritesFirst.value = value }
}

// viewModelScope가 쓰는 메인 스레드를 테스트용으로 바꿔 끼웁니다
@OptIn(ExperimentalCoroutinesApi::class)
// Android 공식 문서의 MainDispatcherRule 패턴: https://developer.android.com/kotlin/coroutines/test
class MainDispatcherRule : TestWatcher() {
    val dispatcher = StandardTestDispatcher()
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
