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

    private val _activeVideoDeck = MutableStateFlow("A")
    val activeVideoDeck: StateFlow<String> = _activeVideoDeck

    fun setCrossfader(x: Float) {
        val v = x.coerceIn(0f, 1f)
        _crossfader.value = v
        val gainA = (1f - v).coerceIn(0f, 1f)
        val gainB = v.coerceIn(0f, 1f)
        deckA.setCrossfadeGain(gainA)
        deckB.setCrossfadeGain(gainB)
        _activeVideoDeck.value = if (v < 0.5f) "A" else "B"
    }

    fun setMasterVolume(v: Float) {
        val clamped = v.coerceIn(0f, 1f)
        _masterVolume.value = clamped
        deckA.setMasterGain(clamped)
        deckB.setMasterGain(clamped)
    }

    fun loadTrackA(uri: Uri, name: String) = deckA.loadTrack(uri, name)
    fun loadTrackB(uri: Uri, name: String) = deckB.loadTrack(uri, name)

    fun syncDeckBtoA() {
        val bpmA = deckA.state.value.bpm
        deckB.applySyncTo(bpmA)
    }

    fun syncDeckAtoB() {
        val bpmB = deckB.state.value.bpm
        deckA.applySyncTo(bpmB)
    }

    fun pauseAll() {
        deckA.pause()
        deckB.pause()
    }

    fun release() {
        deckA.release()
        deckB.release()
    }
}