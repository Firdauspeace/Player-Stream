# Player Stream v1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A landscape Android hub app, "Player Stream", that opens Google (in-app WebView), Maps, YouTube, YouTube Music, Netflix and TikTok from one minimal dark UI, with single/split screen, a GPS driving mode that locks video apps, and an English/Malay language setting.

**Architecture:** Single `app` module, Kotlin + Jetpack Compose, one `AppCompatActivity` hosting a Compose UI driven by `MainViewModel`. Pure logic (app catalog, launch resolution, driving state machine, recents, language default) lives in plain Kotlin classes with JVM unit tests; Android glue (intents, LocationManager, SharedPreferences, AppCompatDelegate locales) wraps them thinly. Screens are verified with Roborazzi (Robolectric) screenshots compared by eye against the approved mockup.

**Tech Stack:** Kotlin 2.3.21, AGP 8.13.2, Gradle 8.14.3 wrapper, Compose BOM 2026.12.00 (Material3), activity-compose 1.13.0, appcompat 1.7.1, lifecycle-viewmodel-compose 2.11.1, core-ktx 1.19.1, JUnit 4.13.2, Robolectric 4.18.1, Roborazzi 1.81.0. If a library's AAR metadata demands compileSdk > 36, step that one library down to its newest version that accepts 36.

**Spec:** `docs/superpowers/specs/2026-12-03-player-stream-design.md`. Approved visual reference: `/home/user/player-stream-mockup/index.html` and its PNGs `01-home.png`, `02-single.png`, `03-split-parked.png`, `04-split-driving.png`.

## Global Constraints

- applicationId / package: `com.playerstream.app`; app name "Player Stream".
- minSdk 26, targetSdk 35, compileSdk 36. Orientation `sensorLandscape`.
- `ANDROID_HOME=/opt/android-sdk` (platforms 35, 36; build-tools 35.0.0, 36.0.0 already installed). `local.properties`: `sdk.dir=/opt/android-sdk` (gitignored).
- All user-visible text in `res/values/strings.xml` (English) and `res/values-ms/strings.xml` (Malay); no hard-coded UI strings in Kotlin.
- Colors (from mockup): bg `#0A0C10`, panel `#12151B`, panel2 `#181C24`, line `#0FFFFFFF` (white 6%), text `#F3F5F8`, muted `#8A93A3`, dim `#5B6372`, accent `#7C9CFF`, parked green `#34D399`, driving amber `#FBBF24`; app accents Google `#8AB4F8`, Maps `#34D399`, YouTube `#FF3B30`, YouTube Music `#FF2D55`, Netflix `#E50914`, TikTok `#25F4EE`.
- Font: Inter from `/usr/share/fonts/opentype/inter/` (Inter-Regular, -Medium, -SemiBold, -Bold `.otf`) copied to `app/src/main/res/font/inter_regular.otf` etc. (OFL licence; copy `LICENSE` text not required in-app for v1).
- Shapes from mockup: tiles radius 26dp, chips fully rounded, rail 96dp wide, touch targets ≥ 56dp.
- Driving: DRIVING when speed > threshold (default 10 km/h, options 5/10/15/20) continuously for 5 s; PARKED when speed < 3 km/h continuously for 5 s. Video apps = YouTube, Netflix, TikTok.
- Package names: Maps `com.google.android.apps.maps`; YouTube `com.google.android.youtube`; YouTube Music `com.google.android.apps.youtube.music`; Netflix `com.netflix.mediaclient`; TikTok `com.ss.android.ugc.trill` then `com.zhiliaoapp.musically`. Google is in-app (`https://www.google.com`).
- Language default: device language `ms` → Malay, anything else → English.
- No feature may show video while DriveStatus is DRIVING.
- Commits end with the two attribution lines:
  `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>` and `Claude-Session: https://claude.ai/code/session_01Mf7p4fvF1V6Rf5m3jrN2n6`.

## Review Focus

1. **Location permission denied** → status chip shows "Location off", driving mode inactive, every app still opens, no crash. (Task 2 `canOpen` test, Task 3 monitor test.)
2. **App not installed** (e.g. neither TikTok package present) → opens Play Store page for the first package; if no Play Store app, opens `https://play.google.com/store/apps/details?id=<pkg>` in a browser. (Task 2 `resolveLaunchTarget` tests.)
3. **GPS noise** → a single 15 km/h spike at a traffic light must not lock apps; a few seconds at 0 km/h in a jam must not unlock them; readings without speed (`hasSpeed()==false`) are ignored; losing GPS keeps the last state. (Task 3 tests.)
4. **Missing translation** → every key in `values/strings.xml` exists in `values-ms/strings.xml` and vice versa. (Task 4 parity test.)
5. **Split with the same app on both sides** → picker never allows it; choosing the app already on the other side swaps the two. (Task 8 `SplitPair` test.)

