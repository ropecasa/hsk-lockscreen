package com.example.hsklockscreen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HskWordTest {

    @Test
    fun parseWords_filtersByAllowedLevels() {
        val sampleJson = """
            [
              {"level": 1, "hanzi": "爱", "pinyin": "ài", "pos": "v.", "meaning": "love", "example": "我不爱吃米饭。"},
              {"level": 2, "hanzi": "吧", "pinyin": "ba", "pos": "part.", "meaning": "modal particle", "example": ""},
              {"level": 5, "hanzi": "爱护", "pinyin": "àihù", "pos": "v.", "meaning": "cherish", "example": "我们要爱护环境。"}
            ]
        """.trimIndent()

        val level1Only = VocabRepository.parseWords(sampleJson, setOf(1))
        assertEquals(1, level1Only.size)
        assertEquals("爱", level1Only.first().hanzi)

        val level2And5 = VocabRepository.parseWords(sampleJson, setOf(2, 5))
        assertEquals(2, level2And5.size)
        assertEquals(listOf("吧", "爱护"), level2And5.map { it.hanzi })

        val emptyLevels = VocabRepository.parseWords(sampleJson, emptySet())
        assertEquals(0, emptyLevels.size)
    }

    @Test
    fun formatMeaning_omitsParenthesesWhenPosIsBlank() {
        assertEquals("(v.) love", WallpaperRenderer.formatMeaning("v.", "love"))
        assertEquals("love", WallpaperRenderer.formatMeaning("   ", " love "))
        assertEquals("love", WallpaperRenderer.formatMeaning("", "love"))
    }

    @Test
    fun formatExample_returnsNullWhenExampleIsBlank() {
        assertEquals("「我不爱吃米饭。」", WallpaperRenderer.formatExample(" 我不爱吃米饭。 "))
        assertNull(WallpaperRenderer.formatExample(""))
        assertNull(WallpaperRenderer.formatExample("   "))
    }
}
