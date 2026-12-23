package com.roytech.sonidj.audio

import android.content.Context
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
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
    val isVideo: Boolean = false,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val pitchPercent: Float = 0f,
    val volume: Float = 0.85f,
    val bass: Float = 0.55f,
    val mid: Float = 0.55f,
    val treble: Float = 0.55f,
    val filter: Float = 0.5f,
    val gain: Float = 0.65f,
    val bpm: Float = 0f,
    val hotCues: List<Long> = listOf(-1L, -1L, -1L, -1L),
    val activeLoopBeats: Int = 0,
    val loopStartMs: Long = -1L,
    val loopEndMs: Long = -1L
)

class DeckAudioEngine(
    private val context: Context,
    private val scope: CoroutineScope,
    val deckId: String
) {
    private val _state = MutableStateFlow(DeckUiState())
    val state: StateFlow<DeckUiState> = _state

    val player: ExoPlayer = ExoPlayer.Builder(context)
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
    private var equalizer: Equalizer? = null
    private var loudness: LoudnessEnhancer? = null

    private var channelVolume: Float = 0.85f
    private var crossfadeGain: Float = 1f
    private var masterGain: Float = 1f
    private var attachedSessionId: Int = C.AUDIO_SESSION_ID_UNSET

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
                    attachAudioEffectsIfNeeded()
                }
            }
        })
    }

    private fun attachAudioEffectsIfNeeded() {
        val sid = player.audioSessionId
        if (sid == C.AUDIO_SESSION_ID_UNSET || sid == attachedSessionId) return
        attachedSessionId = sid
        try {
            equalizer?.release()
            val eq = Equalizer(0, sid)
            eq.enabled = true
            equalizer = eq
            applyEqBandLevels()
        } catch (_: Throwable) {
        }
        try {
            loudness?.release()
            loudness = LoudnessEnhancer(sid).apply {
                setTargetGain(((0.65f - 0.5f) * 1200).toInt().coerceIn(0, 1200))
                enabled = true
            }
        } catch (_: Throwable) {
        }
    }

    private fun applyEqBandLevels() {
        val eq = equalizer ?: return
        try {
            val numBands = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val minLevel = range[0].toInt()
            val maxLevel = range[1].toInt()
            val midLevel = (minLevel + maxLevel) / 2
            for (b in 0 until numBands) {
                val centerFreq = eq.getCenterFreq(b.toShort()) / 1000
                val normalized = when {
                    centerFreq < 250 -> _state.value.bass
                    centerFreq < 4000 -> _state.value.mid
                    else -> _state.value.treble
                }
                val level = if (normalized == 0.55f) midLevel else {
                    ((normalized - 0.55f) / 0.45f * (maxLevel - midLevel)).toInt() + midLevel
                }
                eq.setBandLevel(b.toShort(), level.coerceIn(minLevel, maxLevel).toShort())
            }
        } catch (_: Throwable) {
        }
    }

    private fun startTick() {
        tickJob?.cancel()
        tickJob = scope.launch(Dispatchers.Main) {
            while (true) {
                val pos = player.currentPosition.coerceAtLeast(0L)
                val dur = player.duration.coerceAtLeast(0L)
                _state.value = _state.value.copy(positionMs = pos, durationMs = dur)
                checkLoop()
                delay(150)
            }
        }
    }

    private fun checkLoop() {
        val s = _state.value
        if (s.activeLoopBeats <= 0) return
        val end = s.loopEndMs
        val start = s.loopStartMs
        if (end > start && s.positionMs >= end) {
            player.seekTo(start)
        }
    }

    private fun stopTick() {
        tickJob?.cancel()
        tickJob = null
    }

    fun loadTrack(uri: Uri, displayName: String) {
        val isVideo = displayName.lowercase().let {
            it.endsWith(".mp4") || it.endsWith(".mkv") || it.endsWith(".webm") ||
                it.endsWith(".mov") || it.endsWith(".m4v") || it.endsWith(".avi")
        }
        _state.value = _state.value.copy(
            trackName = displayName,
            trackUri = uri.toString(),
            isVideo = isVideo,
            positionMs = 0L,
            durationMs = 0L,
            hotCues = listOf(-1L, -1L, -1L, -1L),
            activeLoopBeats = 0,
            loopStartMs = -1L,
            loopEndMs = -1L
        )
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.playWhenReady = false
        estimateBpm(displayName)
    }

    private fun estimateBpm(name: String) {
        val lower = name.lowercase()
        val regex = Regex("(\\d{2,3})\\s*bpm")
        val match = regex.find(lower)
        val bpm = match?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: 120f
        _state.value = _state.value.copy(bpm = bpm)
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
        val p = percent.coerceIn(-16f, 16f)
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
        applyEqBandLevels()
    }

    fun setFilter(f: Float) {
        _state.value = _state.value.copy(filter = f)
        val treble = if (f < 0.5f) (0.55f - (0.5f - f) * 0.8f) else _state.value.treble
        _state.value = _state.value.copy(treble = treble.coerceIn(0f, 1f))
        applyEqBandLevels()
    }

    fun setGain(g: Float) {
        _state.value = _state.value.copy(gain = g)
        applyVolume()
        loudness?.setTargetGain(((g - 0.5f) * 1200).toInt().coerceIn(0, 1200))
    }

    fun toggleHotCue(index: Int) {
        if (index !in 0..3) return
        val cues = _state.value.hotCues.toMutableList()
        val existing = cues[index]
        if (existing < 0) {
            cues[index] = player.currentPosition.coerceAtLeast(0L)
            _state.value = _state.value.copy(hotCues = cues)
        } else {
            player.seekTo(existing)
            _state.value = _state.value.copy(positionMs = existing)
        }
    }

    fun clearHotCue(index: Int) {
        if (index !in 0..3) return
        val cues = _state.value.hotCues.toMutableList()
        cues[index] = -1L
        _state.value = _state.value.copy(hotCues = cues)
    }

    fun setLoopBeats(beats: Int) {
        val bpm = _state.value.bpm.takeIf { it > 20f } ?: 120f
        val beatMs = 60_000f / bpm
        val lenMs = (beatMs * beats).toLong()
        val start = player.currentPosition.coerceAtLeast(0L)
        val end = start + lenMs
        _state.value = _state.value.copy(
            activeLoopBeats = beats,
            loopStartMs = start,
            loopEndMs = end
        )
    }

    fun setLoopIn() {
        val start = player.currentPosition.coerceAtLeast(0L)
        _state.value = _state.value.copy(loopStartMs = start, loopEndMs = -1L, activeLoopBeats = 1)
    }

    fun setLoopOut() {
        val end = player.currentPosition.coerceAtLeast(0L)
        val start = _state.value.loopStartMs
        if (start >= 0 && end > start) {
            _state.value = _state.value.copy(loopEndMs = end, activeLoopBeats = 1)
        }
    }

    fun exitLoop() {
        _state.value = _state.value.copy(
            activeLoopBeats = 0,
            loopStartMs = -1L,
            loopEndMs = -1L
        )
    }

    fun reloop() {
        val s = _state.value
        if (s.loopStartMs >= 0 && s.loopEndMs > s.loopStartMs) {
            _state.value = s.copy(activeLoopBeats = 1)
            player.seekTo(s.loopStartMs)
        }
    }

    fun applySyncTo(targetBpm: Float) {
        val myBpm = _state.value.bpm.takeIf { it > 20f } ?: return
        if (targetBpm <= 20f) return
        val ratio = targetBpm / myBpm
        val pct = ((ratio - 1f) * 100f).coerceIn(-16f, 16f)
        setPitchPercent(pct)
    }

    private fun applyVolume() {
        val v = (channelVolume * crossfadeGain * masterGain * _state.value.gain).coerceIn(0f, 1f)
        player.volume = v
    }

    fun release() {
        stopTick()
        equalizer?.release()
        loudness?.release()
        player.release()
    }
}