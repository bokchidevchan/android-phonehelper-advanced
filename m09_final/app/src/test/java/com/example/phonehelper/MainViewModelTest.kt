package com.example.phonehelper

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val apps = FakeAppRepository()
    private val favorites = FakeFavoritesRepository()
    private val settings = FakeSettingsRepository()
    private val savedState = SavedStateHandle()
    private fun viewModel() = MainViewModel(apps, favorites, settings, savedState)

    @Test fun `켜면 앱 목록을 불러온다`() = runTest(main.dispatcher) {
        val vm = viewModel()
        assertEquals(true, vm.state.value.loading)
        advanceUntilIdle()  // 밀린 코루틴을 모두 돌립니다
        assertEquals(false, vm.state.value.loading)
        assertEquals(listOf("Camera", "Chrome", "Maps"), vm.state.value.visibleApps.map { it.label })
    }

    @Test fun `실패하면 오류를 보이고, 다시 시도하면 목록이 나온다`() = runTest(main.dispatcher) {
        apps.fail = true
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals("목록 실패", vm.state.value.error)

        apps.fail = false
        vm.onEvent(HomeEvent.RetryClicked)
        advanceUntilIdle()
        assertNull(vm.state.value.error)
        assertEquals(3, vm.state.value.visibleApps.size)
    }

    @Test fun `별을 누르면 저장되고, 다시 누르면 빠진다`() = runTest(main.dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()
        val maps = AppItem("Maps", "c")

        vm.onEvent(HomeEvent.FavoriteClicked(maps))
        advanceUntilIdle()
        assertEquals(setOf("c"), vm.state.value.favorites)

        vm.onEvent(HomeEvent.FavoriteClicked(maps))
        advanceUntilIdle()
        assertEquals(emptySet<String>(), vm.state.value.favorites)
    }

    @Test fun `검색어는 ViewModel을 다시 만들어도 남는다`() = runTest(main.dispatcher) {
        viewModel().onEvent(HomeEvent.QueryChanged("map"))
        val again = viewModel()  // 같은 SavedStateHandle로 다시 만들기
        advanceUntilIdle()
        assertEquals(listOf("Maps"), again.state.value.visibleApps.map { it.label })
    }
}
