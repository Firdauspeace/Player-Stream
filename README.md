# Player Stream

A clean, minimal Android hub for in-car use: **Google, Google Maps, YouTube, YouTube Music, Netflix, TikTok** in one landscape screen, with single screen, split screen, a GPS driving mode and English / Bahasa Melayu.

## Pasang / Install

1. Salin `PlayerStream-1.1.apk` ke telefon. / Copy `PlayerStream-1.1.apk` to your phone.
2. Buka fail itu dan benarkan "Install unknown apps" bila diminta. / Open it and allow "Install unknown apps" when asked.
3. Buka Player Stream dan **benarkan lokasi**, supaya mod memandu berfungsi. / Open Player Stream and **allow location** so driving mode works.
4. Pasang app yang awak nak guna dari Play Store: Google Maps, YouTube, YouTube Music, Netflix, TikTok. Kalau belum dipasang, Player Stream buka Play Store untuk awak. / Install the apps you want from Play Store. If one is missing, Player Stream opens Play Store for you.

## Cara guna / How to use

- **Utama / Home:** tap a card to open that app. Google opens inside Player Stream.
- **Single:** pick a tab, then **Open**. Google shows inside the app.
- **Split:** pick the left and right apps, then **Start split screen**. If your phone doesn't split automatically, open Recent apps and choose Split screen.
- **Tetapan / Settings:** language, default split apps, and the speed where driving mode starts (5/10/15/20 km/h).

## Android Auto (skrin kereta / car screen)

Player Stream appears in the Android Auto launcher with a simple car screen: **Home, Work, Petrol station, Food, Mosque & surau**. Tap a tile and navigation starts in Maps or Waze on the car screen. No video is shown on the car screen.

Because the app is installed outside Play Store, Android Auto hides it until you allow unknown sources (once):

1. Telefon / Phone: **Settings → Connected devices → Connection preferences → Android Auto** (or open the Android Auto app).
2. Scroll to the bottom and tap **Version** about 10 times, then confirm to turn on developer settings.
3. Menu ⋮ (top right) → **Developer settings** → turn on **Unknown sources**.
4. Back in Android Auto settings → **Customize launcher** → tick **Player Stream**.
5. Unplug and reconnect the phone to the car.

Set the Home and Work addresses in **Settings** in the phone app. Until then, those tiles tell you to set them.

## Mod memandu / Driving mode

When the car goes faster than the set speed for 5 seconds, YouTube, Netflix and TikTok are locked until the car stops (under 3 km/h for 5 seconds). Google Maps, YouTube Music and Google stay usable. Video inside the in-app Google page is paused.

## Had yang diketahui / Known limits

- Android Auto doesn't allow custom layouts, so the full Player Stream layout (app grid, split screen) runs on the phone. The car screen gets the simple destinations grid above.
- Player Stream opens the other apps but can't control them. If YouTube was already open before the car moved, Player Stream can't close it.
- Without location permission, driving mode is off and the status shows "Location off".

## Build

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Requires JDK 17+ and the Android SDK (platform 36). Screenshots from tests are written to `app/build/screens/`.
