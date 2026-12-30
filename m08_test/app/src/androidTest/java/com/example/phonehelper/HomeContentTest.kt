package com.example.phonehelper

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// 화면 조각 하나만 띄웁니다. ViewModel도 저장소도 없습니다
class HomeContentTest {
    @get:Rule val compose = createComposeRule()
    private val events = mutableListOf<HomeEvent>()

    private fun show(state: HomeState) =
        compose.setContent { HomeContent(state, onEvent = { events += it }, onOpenSettings = {}) }

    @Test fun errorShowsRetryButton() {
        show(HomeState(loading = false, error = "목록 실패"))
        compose.onNodeWithText("목록 실패. 다시 시도").assertIsDisplayed().performClick()
        assertEquals(listOf<HomeEvent>(HomeEvent.RetryClicked), events)
    }

    @Test fun typingSendsQueryEvent() {
        show(HomeState(loading = false, apps = listOf(AppItem("Maps", "c"))))
        compose.onNodeWithText("앱 찾기").performTextInput("m")
        assertEquals(listOf<HomeEvent>(HomeEvent.QueryChanged("m")), events)
    }
}
