package com.example.fure.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.example.fure.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class MusicRepository(
    private val context: Context
) {
    private data class ResolvedMetadata(
        val title: String?,
        val artist: String?,
        val album: String?,
        val durationMs: Long?
    )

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
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME
        )
        val selection = "${MediaStore.Audio.Media._ID} = ?"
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
            val mimeTypeIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val displayNameIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

            val id = cursor.getLong(idIndex)
            val rawTitle = cursor.getString(titleIndex)
            val rawArtist = cursor.getString(artistIndex)
            val rawAlbum = cursor.getString(albumIndex)
            val durationMs = cursor.getLongOrZero(durationIndex)
            val dateAddedSeconds = cursor.getLongOrZero(dateAddedIndex)
            val albumId = cursor.getLongOrZero(albumIdIndex)
            val displayName = cursor.getString(displayNameIndex)
            val mimeType = normalizeMimeType(cursor.getString(mimeTypeIndex), displayName)

            val contentUri = ContentUris.withAppendedId(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                id
            )

            return@withContext buildSong(
                id = id,
                title = rawTitle,
                artist = rawArtist,
                album = rawAlbum,
                duration = durationMs,
                dateAdded = dateAddedSeconds,
                contentUri = contentUri.toString(),
                albumArtUri = buildAlbumArtUri(albumId),
                mimeType = mimeType,
                displayName = displayName
            )
        }

        null
    }

    fun hasRequiredAudioPermission(): Boolean = hasAudioPermission()

    private fun querySongs(): List<Song> {
        val songsBySource = linkedMapOf<String, Song>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.RELATIVE_PATH
        )
        val fileProjection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.MediaColumns.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.RELATIVE_PATH
        )
        val sortOrder = "${MediaStore.MediaColumns.DATE_ADDED} DESC"

        mediaCollections().forEach { collection ->
            runCatching {
                context.contentResolver.query(
                    collection,
                    projection,
                    null,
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
                    val relativePathIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.RELATIVE_PATH)

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idIndex)
                        val mimeType = normalizeMimeType(
                            cursor.getString(mimeTypeIndex),
                            cursor.getString(displayNameIndex)
                        )
                        val displayName = cursor.getString(displayNameIndex)

                        if (!isSupportedAudioFile(mimeType, displayName)) continue

                        val rawTitle = cursor.getString(titleIndex)
                        val rawArtist = cursor.getString(artistIndex)
                        val rawAlbum = cursor.getString(albumIndex)
                        val durationMs = cursor.getLongOrZero(durationIndex)
                        val dateAddedSeconds = cursor.getLongOrZero(dateAddedIndex)
                        val albumId = cursor.getLongOrZero(albumIdIndex)
                        val contentUri = ContentUris.withAppendedId(collection, id).toString()
                        val relativePath = cursor.getString(relativePathIndex)
                        val sourceKey = buildSongSourceKey(
                            displayName = displayName,
                            relativePath = relativePath,
                            title = rawTitle,
                            artist = rawArtist,
                            album = rawAlbum,
                            durationMs = durationMs
                        )

                    songsBySource[sourceKey] = buildSong(
                        id = id,
                        title = rawTitle,
                        artist = rawArtist,
                        album = rawAlbum,
                        duration = durationMs,
                        dateAdded = dateAddedSeconds,
                        contentUri = contentUri,
                            albumArtUri = buildAlbumArtUri(albumId),
                            mimeType = mimeType,
                            displayName = displayName
                        )
                    }
                }
            }
        }

        fileCollections().forEach { collection ->
            runCatching {
                context.contentResolver.query(
                    collection,
                    fileProjection,
                    null,
                    null,
                    sortOrder
                )?.use { cursor ->
                    val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                    val titleIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.TITLE)
                    val artistIndex = cursor.getOptionalColumnIndex(MediaStore.Audio.Media.ARTIST)
                    val albumIndex = cursor.getOptionalColumnIndex(MediaStore.Audio.Media.ALBUM)
                    val durationIndex = cursor.getOptionalColumnIndex(MediaStore.Audio.Media.DURATION)
                    val dateAddedIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
                    val albumIdIndex = cursor.getOptionalColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                    val mimeTypeIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
                    val displayNameIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                    val relativePathIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)

                    while (cursor.moveToNext()) {
                        val displayName = cursor.getStringOrNull(displayNameIndex)
                        val mimeType = normalizeMimeType(
                            cursor.getStringOrNull(mimeTypeIndex),
                            displayName
                        )

                        if (!isSupportedAudioFile(mimeType, displayName)) continue

                        val rawTitle = cursor.getStringOrNull(titleIndex) ?: displayName?.substringBeforeLast('.') ?: "Unknown title"
                        val rawArtist = cursor.getStringOrNull(artistIndex)
                        val rawAlbum = cursor.getStringOrNull(albumIndex)
                        val durationMs = cursor.getLongOrZero(durationIndex)
                        val dateAddedSeconds = cursor.getLongOrZero(dateAddedIndex)
                        val albumId = cursor.getLongOrZero(albumIdIndex)
                        val relativePath = cursor.getStringOrNull(relativePathIndex)
                        val id = cursor.getLong(idIndex)
                        val sourceKey = buildSongSourceKey(
                            displayName = displayName,
                            relativePath = relativePath,
                            title = rawTitle,
                            artist = rawArtist,
                            album = rawAlbum,
                            durationMs = durationMs
                        )

                        if (songsBySource.containsKey(sourceKey)) continue

                        songsBySource[sourceKey] = buildSong(
                            id = id,
                            title = rawTitle,
                            artist = rawArtist,
                            album = rawAlbum,
                            duration = durationMs,
                            dateAdded = dateAddedSeconds,
                            contentUri = ContentUris.withAppendedId(collection, id).toString(),
                            albumArtUri = buildAlbumArtUri(albumId),
                            mimeType = mimeType,
                            displayName = displayName
                        )
                    }
                }
            }
        }

        downloadCollections().forEach { collection ->
            runCatching {
                context.contentResolver.query(
                    collection,
                    fileProjection,
                    null,
                    null,
                    sortOrder
                )?.use { cursor ->
                    val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                    val titleIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.TITLE)
                    val artistIndex = cursor.getOptionalColumnIndex(MediaStore.Audio.Media.ARTIST)
                    val albumIndex = cursor.getOptionalColumnIndex(MediaStore.Audio.Media.ALBUM)
                    val durationIndex = cursor.getOptionalColumnIndex(MediaStore.Audio.Media.DURATION)
                    val dateAddedIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
                    val albumIdIndex = cursor.getOptionalColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                    val mimeTypeIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
                    val displayNameIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                    val relativePathIndex = cursor.getOptionalColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)

                    while (cursor.moveToNext()) {
                        val displayName = cursor.getStringOrNull(displayNameIndex)
                        val mimeType = normalizeMimeType(
                            cursor.getStringOrNull(mimeTypeIndex),
                            displayName
                        )

                        if (!isSupportedAudioFile(mimeType, displayName)) continue

                        val rawTitle = cursor.getStringOrNull(titleIndex) ?: displayName?.substringBeforeLast('.') ?: "Unknown title"
                        val rawArtist = cursor.getStringOrNull(artistIndex)
                        val rawAlbum = cursor.getStringOrNull(albumIndex)
                        val durationMs = cursor.getLongOrZero(durationIndex)
                        val dateAddedSeconds = cursor.getLongOrZero(dateAddedIndex)
                        val albumId = cursor.getLongOrZero(albumIdIndex)
                        val relativePath = cursor.getStringOrNull(relativePathIndex)
                        val id = cursor.getLong(idIndex)
                        val sourceKey = buildSongSourceKey(
                            displayName = displayName,
                            relativePath = relativePath,
                            title = rawTitle,
                            artist = rawArtist,
                            album = rawAlbum,
                            durationMs = durationMs
                        )

                        if (songsBySource.containsKey(sourceKey)) continue

                        songsBySource[sourceKey] = buildSong(
                            id = id,
                            title = rawTitle,
                            artist = rawArtist,
                            album = rawAlbum,
                            duration = durationMs,
                            dateAdded = dateAddedSeconds,
                            contentUri = ContentUris.withAppendedId(collection, id).toString(),
                            albumArtUri = buildAlbumArtUri(albumId),
                            mimeType = mimeType,
                            displayName = displayName
                        )
                    }
                }
            }
        }

        runCatching {
            val downloadsDir = localDownloadsDirectory() ?: return@runCatching
            downloadsDir.walkTopDown()
                .filter { it.isFile }
                .forEach { file ->
                    val displayName = file.name
                    val mimeType = normalizeMimeType(null, displayName)
                    if (!isSupportedAudioFile(mimeType, displayName)) return@forEach

                    val relativePath = file.parentFile?.relativeToOrNull(downloadsDir)?.invariantSeparatorsPath
                        ?.let { if (it.isBlank()) "Download" else "Download/$it" }
                        ?: "Download"
                    val sourceKey = buildSongSourceKey(
                        displayName = displayName,
                        relativePath = relativePath,
                        title = displayName.substringBeforeLast('.'),
                        artist = null,
                        album = file.parentFile?.name,
                        durationMs = 0L
                    )

                    if (songsBySource.containsKey(sourceKey)) return@forEach

                    songsBySource[sourceKey] = buildSong(
                        id = -kotlin.math.abs(sourceKey.hashCode().toLong()),
                        title = null,
                        artist = null,
                        album = file.parentFile?.takeUnless { it == downloadsDir }?.name,
                        duration = 0L,
                        dateAdded = file.lastModified() / 1000L,
                        contentUri = Uri.fromFile(file).toString(),
                        albumArtUri = null,
                        mimeType = mimeType,
                        displayName = displayName
                    )
                }
        }

        return deduplicateSongs(songsBySource.values)
            .sortedByDescending { it.dateAdded }
    }

    private fun mediaCollections(): List<Uri> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            linkedSetOf(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL),
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            ).toList()
        } else {
            listOf(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI)
        }
    }

    private fun fileCollections(): List<Uri> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            linkedSetOf(
                MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL),
                MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            ).toList()
        } else {
            listOf(MediaStore.Files.getContentUri("external"))
        }
    }

    private fun downloadCollections(): List<Uri> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            linkedSetOf(
                MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL),
                MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            ).toList()
        } else {
            listOf(MediaStore.Downloads.EXTERNAL_CONTENT_URI)
        }
    }

    private fun localDownloadsDirectory(): File? {
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        return dir?.takeIf { it.exists() && it.isDirectory }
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

    private fun normalizeMimeType(mimeType: String?, displayName: String?): String? {
        val normalizedMimeType = mimeType?.trim()?.lowercase()
        if (!normalizedMimeType.isNullOrEmpty()) {
            return normalizedMimeType
        }

        val normalizedName = displayName?.trim()?.lowercase().orEmpty()
        return extensionToMimeType.entries
            .firstOrNull { (extension, _) -> normalizedName.endsWith(extension) }
            ?.value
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

    private fun buildSong(
        id: Long,
        title: String?,
        artist: String?,
        album: String?,
        duration: Long,
        dateAdded: Long,
        contentUri: String,
        albumArtUri: String?,
        mimeType: String?,
        displayName: String?
    ): Song {
        val displayNameGuess = parseDisplayName(displayName)
        val embeddedMetadata = if (
            shouldResolveMetadata(
                title = title,
                artist = artist,
                album = album,
                duration = duration,
                displayName = displayName
            )
        ) {
            readEmbeddedMetadata(contentUri)
        } else {
            null
        }

        val resolvedTitle = sanitizeTitle(
            embeddedMetadata?.title
                .takeMeaningfulMetadata()
                ?: title.takeMeaningfulMetadata()
                ?: displayNameGuess.second
        )
        val resolvedArtist = sanitizeArtist(
            embeddedMetadata?.artist
                .takeMeaningfulMetadata()
                ?: artist.takeMeaningfulMetadata()
                ?: displayNameGuess.first
        )
        val resolvedAlbum = sanitizeAlbum(
            embeddedMetadata?.album
                .takeMeaningfulMetadata()
                ?: album.takeMeaningfulMetadata()
        )
        val resolvedDuration = embeddedMetadata?.durationMs
            ?.takeIf { it > 0L }
            ?: duration

        return Song(
            id = id,
            title = resolvedTitle,
            artist = resolvedArtist,
            album = resolvedAlbum,
            duration = resolvedDuration,
            dateAdded = dateAdded,
            contentUri = contentUri,
            albumArtUri = albumArtUri,
            mimeType = mimeType,
            displayName = displayName
        )
    }

    private fun shouldResolveMetadata(
        title: String?,
        artist: String?,
        album: String?,
        duration: Long,
        displayName: String?
    ): Boolean {
        val guessed = parseDisplayName(displayName)
        return title.takeMeaningfulMetadata() == null ||
            artist.takeMeaningfulMetadata() == null ||
            album.takeMeaningfulMetadata() == null ||
            duration <= 0L ||
            guessed.first != null
    }

    private fun readEmbeddedMetadata(contentUri: String): ResolvedMetadata? {
        return runCatching {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, Uri.parse(contentUri))
                ResolvedMetadata(
                    title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE),
                    artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST),
                    album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM),
                    durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                )
            } finally {
                runCatching { retriever.release() }
            }
        }.getOrNull()
    }

    private fun parseDisplayName(displayName: String?): Pair<String?, String?> {
        val baseName = displayName
            ?.substringBeforeLast('.')
            ?.replace('_', ' ')
            ?.trim()
            .orEmpty()
        if (baseName.isBlank()) return null to null

        val separator = listOf(" - ", " – ", " — ").firstOrNull(baseName::contains)
        if (separator == null) return null to baseName

        val parts = baseName.split(separator, limit = 2)
        if (parts.size < 2) return null to baseName

        val artist = parts[0].trim().takeIf { it.isNotBlank() }
        val title = parts[1].trim().takeIf { it.isNotBlank() }
        return artist to title
    }

    private fun String?.takeMeaningfulMetadata(): String? {
        if (this.isNullOrBlank()) return null
        if (this == MediaStore.UNKNOWN_STRING) return null
        return takeIf { value ->
            value != "Unknown title" &&
                value != "Unknown artist" &&
                value != "Unknown album"
        }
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

    private fun buildSongSourceKey(
        displayName: String?,
        relativePath: String?,
        title: String?,
        artist: String?,
        album: String?,
        durationMs: Long
    ): String {
        val normalizedDisplayName = displayName?.trim()?.lowercase().orEmpty()
        val normalizedRelativePath = normalizeRelativePath(relativePath)
        if (normalizedDisplayName.isNotEmpty()) {
            return "$normalizedRelativePath|$normalizedDisplayName"
        }

        return listOf(
            title?.trim()?.lowercase().orEmpty(),
            artist?.trim()?.lowercase().orEmpty(),
            album?.trim()?.lowercase().orEmpty(),
            durationMs.toString()
        ).joinToString("|")
    }

    private fun deduplicateSongs(songs: Collection<Song>): List<Song> {
        val deduped = linkedMapOf<String, Song>()

        songs.forEach { song ->
            val identity = buildSongIdentity(song)
            val existing = deduped[identity]
            deduped[identity] = when {
                existing == null -> song
                else -> choosePreferredSong(existing, song)
            }
        }

        return deduped.values.toList()
    }

    private fun buildSongIdentity(song: Song): String {
        val normalizedTitle = song.title.identityToken(song.displayName?.substringBeforeLast('.'))
        val normalizedArtist = song.artist.identityToken()
        val normalizedAlbum = song.album.identityToken()
        val normalizedFormat = song.mimeType?.trim()?.lowercase()
            ?: song.displayName?.substringAfterLast('.', "")?.trim()?.lowercase().orEmpty()
        val durationBucket = if (song.duration > 0L) (song.duration / 1000L).toString() else "0"

        return listOf(
            normalizedTitle,
            normalizedArtist,
            normalizedAlbum,
            normalizedFormat,
            durationBucket
        ).joinToString("|")
    }

    private fun choosePreferredSong(existing: Song, candidate: Song): Song {
        val existingScore = songQualityScore(existing)
        val candidateScore = songQualityScore(candidate)
        return when {
            candidateScore > existingScore -> candidate
            candidateScore < existingScore -> existing
            candidate.dateAdded > existing.dateAdded -> candidate
            else -> existing
        }
    }

    private fun songQualityScore(song: Song): Int {
        var score = 0
        if (!song.albumArtUri.isNullOrBlank()) score += 4
        if (song.duration > 0L) score += 3
        if (song.album != "Unknown album") score += 2
        if (song.artist != "Unknown artist") score += 2
        if (song.title != "Unknown title") score += 1
        if (song.contentUri.startsWith("content://")) score += 1
        return score
    }

    private fun normalizeRelativePath(relativePath: String?): String {
        return relativePath
            ?.replace('\\', '/')
            ?.trim()
            ?.trim('/')
            ?.lowercase()
            .orEmpty()
    }

    private fun String?.identityToken(fallback: String? = null): String {
        val primary = this
            ?.takeMeaningfulMetadata()
            ?.trim()
            ?.lowercase()
        if (!primary.isNullOrBlank()) return primary

        return fallback
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.isNotBlank() }
            ?: ""
    }

    private fun android.database.Cursor.getLongOrZero(index: Int): Long {
        if (index < 0) return 0L
        return if (isNull(index)) 0L else getLong(index)
    }

    private fun android.database.Cursor.getStringOrNull(index: Int): String? {
        if (index < 0 || isNull(index)) return null
        return getString(index)
    }

    private fun android.database.Cursor.getOptionalColumnIndex(name: String): Int {
        return getColumnIndex(name)
    }

    companion object {
        private val supportedExtensions = listOf(
            ".flac",
            ".wav",
            ".aiff",
            ".aif",
            ".aifc",
            ".alac",
            ".ape",
            ".wv",
            ".dsf",
            ".dff",
            ".mp3",
            ".m4a",
            ".aac",
            ".m4b",
            ".mp4",
            ".wma",
            ".ogg",
            ".opus",
            ".mid",
            ".midi"
        )

        private val extensionToMimeType = linkedMapOf(
            ".flac" to "audio/flac",
            ".wav" to "audio/wav",
            ".aiff" to "audio/aiff",
            ".aif" to "audio/aiff",
            ".aifc" to "audio/aiff",
            ".alac" to "audio/alac",
            ".ape" to "audio/ape",
            ".wv" to "audio/wavpack",
            ".dsf" to "audio/x-dsf",
            ".dff" to "audio/x-dff",
            ".mp3" to "audio/mpeg",
            ".m4a" to "audio/mp4",
            ".m4b" to "audio/mp4",
            ".mp4" to "audio/mp4",
            ".aac" to "audio/aac",
            ".wma" to "audio/x-ms-wma",
            ".ogg" to "audio/ogg",
            ".opus" to "audio/opus",
            ".mid" to "audio/midi",
            ".midi" to "audio/midi"
        )
    }
}
