# Fure

Fure is a local Android music player built with Jetpack Compose and Media3.

It focuses on a clean Now Playing experience, local-library browsing, playlists, theme customization, and background playback.

## Features

- Local song scanning from device storage
- Track, album, artist, and playlist browsing
- Recently added default sorting for tracks
- Favorites and custom playlists
- Multi-select add-to-playlist from the library
- Album detail view with full track listing
- Now Playing screen with queue, swipe next/previous, shuffle, and repeat
- Background playback with media notification controls
- Notification tap opens directly to Now Playing
- Playback stops and notification closes when the app task is removed
- Built-in themes plus a custom accent theme
- Best-effort bit-perfect audio preference using Media3 audio offload settings
- FLAC detection when exposed by MediaStore

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- AndroidX Media3
- Navigation Compose
- Coil

## Project Structure

- `app/src/main/java/com/example/fure/ui` - Compose screens and navigation
- `app/src/main/java/com/example/fure/playback` - Media3 playback, service, and player state
- `app/src/main/java/com/example/fure/data` - preferences and local music loading
- `app/src/main/java/com/example/fure/model` - app models

## Requirements

- Android Studio
- Android SDK 35
- JDK 17
- Android 7.0+ (`minSdk 24`)

## Run Locally

```bash
git clone git@github.com:arvindesuuuuuuuuuu/fure-app.git
cd fure-app
./gradlew :app:assembleDebug
```

Or open the project in Android Studio and run the `app` configuration on a device or emulator.

## Permissions

Fure requests:

- `READ_MEDIA_AUDIO` on Android 13+
- `READ_EXTERNAL_STORAGE` on older Android versions
- `POST_NOTIFICATIONS`
- foreground media playback service permissions

## Notes

- The bit-perfect setting is best-effort. On Android, the final output path still depends on device support, codec support, output route, and system audio behavior.
- Local playback is the primary focus of the app right now.

## Build

Verified with:

```bash
./gradlew :app:assembleDebug
```

## License

No license file has been added yet.
