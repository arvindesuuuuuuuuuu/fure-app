package com.example.fure.playback

import android.net.Uri
import android.os.Bundle
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.example.fure.model.Song

class PlaybackManager(
    private val connection: PlaybackConnection
) {
    fun playSongs(
        songs: List<Song>,
        startIndex: Int,
        playWhenReady: Boolean = true
    ) {
        if (songs.isEmpty()) return
        if (startIndex !in songs.indices) return

        val mediaItems = songs.map { it.toMediaItem() }

        connection.withController { controller ->
            controller.setMediaItems(mediaItems, startIndex, 0L)
            controller.prepare()
            controller.playWhenReady = playWhenReady
            if (playWhenReady) controller.play()
        }
    }

    fun playSong(song: Song, songs: List<Song>) {
        val index = songs.indexOfFirst { it.id == song.id }
        if (index >= 0) {
            playSongs(songs, index, playWhenReady = true)
        }
    }

    fun playQueueFromIndex(index: Int) {
        connection.withController { controller ->
            if (controller.mediaItemCount == 0) return@withController
            if (index !in 0 until controller.mediaItemCount) return@withController

            controller.seekToDefaultPosition(index)
            controller.playWhenReady = true
            controller.play()
        }
    }

    fun togglePlayPause() {
        connection.withController { controller ->
            if (controller.mediaItemCount == 0) return@withController
            if (controller.isPlaying) controller.pause() else controller.play()
        }
    }

    fun play() {
        connection.withController { controller ->
            if (controller.mediaItemCount == 0) return@withController
            controller.play()
        }
    }

    fun pause() {
        connection.withController { controller ->
            if (controller.mediaItemCount == 0) return@withController
            controller.pause()
        }
    }

    fun seekTo(positionMs: Long) {
        connection.withController { controller ->
            if (controller.mediaItemCount == 0) return@withController
            controller.seekTo(positionMs.coerceAtLeast(0L))
        }
    }

    fun next() {
        connection.withController { controller ->
            if (controller.mediaItemCount == 0) return@withController

            if (controller.hasNextMediaItem()) {
                controller.seekToNextMediaItem()
            } else if (controller.repeatMode == Player.REPEAT_MODE_ALL && controller.mediaItemCount > 0) {
                controller.seekToDefaultPosition(0)
            }
        }
    }

    fun previous() {
        connection.withController { controller ->
            if (controller.mediaItemCount == 0) return@withController

            if (controller.currentPosition > PREVIOUS_RESET_THRESHOLD_MS) {
                controller.seekTo(0L)
            } else if (controller.hasPreviousMediaItem()) {
                controller.seekToPreviousMediaItem()
            } else {
                controller.seekTo(0L)
            }
        }
    }

    fun setShuffleEnabled(enabled: Boolean) {
        connection.withController { controller ->
            controller.shuffleModeEnabled = enabled
        }
    }

    fun cycleRepeatMode() {
        connection.withController { controller ->
            controller.repeatMode = when (controller.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun clearQueue() {
        connection.withController { controller ->
            controller.clearMediaItems()
            controller.stop()
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        connection.withController { controller ->
            if (controller.mediaItemCount <= 1) return@withController
            if (fromIndex !in 0 until controller.mediaItemCount) return@withController
            if (toIndex !in 0 until controller.mediaItemCount) return@withController
            if (fromIndex == toIndex) return@withController

            controller.moveMediaItem(fromIndex, toIndex)
        }
    }

    fun stopPlaybackAndClose() {
        connection.withController { controller ->
            controller.pause()
            controller.stop()
            controller.clearMediaItems()
        }
    }

    private fun Song.toMediaItem(): MediaItem {
        val extras = Bundle().apply {
            putLong(EXTRA_SONG_ID, id)
            putLong(EXTRA_DURATION_MS, duration)
            putString(EXTRA_ALBUM, album)
            putString(EXTRA_ALBUM_ART_URI, albumArtUri)
            putString(EXTRA_MIME_TYPE, mimeType)
            putString(EXTRA_DISPLAY_NAME, displayName)
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(albumArtUri?.toUri())
            .setExtras(extras)
            .build()

        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(Uri.parse(contentUri))
            .setMimeType(mimeType)
            .setMediaMetadata(metadata)
            .build()
    }

    companion object {
        const val EXTRA_SONG_ID = "extra_song_id"
        const val EXTRA_DURATION_MS = "extra_duration_ms"
        const val EXTRA_ALBUM = "extra_album"
        const val EXTRA_ALBUM_ART_URI = "extra_album_art_uri"
        const val EXTRA_MIME_TYPE = "extra_mime_type"
        const val EXTRA_DISPLAY_NAME = "extra_display_name"

        private const val PREVIOUS_RESET_THRESHOLD_MS = 3_000L
    }
}
