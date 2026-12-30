package com.example.phonehelper

import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertNotNull
import org.junit.Test

// 사람처럼 앱을 켜고, 글자를 넣고, 누릅니다. 앱 바깥(시스템 화면)도 조작할 수 있습니다
class SearchFlowTest {
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val wait = 10_000L

    @Test fun searchAndOpenDetail() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK))

        // Android 17의 16KB 에뮬레이터는 앱을 새로 설치하면 호환 안내 창을 먼저 띄웁니다
        device.wait(Until.findObject(By.textContains("Show Again")), 3_000L)?.click()

        val field = device.wait(Until.findObject(By.clazz("android.widget.EditText")), wait)
        // 언어가 영어인 에뮬레이터 기준입니다
        field.text = "settings"
        device.wait(Until.findObject(By.text("Settings")), wait).click()

        assertNotNull(device.wait(Until.findObject(By.text("com.android.settings")), wait))
    }
}
