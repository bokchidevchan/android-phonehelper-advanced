package com.example.phonehelper

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

// 등록하는 코드가 있는 파일에 해제하는 코드도 있는지 글자로 훑습니다.
// "해제가 아예 없는" 파일만 잡습니다. 해제 조건이 틀린 경우는 LabActivityTest가 잡습니다
class RegisterPairTest {
    private val pairs = listOf(
        "registerReceiver(" to "unregisterReceiver(",
        "registerContentObserver(" to "unregisterContentObserver(",
        "bindService(" to "unbindService(",
        "addListener(listener" to "removeListener(listener",
        "buildAsync(" to "releaseFuture(",  // m08_harness에서 더한 짝
    )

    @Test fun `등록이 있으면 해제도 있다`() {
        val files = File("src/main").walk().filter { it.extension == "kt" }.toList()
        assertTrue("검사할 파일이 없습니다", files.isNotEmpty())
        val problems = files.flatMap { file ->
            val code = file.readText()
            pairs.filter { (on, off) -> Regex("(?<![a-z])" + Regex.escape(on)).containsMatchIn(code) && off !in code }
                .map { (on, off) -> "${file.name}: $on 는 있는데 $off 가 없음" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
