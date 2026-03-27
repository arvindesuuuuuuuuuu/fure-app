package com.example.fure.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.example.fure.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MusicRepository(
    private val context: Context
) {
    suspend fun loadSongs(): List<Song> = withContext(Dispatchers.IO) {
        if (!hasAudioPermission()) return@withContext emptyList()
        querySongs()
    }

    suspend fun getSongById(songId: Long): Song? = withContext(Dispatchers.IO) {
        if (!hasAudioPermission()) return@withContext null

        val collection: Uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.ALBUM_ID
        )
        val selection = "${MediaStore.Audio.Media._ID} = ? AND ${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val selectionArgs = arrayOf(songId.toString())

        context.contentResolver.query(
            collection,
            projection,
            selection,
            selectionArgs,
            null
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return@withContext null

            val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dateAddedIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val albumIdIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

            val id = cursor.getLong(idIndex)
            val rawTitle = cursor.getString(titleIndex)
            val rawArtist = cursor.getString(artistIndex)
            val rawAlbum = cursor.getString(albumIndex)
            val durationMs = cursor.getLong(durationIndex)
            val dateAddedSeconds = cursor.getLong(dateAddedIndex)
            val albumId = cursor.getLong(albumIdIndex)

            val contentUri = ContentUris.withAppendedId(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                id
            )

            return@withContext Song(
                id = id,
                title = sanitizeTitle(rawTitle),
                artist = sanitizeArtist(rawArtist),
                album = sanitizeAlbum(rawAlbum),
                duration = durationMs,
                dateAdded = dateAddedSeconds,
                contentUri = contentUri.toString(),
                albumArtUri = buildAlbumArtUri(albumId)
            )
        }

        null
    }

    fun hasRequiredAudioPermission(): Boolean = hasAudioPermission()

    private fun querySongs(): List<Song> {
        val songsById = linkedMapOf<Long, Song>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME
        )
        val selection = buildString {
            append("${MediaStore.Audio.Media.IS_MUSIC} != 0")
            append(" AND ${MediaStore.Audio.Media.DURATION} > 0")
        }
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        mediaCollections().forEach { collection ->
            context.contentResolver.query(
                collection,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dateAddedIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                val albumIdIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val mimeTypeIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
                val displayNameIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idIndex)
                    val mimeType = cursor.getString(mimeTypeIndex)
                    val displayName = cursor.getString(displayNameIndex)

                    if (!isSupportedAudioFile(mimeType, displayName)) continue

                    val rawTitle = cursor.getString(titleIndex)
                    val rawArtist = cursor.getString(artistIndex)
                    val rawAlbum = cursor.getString(albumIndex)
                    val durationMs = cursor.getLong(durationIndex)
                    val dateAddedSeconds = cursor.getLong(dateAddedIndex)
                    val albumId = cursor.getLong(albumIdIndex)

                    songsById[id] = Song(
                        id = id,
                        title = sanitizeTitle(rawTitle),
                        artist = sanitizeArtist(rawArtist),
                        album = sanitizeAlbum(rawAlbum),
                        duration = durationMs,
                        dateAdded = dateAddedSeconds,
                        contentUri = ContentUris.withAppendedId(collection, id).toString(),
                        albumArtUri = buildAlbumArtUri(albumId),
                        mimeType = mimeType
                    )
                }
            }
        }

        return songsById.values.sortedByDescending { it.dateAdded }
    }

    private fun mediaCollections(): List<Uri> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            listOf(MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL))
        } else {
            listOf(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI)
        }
    }

    private fun isSupportedAudioFile(mimeType: String?, displayName: String?): Boolean {
        val normalizedMimeType = mimeType?.lowercase()
        if (normalizedMimeType != null) {
            if (normalizedMimeType.startsWith("audio/")) return true
            if (normalizedMimeType == "application/ogg") return true
        }

        val normalizedName = displayName?.lowercase() ?: return false
        return supportedExtensions.any(normalizedName::endsWith)
    }

    private fun hasAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun buildAlbumArtUri(albumId: Long): String? {
        if (albumId <= 0L) return null

        return ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"),
            albumId
        ).toString()
    }

    private fun sanitizeTitle(value: String?): String {
        return value
            ?.takeIf { it.isNotBlank() }
            ?: "Unknown title"
    }

    private fun sanitizeArtist(value: String?): String {
        if (value.isNullOrBlank()) return "Unknown artist"
        if (value == MediaStore.UNKNOWN_STRING) return "Unknown artist"
        return value
    }

    private fun sanitizeAlbum(value: String?): String {
        if (value.isNullOrBlank()) return "Unknown album"
        if (value == MediaStore.UNKNOWN_STRING) return "Unknown album"
        return value
    }

    companion object {
        private val supportedExtensions = listOf(
            ".mp3",
            ".m4a",
            ".aac",
            ".wav",
            ".ogg",
            ".opus",
            ".flac",
            ".mid",
            ".midi"
        )
    }
}
