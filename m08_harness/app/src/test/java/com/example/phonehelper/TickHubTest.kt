package com.example.phonehelper

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.testing.TestLifecycleOwner
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TickHubTest {
    @Test fun `화면이 끝나면 리스너가 남지 않는다`() = runTest {
        val hub = TickHub(backgroundScope)
        val screen = TestLifecycleOwner(Lifecycle.State.STARTED, UnconfinedTestDispatcher(testScheduler))
        hub.observe(screen) { }
        assertEquals(1, hub.listenerCount)

        screen.setCurrentState(Lifecycle.State.DESTROYED)
        assertEquals(0, hub.listenerCount)
    }
}
