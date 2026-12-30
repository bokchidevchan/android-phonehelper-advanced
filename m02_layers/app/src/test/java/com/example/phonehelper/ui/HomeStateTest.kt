package com.example.phonehelper.ui

import com.example.phonehelper.domain.AppItem
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeStateTest {
    private val state = HomeState(
        apps = listOf(AppItem("Camera", "a"), AppItem("Chrome", "b"), AppItem("Maps", "c")))

    @Test fun `기본은 이름순`() {
        assertEquals(listOf("Camera", "Chrome", "Maps"), state.visibleApps.map { it.label })
    }

    @Test fun `역순이면 거꾸로, 검색도 그대로 적용`() {
        val s = state.copy(descending = true, query = "c")
        assertEquals(listOf("Chrome", "Camera"), s.visibleApps.map { it.label })
    }
}
