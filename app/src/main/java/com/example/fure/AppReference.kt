package com.example.fure

import android.app.Application
import com.example.fure.data.AppPreferences
import com.example.fure.data.MusicRepository
import com.example.fure.playback.PlaybackConnection
import com.example.fure.playback.PlaybackManager

class AppReference : Application() {

    val musicRepository: MusicRepository by lazy {
        MusicRepository(this)
    }

    val appPreferences: AppPreferences by lazy {
        AppPreferences(this)
    }

    val playbackConnection: PlaybackConnection by lazy {
        PlaybackConnection(this)
    }

    val playbackManager: PlaybackManager by lazy {
        PlaybackManager(playbackConnection)
    }

    override fun onTerminate() {
        playbackConnection.release()
        super.onTerminate()
    }
}