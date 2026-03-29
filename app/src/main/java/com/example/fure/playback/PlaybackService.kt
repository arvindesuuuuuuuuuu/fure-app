package com.example.fure.playback

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.fure.data.AppPreferences
import com.example.fure.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class PlaybackService : MediaSessionService() {

    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private lateinit var appPreferences: AppPreferences
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var volumeRampJob: Job? = null
    private var crossfadeMonitorJob: Job? = null
    private var currentBitPerfectEnabled = false
    private var currentCrossfadeDurationMs = 0
    private var fadedMediaId: String? = null

    override fun onCreate() {
        super.onCreate()
        appPreferences = AppPreferences(this)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val exoPlayer = ExoPlayer.Builder(this)
            .build()
            .apply {
                setAudioAttributes(audioAttributes, true)
                setHandleAudioBecomingNoisy(true)
                repeatMode = Player.REPEAT_MODE_OFF
                addListener(
                    object : Player.Listener {
                        override fun onMediaItemTransition(
                            mediaItem: androidx.media3.common.MediaItem?,
                            reason: Int
                        ) {
                            fadedMediaId = null
                            applyFadeInIfEnabled()
                        }
                    }
                )
            }

        player = exoPlayer
        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(createNowPlayingPendingIntent())
            .build()

        serviceScope.launch {
            appPreferences.bitPerfectEnabled.collectLatest { enabled ->
                currentBitPerfectEnabled = enabled
                player?.refreshAudioPreferences()
            }
        }

        serviceScope.launch {
            appPreferences.crossfadeDurationMs.collectLatest { durationMs ->
                currentCrossfadeDurationMs = durationMs
                player?.refreshAudioPreferences()
            }
        }

        startCrossfadeMonitor()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession {
        return checkNotNull(mediaSession)
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val exoPlayer = player
        if (exoPlayer == null || !exoPlayer.isPlaying) {
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
        }

        volumeRampJob?.cancel()
        crossfadeMonitorJob?.cancel()
        mediaSession = null
        player = null
        serviceScope.cancel()

        super.onDestroy()
    }

    private fun ExoPlayer.refreshAudioPreferences() {
        applyBitPerfectPreference(currentBitPerfectEnabled)
        if (currentCrossfadeDurationMs <= 0) {
            setVolume(1f)
        }
    }

    private fun ExoPlayer.applyBitPerfectPreference(enabled: Boolean) {
        val offloadPreferences = TrackSelectionParameters.AudioOffloadPreferences.Builder()
            .setAudioOffloadMode(
                if (enabled && currentCrossfadeDurationMs == 0) {
                    TrackSelectionParameters.AudioOffloadPreferences.AUDIO_OFFLOAD_MODE_ENABLED
                } else {
                    TrackSelectionParameters.AudioOffloadPreferences.AUDIO_OFFLOAD_MODE_DISABLED
                }
            )
            .setIsGaplessSupportRequired(true)
            .setIsSpeedChangeSupportRequired(false)
            .build()

        trackSelectionParameters = trackSelectionParameters
            .buildUpon()
            .setAudioOffloadPreferences(offloadPreferences)
            .build()

        if (enabled && playbackParameters != PlaybackParameters.DEFAULT) {
            setPlaybackParameters(PlaybackParameters.DEFAULT)
        }
    }

    private fun startCrossfadeMonitor() {
        crossfadeMonitorJob?.cancel()
        crossfadeMonitorJob = serviceScope.launch {
            while (isActive) {
                val exoPlayer = player
                if (exoPlayer != null) {
                    maybeFadeOutCurrentTrack(exoPlayer)
                }
                delay(220L)
            }
        }
    }

    private fun maybeFadeOutCurrentTrack(exoPlayer: ExoPlayer) {
        val crossfadeMs = currentCrossfadeDurationMs
        if (crossfadeMs <= 0) return
        if (!exoPlayer.isPlaying || exoPlayer.playbackState != Player.STATE_READY) return
        if (!exoPlayer.hasNextMediaItem() && exoPlayer.repeatMode != Player.REPEAT_MODE_ALL) return

        val durationMs = exoPlayer.duration
        val positionMs = exoPlayer.currentPosition
        val currentMediaId = exoPlayer.currentMediaItem?.mediaId ?: return

        if (durationMs <= 0L || currentMediaId == fadedMediaId) return

        val remainingMs = durationMs - positionMs
        if (remainingMs in 1..crossfadeMs.toLong()) {
            fadedMediaId = currentMediaId
            rampPlayerVolume(
                from = exoPlayer.volume,
                to = 0f,
                durationMs = remainingMs.toInt().coerceAtLeast(120)
            )
        }
    }

    private fun applyFadeInIfEnabled() {
        val exoPlayer = player ?: return
        val crossfadeMs = currentCrossfadeDurationMs
        if (crossfadeMs <= 0) {
            exoPlayer.volume = 1f
            return
        }

        exoPlayer.volume = 0f
        rampPlayerVolume(from = 0f, to = 1f, durationMs = crossfadeMs.coerceAtLeast(180))
    }

    private fun rampPlayerVolume(
        from: Float,
        to: Float,
        durationMs: Int
    ) {
        volumeRampJob?.cancel()
        if (durationMs <= 0) {
            player?.volume = to
            return
        }

        volumeRampJob = serviceScope.launch {
            val steps = 20
            val stepDelayMs = (durationMs / steps).coerceAtLeast(16)
            repeat(steps) { step ->
                val progress = (step + 1) / steps.toFloat()
                player?.volume = from + (to - from) * progress
                delay(stepDelayMs.toLong())
            }
            player?.volume = to
        }
    }

    private fun createNowPlayingPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_ROUTE, MainActivity.ROUTE_NOW_PLAYING)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0

        return PendingIntent.getActivity(this, 1001, intent, flags)
    }
}
