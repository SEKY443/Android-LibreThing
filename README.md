# Librething

Turn an old Android (**Android 7.0 or newer**) phone or tablet into a **Spotify Connect receiver** — the kind that shows up
right inside the Spotify app as a device you can send music to, no cable or pairing required.

Librething runs the real Spotify Connect protocol on the device itself. Once it's set up, you
just open Spotify on your phone or laptop, tap the Connect icon, pick the device, and your music
starts playing through whatever speaker or headphones are plugged into it — even after you close
Spotify on your other device. It keeps running in the background like a dedicated speaker would.

## What's new in 1.5

- **A clock for the black screen** — put it together yourself on a grid: drag parts where you
  want them, pull the corner dot to stretch the characters, and keep separate layouts for portrait
  and landscape. Parts include hours, minutes, seconds, dates, weekday, battery, the current song,
  your next alarm and your own text, in any Google Fonts typeface.
- **Android screensaver** — pick LibreThing in Android's screensaver settings and the app
  itself becomes your screensaver, or just its clock.
- **Search and playlists** — find songs, albums, artists and playlists with cover art, play them or
  add songs to the queue, and create or remove your own playlists. Catalog search is experimental
  and has to be switched on in Settings.
- **Control other devices** (optional) — while another Spotify Connect device is playing, the main
  screen shows its track and cover, and the buttons, seek bar and volume slider control it.
- **Long-press menu and combined panel** — hold a main screen button for search, queue, playlists,
  devices and settings, or merge them into one tabbed panel. Each button can be shown, moved into
  the panel or hidden.
- **Red light filter by room light** — besides a schedule, the filter can come on when the light
  sensor reads dark, below a level you choose.
- **Symmetric display** (fullscreen) — use the camera cutout area, or mirror it with an equal blank
  strip on the other side.
- **Tidier settings** in categories that open on tap, and cover art in the play queue.

## What it can do

- **Works like a real Spotify Connect device** — appears automatically to any Spotify app on the
  same Wi-Fi network, or you can sign in directly to use it in a different network.
- **Runs in the background**, even with the screen off, so the device can sit in a corner like an
  actual speaker. (which is exactly how I use my own setup)
- **Material Express style player** - transfer your phone into a Car thing like device.
- **Gesture controls** (optional) — double-tap the cover art to play/pause, swipe to skip tracks
  or adjust volume, with adjustable haptic feedback. Can be scoped to just the cover art or
  expanded to the whole screen, and works the same way while fake-sleeping.
- **Fake sleep** — dims the screen to pure black while still playing, to protect OLED screens
  from burn-in and stop the display from being a distraction. Fades to black automatically after
  a period of inactivity, or trigger it yourself with one tap. It can show a dim clock that you
  arrange yourself.
- **OLED protection** (optional) — for when the dashboard just sits there for hours: nudge
  everything on screen by a few pixels once a minute, or dim the screen by blacking out
  alternating pixels in a checkerboard, so nothing stays lit in the exact same spot the whole time.
- **Display filters** (optional) — schedule a grayscale or red-light-only mode for certain hours
  (overnight, say), or let the red one follow the room's light; easier on the eyes and on your
  night vision in the dark.
- **Search, queue and playlists** — browse and start music from the device itself, see what's up
  next, and move playback between your Spotify Connect devices.
- **Auto-restart** — if the background player crashes for any reason, it restarts itself
  automatically instead of just going silent.
- **Dynamic color supported** and a few background styles (plain, pure black, or a blurred version of
  the album art).
- **Cross-network connectivity** — sign in directly (interactive browser login, a device code you
  enter on another device, or a cached token) and it'll show up in your Spotify Connect list from
  anywhere, not just when you're on the same Wi-Fi network as it.
- **Your own clock font** — the clock editor downloads the typeface you pick from Google Fonts
  (so Google sees that request) and keeps it on the device.
- **Checks for updates** (optional, on by default) — looks for a newer release on GitHub once or
  twice a day and lets you know, with a one-tap link to go grab it.
- **A log screen** if something isn't working, so you can see what's going on instead of guessing.
- **Hardware button support** — media keys on a Bluetooth speaker or headset (play/pause/skip)
  control playback directly, no need to touch the screen.

## Screenshots

<table>
<tr>
<td width="50%"><img src="doc/screenshot/darkThemeWithOledBlackVerticalPlayer.jpg" alt="Dark theme, OLED-black background, portrait player showing a playing track with the wavy seek bar and transport controls"></td>
<td width="50%"><img src="doc/screenshot/lightThemeWithTintBgIdle.jpg" alt="Light theme, tinted idle background, log console expanded above an idle status and the start button"></td>
</tr>
<tr>
<td align="center">OLED-black, portrait</td>
<td align="center">Tinted, idle with log console</td>
</tr>
<tr>
<td colspan="2"><img src="doc/screenshot/darkThemeWithBlurCoverArtLandscapePlayer.jpg" alt="Dark theme, blurred cover-art background, landscape player with a volume slider"></td>
</tr>
<tr>
<td colspan="2" align="center">Blurred cover art, landscape</td>
</tr>
</table>

## What you'll need

