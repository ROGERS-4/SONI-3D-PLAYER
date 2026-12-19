package com.roytech.sonidj.audio

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DjAudioManager(
    context: Context,
    private val scope: CoroutineScope
) {
    val deckA = DeckAudioEngine(context.applicationContext, scope, "A")
    val deckB = DeckAudioEngine(context.applicationContext, scope, "B")

    private val _crossfader = MutableStateFlow(0.5f)
    val crossfader: StateFlow<Float> = _crossfader

    private val _masterVolume = MutableStateFlow(0.9f)
    val masterVolume: StateFlow<Float> = _masterVolume

    /** Crossfade curve: x in [0..1]; x=0 = full A, x=1 = full B */
    fun setCrossfader(x: Float) {
        val v = x.coerceIn(0f, 1f)
        _crossfader.value = v
        val gainA = (1f - v).coerceIn(0f, 1f)
        val gainB = v.coerceIn(0f, 1f)
        deckA.setCrossfadeGain(gainA)
        deckB.setCrossfadeGain(gainB)
    }

    fun setMasterVolume(v: Float) {
        val clamped = v.coerceIn(0f, 1f)
        _masterVolume.value = clamped
        deckA.setMasterGain(clamped)
        deckB.setMasterGain(clamped)
    }

    fun loadTrackA(uri: Uri, name: String) = deckA.loadTrack(uri, name)
    fun loadTrackB(uri: Uri, name: String) = deckB.loadTrack(uri, name)

    fun pauseAll() {
        deckA.pause()
        deckB.pause()
    }

    fun release() {
        deckA.release()
        deckB.release()
    }
}