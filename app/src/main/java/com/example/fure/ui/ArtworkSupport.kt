package com.example.fure.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

internal fun loadArtworkImageBitmap(
    context: Context,
    albumArtUri: String?,
    mediaUri: String?
): ImageBitmap? {
    return loadArtworkBitmap(context, albumArtUri, mediaUri)?.asImageBitmap()
}

internal fun loadArtworkColor(
    context: Context,
    albumArtUri: String?,
    mediaUri: String?,
    fallback: Color,
    extractor: (android.graphics.Bitmap) -> Color
): Color {
    return loadArtworkBitmap(context, albumArtUri, mediaUri)?.let(extractor) ?: fallback
}

private fun loadArtworkBitmap(
    context: Context,
    albumArtUri: String?,
    mediaUri: String?
): android.graphics.Bitmap? {
    val directBitmap = albumArtUri
        ?.takeIf { it.isNotBlank() }
        ?.let { uri ->
            loadBitmapFromUri(context, Uri.parse(uri))
        }

    if (directBitmap != null) return directBitmap

    val playableUri = mediaUri?.takeIf { it.isNotBlank() } ?: return null
    return loadEmbeddedArtwork(context, Uri.parse(playableUri))
}

private fun loadBitmapFromUri(
    context: Context,
    uri: Uri
): android.graphics.Bitmap? {
    val resolver = context.contentResolver

    runCatching {
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }.getOrNull()?.let { return it }

    return runCatching {
        resolver.openFileDescriptor(uri, "r")?.use { descriptor ->
            BitmapFactory.decodeFileDescriptor(descriptor.fileDescriptor)
        }
    }.getOrNull()
}

private fun loadEmbeddedArtwork(
    context: Context,
    uri: Uri
): android.graphics.Bitmap? {
    val embeddedBytes = readEmbeddedArtworkBytes(context, uri) ?: return null
    return BitmapFactory.decodeByteArray(embeddedBytes, 0, embeddedBytes.size)
}

private fun readEmbeddedArtworkBytes(
    context: Context,
    uri: Uri
): ByteArray? {
    createRetriever()
        ?.useEmbeddedArtwork { retriever ->
            setRetrieverDataSource(context, retriever, uri)
        }
        ?.let { return it }

    if (uri.scheme == "content" || uri.scheme == "file") {
        val path = uri.path?.takeIf { it.isNotBlank() } ?: return null
        createRetriever()
            ?.useEmbeddedArtwork { retriever ->
                retriever.setDataSource(path)
            }
            ?.let { return it }
    }

    return null
}

private fun setRetrieverDataSource(
    context: Context,
    retriever: MediaMetadataRetriever,
    uri: Uri
) {
    when (uri.scheme) {
        "file" -> retriever.setDataSource(uri.path.orEmpty())
        "content" -> {
            val descriptor = context.contentResolver.openAssetFileDescriptor(uri, "r")
                ?: throw IllegalArgumentException("Unable to open media URI: $uri")
            descriptor.use {
                retriever.setDataSource(
                    it.fileDescriptor,
                    it.startOffset,
                    it.length
                )
            }
        }
        else -> retriever.setDataSource(context, uri)
    }
}

private fun createRetriever(): MediaMetadataRetriever? {
    return runCatching { MediaMetadataRetriever() }.getOrNull()
}

private inline fun MediaMetadataRetriever.useEmbeddedArtwork(
    configure: (MediaMetadataRetriever) -> Unit
): ByteArray? {
    return try {
        configure(this)
        embeddedPicture
    } catch (_: Throwable) {
        null
    } finally {
        runCatching { release() }
    }
}
