# Player Stream — Reka Bentuk (v1)

Tarikh: 2026-12-03 · Status: diluluskan

## 1. Tujuan

Satu app Android "hub" bernama **Player Stream** untuk digunakan dalam kereta. Ia kumpulkan 6 servis dalam satu skrin yang bersih, cantik dan minimalis: **Google, Maps, YouTube, YouTube Music, Netflix, TikTok**. Rupa app mesti ikut mockup yang dah diluluskan (`/home/user/player-stream-mockup/`, skrin 01–04): tema gelap, kad besar yang senang ditekan, landskap.

Pengguna: pemilik Proton Saga MC3 yang guna Android Auto dari telefon. App ini jalan di **telefon** (dan di head unit Android kalau satu hari nanti radio ditukar).

## 2. Matlamat

- Home: 6 kad app (grid 3×2), status Parked/Memandu, jam.
- Buka setiap servis dengan satu sentuhan.
- **Single screen:** buka satu app penuh skrin.
- **Split screen:** dua app sebelah-menyebelah (lalai: Maps + YouTube).
- **Mod memandu:** bila kereta bergerak, app video dikunci; Maps, YouTube Music dan Google kekal boleh guna.
- Dua bahasa: **English** dan **Bahasa Melayu**, boleh ditukar di Tetapan.
- Fail APK yang boleh dipasang terus di telefon.

## 3. Bukan matlamat

- Tak keluar di skrin Saga melalui Android Auto. Android Auto tak benarkan app lukis layout sendiri.
- Tak diterbitkan di Play Store untuk v1.
- Tak ambil audio YouTube untuk dimainkan di latar belakang (melanggar peraturan YouTube). Untuk audio, guna app YouTube Music.
- Tak main Netflix di dalam app (sekatan DRM). Netflix dibuka melalui app Netflix asal.

## 4. Anti-matlamat (gagal walaupun "berfungsi")

- Tunjuk video kepada pemandu semasa kereta bergerak.
- Rupa yang serabut atau butang kecil yang susah ditekan dalam kereta.

## 5. Kekangan

- Android Auto hanya tunjuk app dalam template Google. Layout kita cuma boleh jalan di telefon atau tablet, atau di head unit Android.
- App lain (YouTube, Netflix, TikTok) ialah app berasingan. Player Stream boleh **buka** app-app itu, tapi tak boleh kawal atau baca apa yang sedang dimainkan di dalamnya.
- Untuk bina APK, persekitaran cloud ini perlukan akses ke `dl.google.com` (Android SDK).

## 6. Pendekatan yang dipertimbangkan

| # | Pendekatan | Kelebihan | Kekurangan |
|---|---|---|---|
| **1 (dipilih)** | App hub native (Kotlin + Compose) yang buka app asal; Google di dalam app | Semua 6 app berfungsi penuh, login dan kualiti asal, rupa tepat ikut mockup | Setiap app dibuka sebagai app berasingan |
| 2 | Semua servis sebagai web di dalam app | Rasa "satu app" sepenuhnya | Netflix tak boleh main, TikTok/YouTube web lemah |
| 3 | App media rasmi Android Auto | Keluar di skrin Saga secara sah | Template Google, audio sahaja, tiada sumber audio yang boleh digunakan |

Pengguna pilih **pendekatan 1**.

## 7. Reka bentuk

**Teknologi:** Kotlin, Jetpack Compose, tema gelap sendiri (warna dan fon Inter seperti mockup). minSdk 26 (Android 8), targetSdk 35. Orientasi landskap.

**Struktur skrin**
- **Rail kiri:** logo, Home, Split, Single, Tetapan.
- **Bar atas:** salam + "Player Stream", cip Parked/Memandu, jam.
- **Home:** grid 3×2 kad app, dengan baris **"Terakhir dibuka"** di bawah.
- **Single:** tab 6 app di atas. Ketik tab untuk buka app itu penuh skrin.
- **Split:** pilih dua app (lalai Maps + YouTube). Player Stream buka app pertama, kemudian app kedua di sebelah guna split screen Android (`FLAG_ACTIVITY_LAUNCH_ADJACENT`).
- **Tetapan:** bahasa (English / Bahasa Melayu; lalai ikut bahasa telefon, kalau bukan Melayu guna English), pasangan split lalai, had kelajuan mod memandu (lalai 10 km/j).

**Bahasa:** semua teks dalam `strings.xml` (`values/` = English, `values-ms/` = Melayu). Tukar bahasa terus dalam app guna `AppCompatDelegate.setApplicationLocales`, dan pilihan disimpan selepas app ditutup.

**Cara setiap app dibuka**
- **Google:** WebView di dalam Player Stream (google.com), dengan butang kembali dan bar tab.
- **Maps, YouTube, YouTube Music, Netflix, TikTok:** buka app asal melalui intent pakej. Kalau app belum dipasang, buka halaman Play Store app itu.
- TikTok: cuba `com.ss.android.ugc.trill` (Asia Tenggara) dulu, kemudian `com.zhiliaoapp.musically`.

**Mod memandu**
- Guna kelajuan GPS. Kereta dikira bergerak bila laju > 10 km/j selama 5 saat, dan berhenti bila < 3 km/j selama 5 saat.
- Semasa memandu: kad YouTube, Netflix dan TikTok tunjuk ikon kunci "Bila berhenti". Ketik kad itu akan tunjuk mesej, dan app tak dibuka. Video di dalam WebView Google dijeda.
- Kalau kebenaran lokasi ditolak, mod memandu dimatikan dan cip status tunjuk "Lokasi dimatikan".
- Had: kalau YouTube dah dibuka sebelum kereta bergerak, Player Stream tak boleh hentikan app itu (sekatan Android).

**Kebenaran:** lokasi (untuk mod memandu) dan internet. `<queries>` untuk 6 pakej sahaja.

## 8. Ujian dan penghantaran

- Unit test untuk logik mod memandu dan senarai app.
- Ujian screenshot skrin Compose untuk banding dengan mockup.
- Bina APK debug di sini dan hantar kepada pengguna untuk dipasang di telefon.
- Kod dalam repo git `/home/user/player-stream`.

## 9. Keputusan yang dibuat oleh Claude (boleh diubah)

- "Sambung tonton" ditukar jadi **"Terakhir dibuka"**, sebab Player Stream tak boleh baca sejarah tontonan Netflix atau YouTube.
- Suhu dibuang dari bar atas untuk v1, sebab perlukan servis cuaca.
- Ikon app dilukis sendiri dalam gaya mockup, bukan logo rasmi.
- Had kelajuan mod memandu: 10 km/j.

## 10. Diserahkan kepada pembina

Animasi, jarak piksel yang tepat, struktur pakej kod, dan pilihan library ujian screenshot.
