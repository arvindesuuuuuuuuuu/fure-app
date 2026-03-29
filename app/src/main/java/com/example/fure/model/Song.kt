package com.example.fure.model

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val dateAdded: Long = 0L,
    val contentUri: String,
    val albumArtUri: String? = null,
    val trackNumber: Int = 0,
    val mimeType: String? = null,
    val displayName: String? = null
) {
    fun formatLabel(): String {
        val normalized = mimeType?.lowercase().orEmpty()
        val normalizedName = displayName?.lowercase().orEmpty()
        return when {
            "flac" in normalized -> "FLAC"
            normalizedName.endsWith(".flac") -> "FLAC"
            "wav" in normalized || "wave" in normalized -> "WAV"
            normalizedName.endsWith(".wav") || normalizedName.endsWith(".wave") -> "WAV"
            "aiff" in normalized -> "AIFF"
            normalizedName.endsWith(".aiff") || normalizedName.endsWith(".aif") || normalizedName.endsWith(".aifc") -> "AIFF"
            "alac" in normalized -> "ALAC"
            normalizedName.endsWith(".alac") -> "ALAC"
            "ape" in normalized -> "APE"
            normalizedName.endsWith(".ape") -> "APE"
            "wavpack" in normalized -> "WV"
            normalizedName.endsWith(".wv") -> "WV"
            "dsf" in normalized -> "DSF"
            normalizedName.endsWith(".dsf") -> "DSF"
            "dff" in normalized -> "DFF"
            normalizedName.endsWith(".dff") -> "DFF"
            "aac" in normalized -> "AAC"
            normalizedName.endsWith(".aac") -> "AAC"
            "mpeg" in normalized || "mp3" in normalized -> "MP3"
            normalizedName.endsWith(".mp3") -> "MP3"
            "opus" in normalized -> "OPUS"
            normalizedName.endsWith(".opus") -> "OPUS"
            "ogg" in normalized -> "OGG"
            normalizedName.endsWith(".ogg") -> "OGG"
            "m4a" in normalized || "mp4" in normalized -> "M4A"
            normalizedName.endsWith(".m4a") || normalizedName.endsWith(".mp4") || normalizedName.endsWith(".m4b") -> "M4A"
            else -> "AUTO"
        }
    }

    fun qualityLabel(): String {
        return when (formatLabel()) {
            "FLAC", "WAV", "AIFF", "ALAC", "APE", "WV", "DSF", "DFF" -> "LL"
            "AAC", "M4A", "OPUS", "OGG" -> "HQ"
            "MP3" -> "STD"
            else -> "AUTO"
        }
    }

    fun qualityDescription(): String {
        return when (qualityLabel()) {
            "LL" -> "Lossless source"
            "HQ" -> "High-quality lossy source"
            "STD" -> "Standard lossy source"
            else -> "Format not identified"
        }
    }

    fun isLosslessSource(): Boolean {
        return qualityLabel() == "LL"
    }
}