- An Android phone or tablet running **Android 7.0 or newer**.
- A network connection for the Librething device — the same Wi-Fi as the device you're casting
  from only if you're using Zeroconf discovery; any network works with a direct sign-in instead.
- A speaker or headphones plugged into (or built into) that device.

## Building it

**You'll need:** [Android Studio](https://developer.android.com/studio) (which also installs the
Android SDK/NDK for you), and the [Go](https://go.dev/dl/) programming language.

1. **Download this project** (`git clone` it, or use Android Studio's "Get from VCS").
2. **Build the audio engine.** This project plays music using `go-librespot`, an open-source
   Spotify Connect implementation, compiled to run directly on Android. Open a terminal in the
   project folder and run:

   ```shell
   export ANDROID_NDK_HOME=$HOME/Library/Android/sdk/ndk/<your-installed-version>
   ./scripts/build-go-native.sh
   ```

   This downloads and compiles everything needed automatically — it just takes a few minutes.
   (Not sure of your NDK version/path? Open Android Studio → Settings → Languages & Frameworks →
   Android SDK → SDK Tools tab, and check what's installed under "NDK".)

3. **Open the project in Android Studio** and press Run, with your Android device connected over
   USB (with [USB debugging](https://developer.android.com/studio/debug/dev-options) turned on).

   Or, to build an installable file instead:

   ```shell
   ./gradlew assembleDebug
   ```

   This produces a few files under `app/build/outputs/apk/debug/` — install
   `app-arm64-v8a-debug.apk` on most modern phones, or `app-universal-debug.apk` if you're not
   sure which one fits (bigger file, but works everywhere).

## Setting it up the first time

1. Open the app and allow the notification permission when asked (needed to show what's
   currently playing).
2. Go to **Settings** and give your device a name — this is what shows up in Spotify's device
   list.
3. Still in Settings, tap **"Disable battery optimization for this app"**. Without this, Android
   will eventually pause the app in the background and Spotify Connect will stop working after a
   while.
4. Back on the main screen, tap the power button to start it. Once it says **"Discoverable"**,
   it's ready.
5. Open Spotify on any device (on the same Wi-Fi if you are using zeroconf mode), tap the Connect icon (bottom-left, looks like a
   speaker with a wifi symbol), and your device should appear in the list.

That's it — pick a song and it'll start playing through your device's speaker.

## Everyday use

- **Play / pause / skip** — same controls you'd expect, right on the main screen.
- **Volume** — drag the volume slider, or use your device's physical volume buttons.
- **Gestures** (if turned on in Settings) — double-tap to play/pause, swipe left/right to skip,
  swipe up/down for volume; works on the cover art, or anywhere on screen if the full-screen
  option is on.
- **Fake sleep** — tap the moon icon (or it happens automatically) to blank the screen while
  keeping the music going; tap the screen again to wake it back up.
- **Long press** the middle button (or an icon under it) for search, the queue and playlists,
  devices and settings.
- **Clock** — in Settings → Clock, switch it on for the black screen and tap **Customize clock**
  to arrange it.
- **Screensaver** — pick LibreThing in Android's screensaver settings (Settings → Gestures and
  screen has a shortcut there, the choice of what it shows, and a switch to withdraw it).
  It follows the app's settings, auto sleep included (on Android 12 and older it shows only the
  main screen, without search or playlist editing). If a system clock
  takes over in a dark room, turn off **Low light mode** in Android's screensaver settings.
- **Settings** are grouped into categories that open on tap: appearance and main screen, buttons
  and panel, playback, gestures and screen, clock, connection and account, and the app itself
  (autostart, crash recovery and so on).
- If something's not working, open the **log** (the terminal icon) to see what the app is
  actually doing — it's the fastest way to tell whether it's a Wi-Fi problem, a login problem, or
  something else. (And it also looks cool)

## Where the audio engine comes from

Librething doesn't reimplement Spotify Connect itself — all of that comes from
[**go-librespot**](https://github.com/devgianlu/go-librespot) by
[**devgianlu**](https://github.com/devgianlu), a well-established, open-source Spotify Connect
player. This app builds that engine to run natively on Android and wraps it in a proper mobile
UI, background service, and settings screen.

This project actually started as **go-librespot-termux**, a way to run `go-librespot` on Android
through Termux — a workaround, not a real app. After seeing dedicated Spotify Connect gadgets
like the Car Thing, it made more sense to build this into an actual Android app instead: same
underlying engine, but running natively with its own interface, no Termux needed. The engine is
still built from that fork
([`SEKY443/go-librespot-termux`](https://github.com/SEKY443/go-librespot-termux)), which carries
a handful of Android-specific fixes — most of which have since been contributed back upstream.

## A quick licensing note

`go-librespot` is licensed under **GPLv3**. This app ships it as a separate program that it
launches and talks to — it isn't merged into the app's own code. If you build and share a copy of
this app, you're expected to also make the corresponding `go-librespot` source available (see
`scripts/build-go-native.sh` for the exact version used) and not stop anyone from rebuilding or
swapping out that engine themselves. This isn't legal advice — if you're planning to publish this
more widely, it's worth having someone qualified confirm that's fine for wherever you're
distributing it.
