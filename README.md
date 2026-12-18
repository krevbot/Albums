# Albums

A calm, E-ink-friendly music player that puts your music, attention, and privacy first.

Albums is a music player for people who want **less noise and more music**. Browse your local collection by genre, artist, and album; build playlists; shuffle your way through your library; and enjoy a listening experience designed to stay out of your way.

Built with a focus on local music, thoughtful organization, and distraction-free listening.

> Albums is an independently maintained fork of [CalmMusic](https://github.com/davidraywilson), originally created by David Ray. This project builds on that foundation with additional development and a renewed focus on local music playback.

## Screenshots

<!-- Replace these with screenshots from Albums as the interface evolves. -->

<!--
<table>
<tr>
  <td><img src="Albums Screens/screen_1.png" alt="Albums screenshot 1"></td>
  <td><img src="Albums Screens/screen_2.png" alt="Albums screenshot 2"></td>
  <td><img src="Albums Screens/screen_3.png" alt="Albums screenshot 3"></td>
  <td><img src="Albums Screens/screen_4.png" alt="Albums screenshot 4"></td>
</tr>
</table>
-->

## What makes Albums different?

Albums is designed for people who want to spend more time listening and less time managing an app.

- **Made for E-ink:** Large typography, high contrast, and straightforward controls that work well on slower-refresh displays.
- **Your music, your way:** Browse a local collection organized around genres, artists, albums, and songs.
- **Album-focused listening:** Explore complete albums, shuffle albums, and move between albums without losing the thread of your listening session.
- **Mindful by design:** No feeds, recommendations, advertisements, or engagement tricks.
- **Privacy-respecting:** Your local music library and listening experience stay on your device.

## Features

### 1. Your local music library

- Scan the music folders you choose.
- Browse songs, albums, artists, and genres.
- Organize your collection with music metadata and album artwork.
- Sort albums by release year.
- Play your music offline, without an internet connection.

### 2. Album-focused listening

Albums puts albums at the center of the listening experience.

- Browse albums within individual genres and artists.
- Shuffle albums or individual songs.
- Skip between albums while listening.
- Keep track of your listening history.
- Pick up where you left off.

### 3. Playlists and personal organization

- Create and manage playlists.
- Add songs from your library to playlists.
- Organize music for different moods, activities, and occasions.
- Keep your collection personal and intentional.

### 4. A thoughtful Now Playing experience

- Large, readable track information.
- Simple playback and seeking controls.
- Previous and next album navigation.
- Shuffle and repeat controls.
- Lyrics display when available.
- A unified playback queue so you can see what's playing and what's coming next.

### 5. Last.fm integration

Albums supports optional Last.fm integration for people who want to keep track of their listening.

- Scrobble played tracks.
- Love tracks from the Now Playing screen.
- Connect your Last.fm account to maintain your listening history across devices.

Last.fm integration is optional. You can enjoy your local music without connecting an account.

## Getting started

1. Install Albums on a compatible Android device.
2. Open the app.
3. Navigate to **Settings → Local music**.
4. Choose the folders containing your music.
5. Let Albums scan your collection.
6. Browse your library and start listening.

Albums supports local music playback and is particularly suited to devices with E-ink displays.

**Tip:** If you add, remove, or rename music files outside the app, run a library rescan to keep your library up to date.

## Privacy

Albums is built around the idea that a music player shouldn't need to know everything about you.

- Your local music library stays on your device.
- No advertising or engagement-driven feeds.
- No account is required for local playback.
- Last.fm connectivity is optional.
- You choose which music folders the app can access.

## For developers

Albums is an Android application built with Kotlin and Jetpack Compose.

### Requirements

- Android Studio
- JDK 17
- Android SDK Platform 35+
- Android 9 (API 28) or newer

### Build from source

1. Clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync and download dependencies.
4. Select the `app` configuration.
5. Build and run on a compatible Android device or emulator.

### Useful Gradle commands

From the repository root:

- Assemble debug APK: `./gradlew :app:assembleDebug`
- Install debug build: `./
