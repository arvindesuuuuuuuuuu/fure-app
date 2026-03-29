package com.example.fure.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.fure.model.Song
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackStateSnapshot(
    val isConnected: Boolean = false,
    val queue: List<Song> = emptyList(),
    val currentSong: Song? = null,
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val playbackState: Int = Player.STATE_IDLE,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF
)

class PlaybackConnection(
    context: Context
) {
    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(PlaybackStateSnapshot())
    val state: StateFlow<PlaybackStateSnapshot> = _state.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publishState()
        }
    }

    init {
        connect()
    }

    private fun connect() {
        val token = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )

        controllerFuture = MediaController.Builder(appContext, token)
            .buildAsync()
            .also { future ->
                future.addListener(
                    {
                        runCatching {
                            val built = future.get()
                            controller = built
                            built.addListener(playerListener)
                            publishState()
                        }.onFailure {
                            _state.value = PlaybackStateSnapshot(isConnected = false)
                        }
                    },
                    MoreExecutors.directExecutor()
                )
            }
    }

    fun withController(block: (MediaController) -> Unit) {
        val current = controller ?: return
        block(current)
        publishState()
    }

    fun refreshPosition() {
        publishState()
    }

    fun release() {
        controller?.removeListener(playerListener)
        controller = null

        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null

        _state.value = PlaybackStateSnapshot(isConnected = false)
    }

    private fun publishState() {
        val current = controller
        if (current == null) {
            _state.value = PlaybackStateSnapshot(isConnected = false)
            return
        }

        val queue = buildQueue(current)
        val currentIndex = current.currentMediaItemIndex
        val currentSong = queue.getOrNull(currentIndex)

        val rawDuration = current.duration
        val resolvedDuration = when {
            rawDuration > 0L -> rawDuration
            currentSong != null -> currentSong.duration
            else -> 0L
        }

        _state.value = PlaybackStateSnapshot(
            isConnected = true,
            queue = queue,
            currentSong = currentSong,
            currentIndex = currentIndex,
            isPlaying = current.isPlaying,
            playbackState = current.playbackState,
            currentPositionMs = current.currentPosition.coerceAtLeast(0L),
            durationMs = resolvedDuration.coerceAtLeast(0L),
            bufferedPositionMs = current.bufferedPosition.coerceAtLeast(0L),
            shuffleEnabled = current.shuffleModeEnabled,
            repeatMode = current.repeatMode
        )
    }

    private fun buildQueue(controller: MediaController): List<Song> {
        return buildList {
            repeat(controller.mediaItemCount) { index ->
                add(controller.getMediaItemAt(index).toSong())
            }
        }
    }

    private fun MediaItem.toSong(): Song {
        val metadata = mediaMetadata
        val extras: Bundle? = metadata.extras

        val localUri = localConfiguration?.uri?.toString().orEmpty()

        return Song(
            id = extras?.getLong(PlaybackManager.EXTRA_SONG_ID)
                ?: mediaId.toLongOrNull()
                ?: 0L,
            title = metadata.title?.toString().orEmpty(),
            artist = metadata.artist?.toString().orEmpty(),
            album = extras?.getString(PlaybackManager.EXTRA_ALBUM)
                ?: metadata.albumTitle?.toString().orEmpty(),
            duration = extras?.getLong(PlaybackManager.EXTRA_DURATION_MS) ?: 0L,
            contentUri = localUri,
            albumArtUri = extras?.getString(PlaybackManager.EXTRA_ALBUM_ART_URI)
                ?: metadata.artworkUri?.toString(),
            mimeType = extras?.getString(PlaybackManager.EXTRA_MIME_TYPE)
                ?: localConfiguration?.mimeType,
            displayName = extras?.getString(PlaybackManager.EXTRA_DISPLAY_NAME)
        )
    }
}
