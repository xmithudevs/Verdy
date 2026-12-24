package com.xmithu16.verdy.lyrics

import com.xmithu16.verdy.data.model.LyricsProviderSource
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

object LyricsParser {

    fun parse(
        raw: String,
        trackKey: String,
        provider: LyricsProviderSource = LyricsProviderSource.AUTO_LOCAL,
        offsetMs: Long = 0L
    ): LyricsDocument {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return LyricsDocument(trackKey, provider, LyricFormat.PLAIN, emptyList(), offsetMs, raw)
        }

        val doc = when {
            trimmed.startsWith("<") && (trimmed.contains("<tt", ignoreCase = true) || trimmed.contains("<p ", ignoreCase = true)) -> {
                parseTtml(trimmed, trackKey, provider, offsetMs)
            }
            trimmed.startsWith("{") || trimmed.startsWith("[{") -> {
                parseJson(trimmed, trackKey, provider, offsetMs)
            }
            Regex("""\[\d{1,2}:\d{2}(?:[.:]\d{1,3})?]""").containsMatchIn(trimmed) -> {
                parseLrc(trimmed, trackKey, provider, offsetMs)
            }
            else -> {
                parsePlain(trimmed, trackKey, provider, offsetMs)
            }
        }

        return doc.copy(lines = smoothLines(doc.lines))
    }

    private fun parseTtml(
        xml: String,
        trackKey: String,
        provider: LyricsProviderSource,
        offsetMs: Long
    ): LyricsDocument {
        val lines = mutableListOf<LyricLine>()
        runCatching {
            val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))

            var eventType = parser.eventType
            var inP = false
            var pStartMs = 0L
            var pEndMs = 0L
            var pIsBg = false
            val pTextBuilder = StringBuilder()
            val pWords = mutableListOf<LyricWord>()

            var inSpan = false
            var spanStartMs = 0L
            var spanEndMs = 0L
            val spanTextBuilder = StringBuilder()

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val tag = parser.name?.lowercase() ?: ""
                        if (tag == "p") {
                            inP = true
                            pStartMs = parseTimeMs(parser.getAttributeValue(null, "begin")) ?: 0L
                            val endAttr = parseTimeMs(parser.getAttributeValue(null, "end"))
                            val durAttr = parseTimeMs(parser.getAttributeValue(null, "dur"))
                            pEndMs = endAttr ?: (if (durAttr != null) pStartMs + durAttr else pStartMs + 4000L)
                            val role = parser.getAttributeValue(null, "ttm:role")
                                ?: parser.getAttributeValue(null, "role") ?: ""
                            pIsBg = role.contains("x-bg", ignoreCase = true)
                            pTextBuilder.clear()
                            pWords.clear()
                        } else if (tag == "span" && inP) {
                            val b = parseTimeMs(parser.getAttributeValue(null, "begin"))
                            val e = parseTimeMs(parser.getAttributeValue(null, "end"))
                            val d = parseTimeMs(parser.getAttributeValue(null, "dur"))
                            if (b != null) {
                                inSpan = true
                                spanStartMs = b
                                spanEndMs = e ?: (if (d != null) b + d else b + 350L)
                                spanTextBuilder.clear()
                            }
                        }
                    }

                    XmlPullParser.TEXT -> {
                        val text = parser.text ?: ""
                        if (inSpan) {
                            spanTextBuilder.append(text)
                        } else if (inP) {
                            pTextBuilder.append(text)
                            // Preserve trailing space on previous word if XML whitespace separates spans
                            if (text.isBlank() && pWords.isNotEmpty() && !pWords.last().text.endsWith(" ")) {
                                val last = pWords.removeAt(pWords.lastIndex)
                                pWords.add(last.copy(text = last.text + " "))
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        val tag = parser.name?.lowercase() ?: ""
                        if (tag == "span" && inSpan) {
                            val wordText = spanTextBuilder.toString()
                            if (wordText.isNotEmpty()) {
                                pWords.add(LyricWord(wordText, spanStartMs, spanEndMs.coerceAtLeast(spanStartMs + 40L)))
                                pTextBuilder.append(wordText)
                            }
                            inSpan = false
                        } else if (tag == "p" && inP) {
                            val fullText = pTextBuilder.toString().replace(Regex("\\s+"), " ").trim()
                            if (fullText.isNotEmpty()) {
                                val normalizedWords = if (pWords.isNotEmpty()) {
                                    pWords.mapIndexed { idx, w ->
                                        val clean = w.text.trim()
                                        val withSpace = if (idx < pWords.lastIndex && !w.text.endsWith(" ")) "$clean " else w.text
                                        w.copy(text = withSpace)
                                    }
                                } else emptyList()
                                lines.add(
                                    LyricLine(
                                        startMs = pStartMs,
                                        endMs = pEndMs.coerceAtLeast(pStartMs + 200L),
                                        text = fullText,
                                        words = normalizedWords,
                                        isBackground = pIsBg
                                    )
                                )
                            }
                            inP = false
                        }
                    }
                }
                eventType = parser.next()
            }
        }
        return LyricsDocument(trackKey, provider, LyricFormat.TTML, lines, offsetMs, xml)
    }

    private fun parseLrc(
        raw: String,
        trackKey: String,
        provider: LyricsProviderSource,
        offsetMs: Long
    ): LyricsDocument {
        val lines = mutableListOf<LyricLine>()
        var embeddedOffset = 0L
        var hasWordTags = false

        val lineRegex = Regex("""^((?:\[\d{1,2}:\d{2}(?:[.:]\d{1,3})?])+)(.*)$""")
        val tagRegex = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?]""")
        val wordTagRegex = Regex("""<(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?>([^<]*)""")
        val offsetHeaderRegex = Regex("""^\[offset:([+-]?\d+)]$""", RegexOption.IGNORE_CASE)

        raw.lines().forEach { rawLine ->
            val trimmed = rawLine.trim()
            val offsetMatch = offsetHeaderRegex.matchEntire(trimmed)
            if (offsetMatch != null) {
                embeddedOffset = offsetMatch.groupValues[1].toLongOrNull() ?: 0L
                return@forEach
            }

            val match = lineRegex.matchEntire(trimmed) ?: return@forEach
            val tagsPart = match.groupValues[1]
            val bodyPart = match.groupValues[2].trim()
            if (bodyPart.isEmpty()) return@forEach

            val wordMatches = wordTagRegex.findAll(bodyPart).toList()
            val parsedWords = mutableListOf<LyricWord>()
            val cleanText: String

            if (wordMatches.isNotEmpty()) {
                hasWordTags = true
                val sb = StringBuilder()
                wordMatches.forEachIndexed { idx, wm ->
                    val wStart = lrcTagToMs(wm.groupValues[1], wm.groupValues[2], wm.groupValues[3])
                    val wText = wm.groupValues[4]
                    val nextStart = wordMatches.getOrNull(idx + 1)?.let {
                        lrcTagToMs(it.groupValues[1], it.groupValues[2], it.groupValues[3])
                    } ?: (wStart + 500L)
                    if (wText.isNotEmpty()) {
                        parsedWords.add(LyricWord(wText, wStart, nextStart.coerceAtLeast(wStart + 60L)))
                        sb.append(wText)
                    }
                }
                cleanText = sb.toString().trim()
            } else {
                cleanText = bodyPart
            }

            tagRegex.findAll(tagsPart).forEach { tm ->
                val startMs = lrcTagToMs(tm.groupValues[1], tm.groupValues[2], tm.groupValues[3])
                lines.add(
                    LyricLine(
                        startMs = startMs,
                        endMs = startMs + 4000L,
                        text = cleanText,
                        words = parsedWords
                    )
                )
            }
        }

        val sorted = lines.sortedBy { it.startMs }.toMutableList()
        for (i in 0 until sorted.lastIndex) {
            val nextStart = sorted[i + 1].startMs
            if (nextStart > sorted[i].startMs) {
                sorted[i] = sorted[i].copy(endMs = nextStart)
            }
        }

        return LyricsDocument(
            trackKey = trackKey,
            provider = provider,
            format = if (hasWordTags) LyricFormat.ELRC else LyricFormat.LRC,
            lines = sorted,
            offsetMs = offsetMs + embeddedOffset,
            rawContent = raw
        )
    }

    private fun parseJson(
        raw: String,
        trackKey: String,
        provider: LyricsProviderSource,
        offsetMs: Long
    ): LyricsDocument {
        val lines = mutableListOf<LyricLine>()
        runCatching {
            val array = if (raw.startsWith("[")) {
                JSONArray(raw)
            } else {
                val obj = JSONObject(raw)
                obj.optJSONArray("lines") ?: obj.optJSONArray("lyrics") ?: JSONArray()
            }

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val start = item.optLong("startTimeMs", item.optLong("time", 0L))
                val end = item.optLong("endTimeMs", start + 3500L)
                val wordsJson = item.optJSONArray("words")
                val words = mutableListOf<LyricWord>()
                if (wordsJson != null) {
                    for (wIdx in 0 until wordsJson.length()) {
                        val wObj = wordsJson.optJSONObject(wIdx) ?: continue
                        val wStart = wObj.optLong("startTimeMs", wObj.optLong("time", start))
                        val wEnd = wObj.optLong("endTimeMs", wStart + 350L)
                        val wText = wObj.optString("word", wObj.optString("text", ""))
                        if (wText.isNotEmpty()) {
                            words.add(LyricWord(wText, wStart, wEnd.coerceAtLeast(wStart + 50L)))
                        }
                    }
                }
                val text = item.optString("text", "").ifBlank {
                    words.joinToString("") { it.text }.trim()
                }
                if (text.isNotBlank()) {
                    lines.add(LyricLine(start, end.coerceAtLeast(start + 200L), text, words))
                }
            }
        }
        return LyricsDocument(trackKey, provider, LyricFormat.JSON, lines, offsetMs, raw)
    }

    private fun parsePlain(
        raw: String,
        trackKey: String,
        provider: LyricsProviderSource,
        offsetMs: Long
    ): LyricsDocument {
        val lines = raw.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { LyricLine(startMs = -1L, endMs = -1L, text = it) }
        return LyricsDocument(trackKey, provider, LyricFormat.PLAIN, lines, offsetMs, raw)
    }

    /**
     * Anti-jump smoothing: clamps tiny timestamp gaps between consecutive words (< 120ms)
     * and guarantees monotonic word & line timings.
     */
    private fun smoothLines(input: List<LyricLine>): List<LyricLine> {
        return input.map { line ->
            if (line.words.isEmpty()) return@map line
            val smoothedWords = line.words.toMutableList()
            for (i in 0 until smoothedWords.lastIndex) {
                val curr = smoothedWords[i]
                val next = smoothedWords[i + 1]
                val gap = next.startMs - curr.endMs
                if (gap in 1L..120L) {
                    smoothedWords[i] = curr.copy(endMs = next.startMs)
                } else if (curr.endMs > next.startMs) {
                    smoothedWords[i] = curr.copy(endMs = next.startMs.coerceAtLeast(curr.startMs + 40L))
                }
            }
            line.copy(words = smoothedWords)
        }
    }

    private fun lrcTagToMs(min: String, sec: String, frac: String?): Long {
        val m = min.toLongOrNull() ?: 0L
        val s = sec.toLongOrNull() ?: 0L
        val ms = when {
            frac.isNullOrEmpty() -> 0L
            frac.length == 1 -> frac.toLong() * 100L
            frac.length == 2 -> frac.toLong() * 10L
            else -> frac.take(3).toLong()
        }
        return (m * 60_000L) + (s * 1_000L) + ms
    }

    private fun parseTimeMs(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val t = raw.trim()
        if (t.endsWith("ms")) {
            return t.removeSuffix("ms").toDoubleOrNull()?.toLong()
        }
        if (t.endsWith("s")) {
            return t.removeSuffix("s").toDoubleOrNull()?.let { (it * 1000.0).toLong() }
        }
        val parts = t.split(":")
        return when (parts.size) {
            3 -> {
                val h = parts[0].toLongOrNull() ?: 0L
                val m = parts[1].toLongOrNull() ?: 0L
                val s = parts[2].toDoubleOrNull() ?: 0.0
                ((h * 3600 + m * 60) * 1000L) + (s * 1000.0).toLong()
            }
            2 -> {
                val m = parts[0].toLongOrNull() ?: 0L
                val s = parts[1].toDoubleOrNull() ?: 0.0
                (m * 60_000L) + (s * 1000.0).toLong()
            }
            1 -> parts[0].toDoubleOrNull()?.let { (it * 1000.0).toLong() }
            else -> null
        }
    }

    fun formatTimestampMs(ms: Long): String {
        val safe = ms.coerceAtLeast(0L)
        val totalSec = safe / 1000L
        val min = totalSec / 60L
        val sec = totalSec % 60L
        val hundredths = (safe % 1000L) / 10L
        return "%02d:%02d.%02d".format(min, sec, hundredths)
    }
}
