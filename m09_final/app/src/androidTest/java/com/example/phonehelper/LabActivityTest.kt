package com.example.phonehelper

import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Test

class LabActivityTest {
    // 화면 회전처럼 Activity를 다시 만들어도 리스너는 지금 화면 것 하나만 있어야 합니다
    @Test fun recreateKeepsOneListener() {
        ActivityScenario.launch(LabActivity::class.java).use { scenario ->
            repeat(3) { scenario.recreate() }
            scenario.onActivity { assertEquals(1, it.hub.listenerCount) }
        }
    }
}