---

## File Structure

```
settings.gradle.kts, build.gradle.kts, gradle.properties, gradle/libs.versions.toml, gradlew(+wrapper), .gitignore
app/build.gradle.kts
app/src/main/AndroidManifest.xml
app/src/main/res/{values,values-ms}/strings.xml, values/themes.xml, xml/locales_config.xml, font/inter_*.otf, mipmap-anydpi-v26/ic_launcher.xml, drawable/ic_launcher_foreground.xml
app/src/main/java/com/playerstream/app/
  MainActivity.kt                 — AppCompatActivity, setContent { PlayerStreamApp(vm) }, permission request
  MainViewModel.kt                — UI state + intents (navigation, open app, split, settings)
  apps/StreamApp.kt               — enum catalog (ids, packages, isVideo, accent, string res)
  apps/LaunchTarget.kt            — sealed LaunchTarget + resolveLaunchTarget() + canOpen()
  apps/AppLauncher.kt             — Android intents (launch, adjacent, Play Store fallback)
  driving/DrivingDetector.kt      — pure state machine
  driving/DrivingMonitor.kt       — LocationManager → detector → StateFlow<DriveStatus>
  settings/SettingsStore.kt       — SharedPreferences: split pair, speed threshold, recents
  settings/Recents.kt             — pure pushRecent()
  settings/LanguageManager.kt     — default tag + AppCompatDelegate apply/read
  ui/theme/{Color,Type,Theme}.kt
  ui/components/{Rail,TopBar,StatusChip,AppIcon,AppTile,AppTabs}.kt
  ui/screens/{HomeScreen,SingleScreen,GoogleWebView,SplitScreen,SettingsScreen}.kt
  ui/PlayerStreamApp.kt           — Row(rail, destination content)
app/src/test/java/com/playerstream/app/... — unit + Roborazzi tests
```

---

### Task 1: Project scaffold, theme, fonts, green build

**Files:**
- Create: root Gradle files, `gradle/libs.versions.toml`, wrapper, `.gitignore`, `local.properties`, `app/build.gradle.kts`, `AndroidManifest.xml`, `res/values/themes.xml`, `res/font/inter_*.otf`, launcher icon, `ui/theme/{Color,Type,Theme}.kt`, `MainActivity.kt`
- Test: `app/src/test/java/com/playerstream/app/SmokeScreenshotTest.kt`

**Interfaces:**
- Produces: `object PsColors` (all Global Constraints colors as `Color` vals: `Bg, Panel, Panel2, Line, Text, Muted, Dim, Accent, Parked, Driving, Google, Maps, YouTube, YouTubeMusic, Netflix, TikTok`); `val Inter: FontFamily`; `@Composable fun PlayerStreamTheme(content: @Composable () -> Unit)` (dark Material3 scheme from PsColors, Inter typography).

- [ ] **Step 1:** Generate wrapper: `cd /home/user/player-stream && /opt/gradle/bin/gradle wrapper --gradle-version 8.14.3`. Expected: `gradlew` exists.
- [ ] **Step 2:** Write Gradle files with the Tech Stack versions; plugins `com.android.application`, `org.jetbrains.kotlin.android`, `org.jetbrains.kotlin.plugin.compose`, `io.github.takahirom.roborazzi`. `testOptions.unitTests.isIncludeAndroidResources = true`. JVM target 17. `.gitignore`: `.gradle/ build/ local.properties *.iml .idea/ app/build/`.
- [ ] **Step 3:** Manifest: `MainActivity` exported launcher, `android:screenOrientation="sensorLandscape"`, `android:configChanges` left default (activity recreates on locale change), theme `Theme.PlayerStream` (parent `Theme.AppCompat.NoActionBar`, windowBackground `#0A0C10`, status/nav bar `#0A0C10`). Launcher icon: adaptive icon, background `#7C9CFF`→ use solid `#0A0C10`, foreground a play triangle in a rounded square gradient `#7C9CFF`→`#25F4EE` (vector).
- [ ] **Step 4:** Write the failing smoke test:

```kotlin
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h720dp-land-xhdpi", sdk = [35])
class SmokeScreenshotTest {
  @get:Rule val compose = createComposeRule()
  @Test fun themeRendersTitle() {
    compose.setContent { PlayerStreamTheme { Text("Player Stream") } }
    compose.onNodeWithText("Player Stream").assertExists()
    compose.onRoot().captureRoboImage("build/screens/smoke.png")
  }
}
```

