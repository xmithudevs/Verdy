package com.xmithu16.verdy

import com.xmithu16.verdy.data.model.AppSettings
import com.xmithu16.verdy.data.model.EqPreset
import com.xmithu16.verdy.data.model.GlassMode
import com.xmithu16.verdy.data.model.LyricsProviderSource
import com.xmithu16.verdy.lyrics.LyricFormat
import com.xmithu16.verdy.lyrics.LyricsParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VerdySimulationTest {

    @Test
    fun `demo TTML lyrics parse with word-level timing and anti-jump smoothing`() {
        val ttml = """
            <tt><body><div>
            <p begin="0.2s" end="3.8s"><span begin="0.2s" end="1.1s">Welcome </span><span begin="1.1s" end="1.9s">to </span><span begin="1.9s" end="3.8s">Verdy</span></p>
            <p begin="4.0s" end="7.8s"><span begin="4.0s" end="5.2s">Offline </span><span begin="5.2s" end="6.4s">Liquid </span><span begin="6.4s" end="7.8s">Glass</span></p>
            </div></body></tt>
        """.trimIndent()

        val doc = LyricsParser.parse(ttml, "demo_track", LyricsProviderSource.BETTER_LYRICS, offsetMs = 50L)
        assertEquals(LyricFormat.TTML, doc.format)
        assertEquals(2, doc.lines.size)
        assertTrue(doc.isWordSynced)
        assertEquals(3, doc.lines[0].words.size)
        assertEquals(200L, doc.lines[0].words[0].startMs)
        assertEquals(50L, doc.offsetMs)
    }

    @Test
    fun `enhanced LRC from lrc_red and LRCLIB parses word tags and offset`() {
        val elrc = """
            [offset:+120]
            [00:01.00]<00:01.00>Hello <00:01.50>World
            [00:03.00]Second line
        """.trimIndent()

        val doc = LyricsParser.parse(elrc, "test_elrc", LyricsProviderSource.LRC_RED)
        assertEquals(LyricFormat.ELRC, doc.format)
        assertEquals(120L, doc.offsetMs)
        assertEquals(2, doc.lines.size)
        assertEquals(2, doc.lines[0].words.size)
        assertEquals(3000L, doc.lines[0].endMs)
    }

    @Test
    fun `default settings use Liquid Glass and 10-band EQ presets are valid`() {
        val settings = AppSettings()
        assertEquals(GlassMode.LIQUID_GLASS, settings.glassMode)
        EqPreset.PRESETS.forEach { preset ->
            assertEquals(10, preset.bandsDb.size)
        }
    }
}
