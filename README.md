# Player Stream

A clean, minimal Android hub for in-car use: **Google, Google Maps, YouTube, YouTube Music, Netflix, TikTok** in one landscape screen, with single screen, split screen, a GPS driving mode and English / Bahasa Melayu.

## Pasang / Install

1. Salin `PlayerStream-1.0.apk` ke telefon. / Copy `PlayerStream-1.0.apk` to your phone.
2. Buka fail itu dan benarkan "Install unknown apps" bila diminta. / Open it and allow "Install unknown apps" when asked.
3. Buka Player Stream dan **benarkan lokasi**, supaya mod memandu berfungsi. / Open Player Stream and **allow location** so driving mode works.
4. Pasang app yang awak nak guna dari Play Store: Google Maps, YouTube, YouTube Music, Netflix, TikTok. Kalau belum dipasang, Player Stream buka Play Store untuk awak. / Install the apps you want from Play Store. If one is missing, Player Stream opens Play Store for you.

## Cara guna / How to use

- **Utama / Home:** tap a card to open that app. Google opens inside Player Stream.
- **Single:** pick a tab, then **Open**. Google shows inside the app.
- **Split:** pick the left and right apps, then **Start split screen**. If your phone doesn't split automatically, open Recent apps and choose Split screen.
- **Tetapan / Settings:** language, default split apps, and the speed where driving mode starts (5/10/15/20 km/h).

## Mod memandu / Driving mode

When the car goes faster than the set speed for 5 seconds, YouTube, Netflix and TikTok are locked until the car stops (under 3 km/h for 5 seconds). Google Maps, YouTube Music and Google stay usable. Video inside the in-app Google page is paused.

## Had yang diketahui / Known limits

- Android Auto doesn't allow custom layouts, so Player Stream runs on the phone (or an Android head unit), not on the Android Auto car screen.
- Player Stream opens the other apps but can't control them. If YouTube was already open before the car moved, Player Stream can't close it.
- Without location permission, driving mode is off and the status shows "Location off".

## Build

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Requires JDK 17+ and the Android SDK (platform 36). Screenshots from tests are written to `app/build/screens/`.
