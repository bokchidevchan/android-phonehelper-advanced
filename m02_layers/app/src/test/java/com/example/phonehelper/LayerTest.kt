package com.example.phonehelper

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// 폴더끼리 정한 방향을 어긴 줄을 찾습니다. 같은 규칙이 CLAUDE.md에도 있습니다
class LayerTest {
    private val app = "com.example.phonehelper"
    private val root = File("src/main/java/com/example/phonehelper")

    private fun badLines(layer: String, vararg banned: String): List<String> {
        val files = File(root, layer).walk().filter { it.extension == "kt" }.toList()
        assertTrue("$layer 폴더에 Kotlin 파일이 없습니다", files.isNotEmpty())
        return files.flatMap { file ->
            // 주석은 빼고 봅니다
            file.readLines().map { it.substringBefore("//").trim() }
                .filter { line -> banned.any { it in line } }
                .map { "${file.name}: $it" }
        }
    }

    @Test fun `domain은 안드로이드와 다른 레이어를 모른다`() {
        assertEquals(emptyList<String>(),
            badLines("domain", "android.", "androidx.", "$app.ui", "$app.data", "$app.di"))
    }

    @Test fun `ui는 data를 직접 부르지 않는다`() {
        assertEquals(emptyList<String>(), badLines("ui", "$app.data"))
    }

    @Test fun `data는 ui를 모른다`() {
        assertEquals(emptyList<String>(), badLines("data", "$app.ui"))
    }
}
