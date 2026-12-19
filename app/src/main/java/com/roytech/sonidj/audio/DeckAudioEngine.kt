package com.roytech.sonidj.audio

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class DeckUiState(
    val trackName: String = "No Track Loaded",
    val trackUri: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val pitchPercent: Float = 0f,      // -5..+5
    val volume: Float = 0.85f,
    val bass: Float = 0.55f,
    val mid: Float = 0.55f,
    val treble: Float = 0.55f,
    val filter: Float = 0.5f,
    val gain: Float = 0.65f,
    val bpm: Float = 0f
)

class DeckAudioEngine(
    private val context: Context,
    private val scope: CoroutineScope,
    val deckId: String
) {
    private val _state = MutableStateFlow(DeckUiState())
    val state: StateFlow<DeckUiState> = _state

    private val player: ExoPlayer = ExoPlayer.Builder(context)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build(),
            true
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    private var tickJob: Job? = null
    private var channelVolume: Float = 0.85f
    private var crossfadeGain: Float = 1f
    private var masterGain: Float = 1f

    init {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
                if (isPlaying) startTick() else stopTick()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val d = player.duration
                    if (d != C.TIME_UNSET && d > 0) {
                        _state.value = _state.value.copy(durationMs = d)
                    }
                }
            }
        })
    }

    private fun startTick() {
        tickJob?.cancel()
        tickJob = scope.launch(Dispatchers.Main) {
            while (true) {
                _state.value = _state.value.copy(
                    positionMs = player.currentPosition.coerceAtLeast(0L),
                    durationMs = player.duration.coerceAtLeast(0L)
                )
                delay(200)
            }
        }
    }

    private fun stopTick() {
        tickJob?.cancel()
        tickJob = null
    }

    fun loadTrack(uri: Uri, displayName: String) {
        _state.value = _state.value.copy(
            trackName = displayName,
            trackUri = uri.toString(),
            positionMs = 0L,
            durationMs = 0L
        )
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.playWhenReady = false
    }

    fun togglePlay() {
        if (player.mediaItemCount == 0) return
        if (player.isPlaying) player.pause() else player.play()
    }

    fun play() {
        if (player.mediaItemCount == 0) return
        player.play()
    }

    fun pause() {
        if (player.isPlaying) player.pause()
    }

    /** Cue: jump back to 0 and pause (classic CDJ cue) */
    fun cue() {
        if (player.mediaItemCount == 0) return
        player.pause()
        player.seekTo(0L)
        _state.value = _state.value.copy(positionMs = 0L)
    }

    fun seekToMs(ms: Long) {
        if (player.mediaItemCount == 0) return
        val clamped = ms.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
        player.seekTo(clamped)
        _state.value = _state.value.copy(positionMs = clamped)
    }

    fun nudge(ms: Long) {
        if (player.mediaItemCount == 0) return
        seekToMs(player.currentPosition + ms)
    }

    fun setPitchPercent(percent: Float) {
        val p = percent.coerceIn(-5f, 5f)
        val speed = (100f + p) / 100f
        player.playbackParameters = PlaybackParameters(speed, 1.0f)
        _state.value = _state.value.copy(pitchPercent = p)
    }

    fun setChannelVolume(v: Float) {
        channelVolume = v.coerceIn(0f, 1f)
        _state.value = _state.value.copy(volume = channelVolume)
        applyVolume()
    }

    fun setCrossfadeGain(g: Float) {
        crossfadeGain = g.coerceIn(0f, 1f)
        applyVolume()
    }

    fun setMasterGain(g: Float) {
        masterGain = g.coerceIn(0f, 1f)
        applyVolume()
    }

    fun setEqValues(bass: Float, mid: Float, treble: Float) {
        _state.value = _state.value.copy(bass = bass, mid = mid, treble = treble)
        // Phase 4 attaches real Equalizer AudioEffect; stored now for the UI and next phase.
    }

    fun setFilter(f: Float) {
        _state.value = _state.value.copy(filter = f)
    }

    fun setGain(g: Float) {
        _state.value = _state.value.copy(gain = g)
    }

    private fun applyVolume() {
        val v = (channelVolume * crossfadeGain * masterGain * _state.value.gain).coerceIn(0f, 1f)
        player.volume = v
    }

    fun release() {
        stopTick()
        player.release()
    }
}