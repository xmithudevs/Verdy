package com.xmithu16.verdy.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import com.xmithu16.verdy.data.model.AudioDspState
import kotlin.math.roundToInt

class AudioDspController {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var attachedSessionId: Int = 0
    private var latestState: AudioDspState = AudioDspState()

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == attachedSessionId) return
        release()
        attachedSessionId = audioSessionId

        runCatching {
            equalizer = Equalizer(0, audioSessionId)
        }
        runCatching {
            bassBoost = BassBoost(0, audioSessionId)
        }
        runCatching {
            loudnessEnhancer = LoudnessEnhancer(audioSessionId)
        }
        applyState(latestState)
    }

    fun applyState(state: AudioDspState) {
        latestState = state
        val eq = equalizer
        if (eq != null) {
            runCatching {
                eq.enabled = state.eqEnabled
                val numBands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minMb = range[0].toFloat()
                val maxMb = range[1].toFloat()

                for (i in 0 until numBands) {
                    // Map 10-band UI curve onto hardware bands (usually 5 bands)
                    val uiIndex = ((i.toFloat() / (numBands - 1).coerceAtLeast(1)) * 9f).roundToInt().coerceIn(0, 9)
                    val db = state.bandLevelsDb.getOrElse(uiIndex) { 0f }
                    val mb = (db * 100f).coerceIn(minMb, maxMb).roundToInt().toShort()
                    eq.setBandLevel(i.toShort(), mb)
                }
            }
        }

        bassBoost?.let { bb ->
            runCatching {
                val active = state.eqEnabled && state.bassBoostStrength > 0
                bb.enabled = active
                if (active && bb.strengthSupported) {
                    bb.setStrength(state.bassBoostStrength.coerceIn(0, 1000).toShort())
                }
            }
        }

        loudnessEnhancer?.let { le ->
            runCatching {
                val active = state.eqEnabled && state.loudnessGainMb > 0
                le.enabled = active
                if (active) {
                    le.setTargetGain(state.loudnessGainMb.coerceIn(0, 1000))
                }
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { loudnessEnhancer?.release() }
        equalizer = null
        bassBoost = null
        loudnessEnhancer = null
        attachedSessionId = 0
    }
}