- [ ] **Step 5:** Run `./gradlew :app:testDebugUnitTest --tests '*SmokeScreenshotTest*'`. Expected: FAIL (PlayerStreamTheme unresolved).
- [ ] **Step 6:** Implement `PsColors`, `Inter`, `PlayerStreamTheme`; `MainActivity` sets content to a placeholder `Text("Player Stream")` inside the theme.
- [ ] **Step 7:** Run the test, then `./gradlew :app:assembleDebug`. Expected: PASS; `app/build/outputs/apk/debug/app-debug.apk` exists. If AAR metadata errors demand compileSdk > 36, downgrade that library per Tech Stack rule and record the version in `libs.versions.toml`.
- [ ] **Step 8:** Commit `chore: scaffold Player Stream Android project`.

---

### Task 2: App catalog, launch resolution, launcher

**Files:**
- Create: `apps/StreamApp.kt`, `apps/LaunchTarget.kt`, `apps/AppLauncher.kt`; Modify: `AndroidManifest.xml` (`<queries>` with the 6 packages + `com.android.vending`, `INTERNET` permission)
- Test: `app/src/test/java/com/playerstream/app/apps/LaunchTargetTest.kt`

**Interfaces:**
- Consumes: `PsColors` (Task 1); string ids `app_google`… (added in Task 4 — in this task add the 12 app name/subtitle strings to `values/strings.xml` and `values-ms/strings.xml` per the Task 4 table).
- Produces:
  - `enum class StreamApp(val id: String, @StringRes val label: Int, @StringRes val subtitle: Int, val packages: List<String>, val isVideo: Boolean, val accent: Color)` — entries in order `GOOGLE, MAPS, YOUTUBE, YOUTUBE_MUSIC, NETFLIX, TIKTOK`; `GOOGLE.packages = emptyList()`; `companion fun fromId(id: String): StreamApp?`.
  - `enum class DriveStatus { PARKED, DRIVING, LOCATION_OFF }` (lives in `apps/LaunchTarget.kt` so the pure gate has no Android deps).
  - `sealed interface LaunchTarget { object InApp; data class Package(val pkg: String); data class PlayStore(val pkg: String) }`
  - `fun resolveLaunchTarget(app: StreamApp, isInstalled: (String) -> Boolean): LaunchTarget`
  - `fun canOpen(app: StreamApp, status: DriveStatus): Boolean`
  - `class AppLauncher(private val context: Context) { fun isInstalled(pkg: String): Boolean; fun launch(app: StreamApp, adjacent: Boolean = false): LaunchTarget }` — returns the target it acted on; for `InApp` it does nothing (caller shows Google screen).

- [ ] **Step 1:** Write failing tests:

```kotlin
@Test fun googleIsInApp() = assertEquals(LaunchTarget.InApp, resolveLaunchTarget(StreamApp.GOOGLE) { true })
@Test fun installedAppLaunchesPackage() =
  assertEquals(LaunchTarget.Package("com.netflix.mediaclient"), resolveLaunchTarget(StreamApp.NETFLIX) { true })
@Test fun tiktokPrefersTrillThenMusically() {
  assertEquals(LaunchTarget.Package("com.ss.android.ugc.trill"), resolveLaunchTarget(StreamApp.TIKTOK) { true })
  assertEquals(LaunchTarget.Package("com.zhiliaoapp.musically"),
    resolveLaunchTarget(StreamApp.TIKTOK) { it == "com.zhiliaoapp.musically" })
}
@Test fun missingAppGoesToPlayStoreWithFirstPackage() =
  assertEquals(LaunchTarget.PlayStore("com.ss.android.ugc.trill"), resolveLaunchTarget(StreamApp.TIKTOK) { false })
@Test fun videoAppsBlockedOnlyWhileDriving() {
  listOf(StreamApp.YOUTUBE, StreamApp.NETFLIX, StreamApp.TIKTOK).forEach {
    assertFalse(canOpen(it, DriveStatus.DRIVING)); assertTrue(canOpen(it, DriveStatus.PARKED))
    assertTrue(canOpen(it, DriveStatus.LOCATION_OFF))
  }
  listOf(StreamApp.GOOGLE, StreamApp.MAPS, StreamApp.YOUTUBE_MUSIC).forEach { assertTrue(canOpen(it, DriveStatus.DRIVING)) }
}
@Test fun fromIdRoundTrips() = StreamApp.entries.forEach { assertEquals(it, StreamApp.fromId(it.id)) }
```

- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests '*LaunchTargetTest*'`. Expected: FAIL (unresolved).
- [ ] **Step 3:** Implement catalog, `resolveLaunchTarget`, `canOpen`. `AppLauncher.launch`: `Package` → `packageManager.getLaunchIntentForPackage(pkg)` + `FLAG_ACTIVITY_NEW_TASK` (+ `FLAG_ACTIVITY_LAUNCH_ADJACENT or FLAG_ACTIVITY_MULTIPLE_TASK` when `adjacent`); `PlayStore` → `market://details?id=pkg`, on `ActivityNotFoundException` → `https://play.google.com/store/apps/details?id=pkg`. `isInstalled` via `getLaunchIntentForPackage(pkg) != null`.
- [ ] **Step 4:** Run tests. Expected: PASS.
- [ ] **Step 5:** Commit `feat: app catalog, launch resolution and launcher`.

---

### Task 3: Driving detection

**Files:**
- Create: `driving/DrivingDetector.kt`, `driving/DrivingMonitor.kt`; Modify: manifest (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`)
- Test: `app/src/test/java/com/playerstream/app/driving/DrivingDetectorTest.kt`, `DrivingMonitorTest.kt` (Robolectric)

**Interfaces:**
- Consumes: `DriveStatus` (Task 2).
- Produces:
  - `class DrivingDetector(var startKmh: Float = 10f, val stopKmh: Float = 3f, val holdMs: Long = 5_000) { val isDriving: Boolean; fun onSpeed(kmh: Float, atMs: Long): Boolean }` — returns new `isDriving`.
  - `class DrivingMonitor(context: Context, thresholdKmh: Float) { val status: StateFlow<DriveStatus>; val speedKmh: StateFlow<Int?>; fun start(); fun stop(); fun setThreshold(kmh: Float) }` (`speedKmh` = last rounded speed, null before the first fix or when LOCATION_OFF) — `start()` with no location permission sets `LOCATION_OFF` and registers nothing; otherwise GPS updates every 1 s, ignores `!location.hasSpeed()`, feeds `speed * 3.6f`.

- [ ] **Step 1:** Write failing detector tests:

```kotlin
@Test fun startsParked() = assertFalse(DrivingDetector().isDriving)
@Test fun drivesAfterFiveSecondsAboveThreshold() {
  val d = DrivingDetector(); d.onSpeed(20f, 0); assertFalse(d.onSpeed(20f, 4_999)); assertTrue(d.onSpeed(20f, 5_000))
}
@Test fun singleSpikeDoesNotDrive() {
  val d = DrivingDetector(); d.onSpeed(15f, 0); d.onSpeed(0f, 1_000); assertFalse(d.onSpeed(15f, 6_000))
}
@Test fun shortStopKeepsDriving() {
  val d = driving(); d.onSpeed(0f, 10_000); assertTrue(d.onSpeed(0f, 14_000))
}
@Test fun parksAfterFiveSecondsBelowStop() {
  val d = driving(); d.onSpeed(2f, 10_000); assertFalse(d.onSpeed(2f, 15_000))
}
@Test fun speedBetweenStopAndStartHoldsState() {
  val d = driving(); d.onSpeed(5f, 10_000); assertTrue(d.onSpeed(5f, 30_000))
}
@Test fun thresholdIsAdjustable() {
  val d = DrivingDetector(startKmh = 20f); d.onSpeed(15f, 0); assertFalse(d.onSpeed(15f, 6_000))
}
private fun driving() = DrivingDetector().apply { onSpeed(30f, 0); onSpeed(30f, 5_000) }
```

- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests '*DrivingDetectorTest*'`. Expected: FAIL.
- [ ] **Step 3:** Implement: track `candidateSince: Long?` for the opposite condition; reset it whenever a reading doesn't satisfy that condition.
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Write failing monitor test (Robolectric): without granting permission, `DrivingMonitor(ctx, 10f).apply { start() }.status.value == DriveStatus.LOCATION_OFF`; with `shadowOf(app).grantPermissions(ACCESS_FINE_LOCATION)` and a `ShadowLocationManager` GPS fix having speed 0, status is `PARKED`.
- [ ] **Step 6:** Implement `DrivingMonitor`; run both test classes. Expected: PASS.
- [ ] **Step 7:** Commit `feat: GPS driving detection`.

---

### Task 4: Settings, recents, language and full strings

**Files:**
- Create: `settings/SettingsStore.kt`, `settings/Recents.kt`, `settings/LanguageManager.kt`, `res/xml/locales_config.xml` (`en`, `ms`); Modify: both `strings.xml`, manifest (`android:localeConfig`, `AppLocalesMetadataHolderService` with `autoStoreLocales=true`)
- Test: `settings/RecentsTest.kt`, `settings/LanguageManagerTest.kt`, `StringsParityTest.kt`

**Interfaces:**
- Consumes: `StreamApp` (Task 2).
- Produces:
  - `fun pushRecent(current: List<StreamApp>, opened: StreamApp, max: Int = 3): List<StreamApp>`
  - `class SettingsStore(context: Context) { var splitLeft: StreamApp /*default MAPS*/; var splitRight: StreamApp /*default YOUTUBE*/; var speedThresholdKmh: Int /*default 10*/; var recents: List<StreamApp> }` — SharedPreferences `player_stream`; recents stored as comma-joined ids, unknown ids dropped.
  - `object LanguageManager { const val EN = "en"; const val MS = "ms"; fun defaultTag(deviceLanguage: String): String; fun current(deviceLanguage: String = Locale.getDefault().language): String; fun apply(tag: String) }`

- [ ] **Step 1:** Write failing tests:

```kotlin
// RecentsTest
@Test fun newestFirstDedupedCappedAtThree() {
  var r = emptyList<StreamApp>()
  listOf(MAPS, YOUTUBE, NETFLIX, MAPS, TIKTOK).forEach { r = pushRecent(r, it) }
  assertEquals(listOf(TIKTOK, MAPS, NETFLIX), r)
}
// LanguageManagerTest
@Test fun malayDeviceDefaultsToMalay() = assertEquals("ms", LanguageManager.defaultTag("ms"))
@Test fun otherDevicesDefaultToEnglish() = listOf("en", "zh", "ta", "id").forEach { assertEquals("en", LanguageManager.defaultTag(it)) }
// StringsParityTest — parse src/main/res/values/strings.xml and values-ms/strings.xml with javax.xml
@Test fun bothLanguagesHaveSameKeys() = assertEquals(keys("values"), keys("values-ms"))
@Test fun noBlankValues() = listOf("values", "values-ms").forEach { dir -> values(dir).forEach { (k, v) -> assertTrue("$dir/$k blank", v.isNotBlank()) } }
```

- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests '*Recents*' --tests '*LanguageManager*' --tests '*StringsParity*'`. Expected: FAIL.
- [ ] **Step 3:** Implement. Write the full string set (this copy is fixed):

| key | English | Melayu |
|---|---|---|
| app_name | Player Stream | Player Stream |
| greeting_morning / _afternoon / _evening / _night | Good morning / Good afternoon / Good evening / Good night | Selamat pagi / Selamat tengah hari / Selamat petang / Selamat malam |
| status_parked | Parked | Parked |
| status_driving | Driving | Memandu |
| status_location_off | Location off | Lokasi dimatikan |
| nav_home / nav_split / nav_single / nav_settings | Home / Split / Single / Settings | Utama / Split / Single / Tetapan |
| section_apps | Apps | Apps |
| section_apps_hint | Tap to open | Tap untuk buka |
| section_recent | Recently opened | Terakhir dibuka |
| recent_empty | Apps you open will show here | App yang dibuka akan keluar di sini |
| app_google / app_google_sub | Google / Search & web | Google / Carian & web |
| app_maps / app_maps_sub | Maps / Navigation | Maps / Navigasi |
| app_youtube / app_youtube_sub | YouTube / Videos | YouTube / Video |
| app_ytmusic / app_ytmusic_sub | YouTube Music / Songs & playlists | YouTube Music / Lagu & playlist |
| app_netflix / app_netflix_sub | Netflix / Movies & series | Netflix / Filem & siri |
| app_tiktok / app_tiktok_sub | TikTok / Short videos | TikTok / Video pendek |
| locked_badge | When parked | Bila berhenti |
| locked_message | Video apps open when the car stops. | App video boleh dibuka bila kereta berhenti. |
| single_open | Open %1$s | Buka %1$s |
| single_not_installed | %1$s isn't installed. Get it from Play Store. | %1$s belum dipasang. Dapatkan di Play Store. |
| split_left / split_right | Left / Right | Kiri / Kanan |
| split_start | Start split screen | Mulakan split screen |
| split_hint | If your phone doesn't split automatically, open Recent apps and choose Split screen. | Kalau telefon tak split secara automatik, buka Recent apps dan pilih Split screen. |
| settings_language | Language | Bahasa |
| lang_en / lang_ms | English / Bahasa Melayu | English / Bahasa Melayu |
| settings_split_default | Default split apps | App split lalai |
| settings_speed | Driving mode starts at | Mod memandu bermula pada |
| speed_value | %1$d km/h | %1$d km/j |
| location_rationale | Allow location so video apps lock while driving. | Benarkan lokasi supaya app video dikunci semasa memandu. |
| web_back | Back | Kembali |

- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit `feat: settings store, recents and English/Malay strings`.

---

### Task 5: Shared UI components

**Files:**
- Create: `ui/components/{Rail,TopBar,StatusChip,AppIcon,AppTile,AppTabs}.kt`
- Test: `ui/ComponentsScreenshotTest.kt`, `ui/GreetingTest.kt`

**Interfaces:**
- Consumes: `PsColors`, `Inter`, `StreamApp`, `DriveStatus`.
- Produces:
  - `enum class Destination { HOME, SPLIT, SINGLE, SETTINGS, GOOGLE }`
  - `@Composable fun Rail(current: Destination, onSelect: (Destination) -> Unit)` — logo, Home, Split, Single, spacer, Settings; active item = panel2 rounded 18dp, 60dp.
  - `@StringRes fun greetingFor(hour: Int): Int` — 5–11 morning, 12–14 afternoon, 15–19 evening, else night.
  - `@Composable fun TopBar(status: DriveStatus, speedKmh: Int?, showGreeting: Boolean = true, leading: (@Composable () -> Unit)? = null)` — greeting+title (or `leading` slot for tabs), StatusChip, clock `HH:mm` updating each minute.
  - `@Composable fun StatusChip(status: DriveStatus, speedKmh: Int?)` — green dot Parked, amber dot "Driving · 62 km/h", grey dot Location off.
  - `@Composable fun AppIcon(app: StreamApp, size: Dp = 72.dp)` — drawn per mockup (gradient "G", pin, red play box, pink circle with note, red "N", tri-colour note). No official logos.
  - `@Composable fun AppTile(app: StreamApp, locked: Boolean, focused: Boolean, onClick: () -> Unit)` — 132dp tall horizontal card with accent glow; when `locked`, icon dimmed 40% and a `locked_badge` pill with lock icon replaces the arrow.
  - `@Composable fun AppTabs(selected: StreamApp?, onSelect: (StreamApp) -> Unit)` — 6 pill tabs, selected = white bg dark text; tab labels use short names (YouTube Music → "YT Music").

- [ ] **Step 1:** Write failing tests: `greetingFor(8)==R.string.greeting_morning`, `(13)` afternoon, `(18)` evening, `(23)` and `(3)` night; screenshot test rendering a Column of `TopBar(PARKED)`, `TopBar(DRIVING, 62)`, all 6 `AppTile`s (YOUTUBE locked), `AppTabs(YOUTUBE)` at qualifiers `w1280dp-h720dp-land-xhdpi`, asserting `onNodeWithText("Driving · 62 km/h")` exists and capturing `build/screens/components.png`.
- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests '*Greeting*' --tests '*ComponentsScreenshot*'`. Expected: FAIL.
- [ ] **Step 3:** Implement components matching the mockup PNGs.
- [ ] **Step 4:** Run; open `app/build/screens/components.png` and compare with mockup `01-home.png` / `02-single.png`. Expected: PASS and visually matching (spacing, radii, colors).
- [ ] **Step 5:** Commit `feat: shared UI components`.

---

### Task 6: Home screen, ViewModel, navigation wiring

**Files:**
- Create: `MainViewModel.kt`, `ui/PlayerStreamApp.kt`, `ui/screens/HomeScreen.kt`; Modify: `MainActivity.kt`, `apps/AppLauncher.kt` (implements `AppOpener`)
- Test: `MainViewModelTest.kt`, `ui/HomeScreenshotTest.kt`

**Interfaces:**
- Consumes: everything above.
- Produces:
  - `data class UiState(val destination: Destination = Destination.HOME, val status: DriveStatus = DriveStatus.LOCATION_OFF, val speedKmh: Int? = null, val recents: List<StreamApp> = emptyList(), val splitLeft: StreamApp = StreamApp.MAPS, val splitRight: StreamApp = StreamApp.YOUTUBE, val speedThresholdKmh: Int = 10, val language: String = "en", val message: Int? = null /* string res for a snackbar */)`
  - `class MainViewModel(private val settings: SettingsStore, private val launcher: AppOpener, status: StateFlow<DriveStatus>, speed: StateFlow<Int?>, private val applyLanguage: (String) -> Unit = LanguageManager::apply) : ViewModel() { val state: StateFlow<UiState>; fun navigate(d: Destination); fun openApp(app: StreamApp); fun consumeMessage() }`
  - `interface AppOpener { fun launch(app: StreamApp, adjacent: Boolean = false): LaunchTarget }` — `AppLauncher` implements it (fake in tests).
  - `openApp`: if `!canOpen` → `message = R.string.locked_message`, no launch; else `pushRecent` + persist; `GOOGLE` → `destination = GOOGLE`; others → `launcher.launch(app)`.
  - `@Composable fun HomeScreen(state: UiState, onOpen: (StreamApp) -> Unit)`.
  - `MainActivity`: requests `ACCESS_FINE_LOCATION` on first launch (shows `location_rationale` text in the request flow), builds `DrivingMonitor` with `settings.speedThresholdKmh`, `start()` in `onStart`, `stop()` in `onStop`.

- [ ] **Step 1:** Write failing ViewModel tests with a fake `AppOpener` and `MutableStateFlow` status (use `Dispatchers.setMain(UnconfinedTestDispatcher())`):
  - driving + `openApp(NETFLIX)` → fake not called, `message == R.string.locked_message`, recents unchanged.
  - parked + `openApp(NETFLIX)` → fake called with NETFLIX, `recents.first() == NETFLIX`.
  - `openApp(GOOGLE)` → `destination == GOOGLE`, fake not called.
  - driving + `openApp(YOUTUBE_MUSIC)` → fake called.
  - Home screenshot (Robolectric): driving state renders three `"When parked"` badges; capture `build/screens/home-parked.png` and `home-driving.png`.
- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests '*MainViewModel*' --tests '*HomeScreenshot*'`. Expected: FAIL.
- [ ] **Step 3:** Implement. Home = TopBar, "Apps" header + hint, 3×2 grid of AppTile (first tile `focused`), "Recently opened" row of up to 3 cards (AppIcon 52dp + name + subtitle) or `recent_empty`. Snackbar for `message`.
- [ ] **Step 4:** Run; compare `home-parked.png` with mockup `01-home.png`. Expected: PASS and visually matching.
- [ ] **Step 5:** Commit `feat: home screen and navigation`.

---

### Task 7: Single screen and Google WebView

**Files:**
- Create: `ui/screens/SingleScreen.kt`, `ui/screens/GoogleWebView.kt`; Modify: `PlayerStreamApp.kt`, `MainViewModel.kt` (`selectedSingle: StreamApp = YOUTUBE` in UiState, `fun selectSingle(app)`)
- Test: `ui/SingleScreenshotTest.kt`, extend `MainViewModelTest.kt`

**Interfaces:**
- Consumes: `AppTabs`, `TopBar(leading=…)`, `MainViewModel.openApp`.
- Produces:
  - `@Composable fun SingleScreen(state: UiState, onSelect: (StreamApp) -> Unit, onOpen: (StreamApp) -> Unit)` — tabs in TopBar leading slot; stage card (radius 26dp) shows: GOOGLE → `GoogleWebView`; other app → large `AppIcon(120.dp)`, name, white pill button `single_open`; when `!canOpen` the stage shows lock icon + `locked_message` instead of the button.
  - `@Composable fun GoogleWebView(paused: Boolean, modifier: Modifier = Modifier)` — `AndroidView` WebView, JS + DOM storage on, loads `https://www.google.com`, keeps navigation inside the WebView, `BackHandler` goes back in history; when `paused` becomes true: `evaluateJavascript("document.querySelectorAll('video,audio').forEach(m=>m.pause())")` then `onPause()`; when false: `onResume()`.
  - Destination `GOOGLE` renders `GoogleWebView` full stage with TopBar tabs (GOOGLE selected) and a back chip to Home.
  - `selectSingle(app)` sets the tab; `GOOGLE` tab shows the WebView inline (no launch).

- [ ] **Step 1:** Failing tests: `selectSingle(TIKTOK)` → `selectedSingle == TIKTOK`; screenshots `single-parked.png` (YOUTUBE selected, "Open YouTube" exists) and `single-driving.png` (YOUTUBE selected, "Video apps open when the car stops." exists, "Open YouTube" does not).
- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests '*Single*' --tests '*MainViewModel*'`. Expected: FAIL.
- [ ] **Step 3:** Implement.
- [ ] **Step 4:** Run; compare `single-parked.png` with `02-single.png`. Expected: PASS.
- [ ] **Step 5:** Commit `feat: single screen and in-app Google`.

---

### Task 8: Split screen

**Files:**
- Create: `ui/screens/SplitScreen.kt`, `apps/SplitPair.kt`; Modify: `MainViewModel.kt`, `AppLauncher.kt`
- Test: `apps/SplitPairTest.kt`, extend `MainViewModelTest.kt`, `ui/SplitScreenshotTest.kt`

**Interfaces:**
- Consumes: `AppOpener.launch(app, adjacent=true)`, `canOpen`, `SettingsStore.splitLeft/Right`.
- Produces:
  - `data class SplitPair(val left: StreamApp, val right: StreamApp) { fun withLeft(app: StreamApp): SplitPair; fun withRight(app: StreamApp): SplitPair }` — choosing the app already on the other side swaps sides.
  - `MainViewModel.setSplitLeft(app)`, `setSplitRight(app)` (persist), `startSplit()`.
  - `startSplit()` rules: if either side `!canOpen` → `message = locked_message`, nothing launched. If one side is GOOGLE → launch the other with `adjacent = true`, then `destination = GOOGLE`. Otherwise launch `left` with `adjacent = true`, then after 600 ms launch `right` with `adjacent = false` (it opens in Player Stream's half). Both pushed to recents.
  - `@Composable fun SplitScreen(state: UiState, onLeft: (StreamApp) -> Unit, onRight: (StreamApp) -> Unit, onStart: () -> Unit)` — two equal preview panes (left pane larger 1.15:1 as mockup) each with AppIcon, name and a row of 6 small selectable icons; white `split_start` button; `split_hint` small dim text below.

- [ ] **Step 1:** Failing tests:

```kotlin
@Test fun pickingOtherSideSwaps() = assertEquals(SplitPair(YOUTUBE, MAPS), SplitPair(MAPS, YOUTUBE).withLeft(YOUTUBE))
@Test fun pickingNewAppReplaces() = assertEquals(SplitPair(MAPS, NETFLIX), SplitPair(MAPS, YOUTUBE).withRight(NETFLIX))
```
  ViewModel: driving + pair (MAPS, YOUTUBE) → no launch, locked message; driving + (MAPS, YOUTUBE_MUSIC) → launches MAPS adjacent then YOUTUBE_MUSIC (advance test dispatcher 600 ms); pair (GOOGLE, YOUTUBE) parked → YOUTUBE adjacent, destination GOOGLE. Screenshot `split.png`.
- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests '*Split*' --tests '*MainViewModel*'`. Expected: FAIL.
- [ ] **Step 3:** Implement (`viewModelScope.launch { delay(600) … }`).
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit `feat: split screen`.

---

### Task 9: Settings screen and language switch

**Files:**
- Create: `ui/screens/SettingsScreen.kt`; Modify: `MainViewModel.kt` (`setLanguage(tag)`, `setSpeedThreshold(kmh)`), `MainActivity.kt` (pass threshold changes to `DrivingMonitor.setThreshold`)
- Test: extend `MainViewModelTest.kt`, `ui/SettingsScreenshotTest.kt`

**Interfaces:**
- Consumes: `LanguageManager`, `SettingsStore`, `SplitPair`.
- Produces: `@Composable fun SettingsScreen(state: UiState, onLanguage: (String) -> Unit, onSplitLeft: (StreamApp) -> Unit, onSplitRight: (StreamApp) -> Unit, onSpeed: (Int) -> Unit)` — three panel cards: Language (segmented English | Bahasa Melayu), Default split apps (left/right icon pickers), Driving mode starts at (segmented 5/10/15/20 km/h).
  - `setLanguage(tag)` calls the injected `applyLanguage` (Task 6 constructor; fake in tests) and updates `state.language`; activity recreation keeps ViewModel state, so destination stays SETTINGS.
  - `setSpeedThreshold(kmh)` accepts only 5/10/15/20, persists, updates state.

- [ ] **Step 1:** Failing tests: `setLanguage("ms")` → applier called with "ms", `state.language == "ms"`; `setSpeedThreshold(15)` → persisted 15; `setSpeedThreshold(7)` → ignored (stays 10). Screenshot in Malay: `@Config(qualifiers = "ms-w1280dp-h720dp-land-xhdpi")`, assert `onNodeWithText("Bahasa")` exists, capture `settings-ms.png`; English capture `settings-en.png`.
- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests '*Settings*' --tests '*MainViewModel*'`. Expected: FAIL.
- [ ] **Step 3:** Implement.
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit `feat: settings screen with English/Malay switch`.

---

### Task 10: Full verification and APK delivery

**Files:**
- Modify: `app/build.gradle.kts` (`versionName = "1.0"`, `versionCode = 1`, APK file name `PlayerStream-1.0.apk` via `applicationVariants` output rename)
- Create: `README.md` (install steps in Malay + English, known limits from spec §5/§7)

- [ ] **Step 1:** Run `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`. Expected: BUILD SUCCESSFUL, 0 test failures, no lint errors (warnings ok).
- [ ] **Step 2:** View every PNG in `app/build/screens/` against the mockup PNGs; fix any visual drift in the owning component.
- [ ] **Step 3:** `$ANDROID_HOME/build-tools/36.0.0/aapt2 dump badging app/build/outputs/apk/debug/PlayerStream-1.0.apk | head -5`. Expected: package `com.playerstream.app`, `sdkVersion:'26'`, `targetSdkVersion:'35'`, label "Player Stream".
- [ ] **Step 4:** Copy the APK to `/home/user/player-stream/PlayerStream-1.0.apk` (gitignored) for the user.
- [ ] **Step 5:** Commit `chore: v1.0 build config and README`.
