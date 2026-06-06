# Togalu-Gombe 🎭

**Digital Companion for Togalu Gombeyaata — Karnataka's Ancient Shadow Puppetry**

---

## What the App Does

| Tab | Feature |
|---|---|
| 🎭 Live Assist | Select a play (Ramayana) and swipe through 12 scene-by-scene summaries in English + Kannada |
| 🖼️ Puppet Gallery | Zoomable leather puppet images with symbolism descriptions |
| 🤝 Artist Connect | Book workshops · Buy miniature puppets · Cart + checkout flow |
| 📹 History Feed | ExoPlayer video clips showing how puppets are made |

---

## Android Studio Setup (Step by Step)

### Step 1 — Open the Project
1. Launch **Android Studio** (Electric Eel or newer recommended)
2. Click **File → Open**
3. Navigate to the `togalu-gombe/` folder and click **OK**
4. Wait for Gradle to sync (this downloads all dependencies — takes 2–5 min first time)

### Step 2 — Check SDK Setup
1. Go to **File → Project Structure → SDK Location**
2. Confirm Android SDK is installed (min SDK 24, target SDK 34)
3. If missing: **Tools → SDK Manager → Install Android 14 (API 34)**

### Step 3 — Add Placeholder Media Files
The app needs files in `app/src/main/res/raw/` to work fully.

**Audio files** (name them exactly):
```
audio_rama.mp3
audio_sita.mp3
audio_lakshmana.mp3
audio_hanuman.mp3
audio_ravana.mp3
audio_kumbhakarna.mp3
```
> Tip: Use any short .mp3 audio clip as a placeholder. Even a 1-second silence works.
> Free tool: https://ttsmp3.com — type the character name, download as MP3.

**Video files**:
```
video_leather_selection.mp4
video_perforation.mp4
video_natural_dyes.mp4
```
> Tip: Use any short .mp4 (30–60 sec). Sample videos from Android sample projects work fine.
> The app will show a placeholder card if the file is missing — it will not crash.

**To add files in Android Studio:**
1. Right-click `app/src/main/res/` → **New → Android Resource Directory**
2. Resource type: `raw` → click OK
3. Drag and drop your .mp3 / .mp4 files into the `raw` folder

### Step 4 — Add Real Puppet Images (Optional)
Replace the placeholder vector drawables in `res/drawable/` with real photos:
```
puppet_rama.png
puppet_sita.png
puppet_lakshmana.png
puppet_hanuman.png
puppet_ravana.png
puppet_kumbhakarna.png
```
Recommended size: 600×900 px. The app uses Coil for loading — any .png/.jpg works.

### Step 5 — Run the App
1. Connect your Android device via USB (enable Developer Mode + USB Debugging)
   — OR — create an emulator: **Tools → AVD Manager → Create Virtual Device → Pixel 6 → API 34**
2. Click the green **▶ Run** button (Shift+F10)
3. Select your device and click OK

---

## Testing the Success Criteria

### ✅ Live Assist — Scene Swiping
1. Tap **Live Assist** tab
2. Tap **Ramayana**
3. You should see Scene 1 of 12 with a progress bar
4. Tap **Next Scene** repeatedly — verify 12 scenes load with English + Kannada summaries
5. Tap **Previous Scene** — verify navigation works both ways

### ✅ Puppet Gallery — Zoom + Symbolism
1. Tap **Puppet Gallery** tab
2. You should see a 2-column grid of 6 puppet cards
3. Tap any puppet — full-screen detail opens
4. **Pinch to zoom** on the image — confirm zoom works up to 5x
5. Scroll down to read symbolism in English and Kannada
6. If audio file is present, tap **Hear Name** — audio plays

### ✅ Kannada UI
1. Go to your phone's **Settings → Language → Add Kannada → Set as Primary**
2. Re-open the app — all UI labels should switch to Kannada
3. Scene summaries show Kannada text (ಸಾರಾಂಶ section)

### ✅ Artist Connect — Workshop Booking
1. Tap **Artist Connect** tab
2. Tap **Book a Workshop**
3. Fill all 4 fields and tap **Confirm Booking**
4. A toast message confirms: "Booking confirmed!"
5. Data is stored in Room DB (verify with **App Inspection** in Android Studio)

### ✅ Artist Connect — Cart & Purchase
1. Tap **Browse Shop**
2. Tap the cart icon (🛒) on any puppet
3. Tap **View Cart** — item appears with total price
4. Tap **Checkout** — "Order Placed!" screen appears

### ✅ History Feed — Video Playback
1. Tap **History Feed** tab
2. Three video cards load with English + Kannada titles
3. If .mp4 files are present in res/raw/, tap the play button — video plays inline
4. If no .mp4 files: placeholder is shown (no crash)

### ✅ Dark Theme
The entire app uses `#1E1A1A` background with `#FFBF69` gold accent. Verify on any screen.

---

## Project Structure

```
togalu-gombe/
├── app/src/main/
│   ├── kotlin/com/mindmatrix/togalu_gombe/
│   │   ├── MainActivity.kt           ← Entry point + bottom nav
│   │   ├── ToGaluApp.kt              ← Application class (DI container)
│   │   ├── data/
│   │   │   ├── db/
│   │   │   │   ├── AppDatabase.kt    ← Room DB + seed data (12 scenes, 6 puppets, 3 videos)
│   │   │   │   ├── dao/Daos.kt       ← All 5 DAOs
│   │   │   │   └── entities/Entities.kt ← Scene, Puppet, WorkshopBooking, CartItem, VideoHistory
│   │   │   └── repository/Repositories.kt ← 5 repositories
│   │   ├── navigation/
│   │   │   ├── Screen.kt             ← All routes
│   │   │   └── NavGraph.kt           ← NavHost wiring
│   │   └── ui/
│   │       ├── theme/                ← Color, Type, Theme (dark)
│   │       ├── splash/SplashScreen.kt
│   │       ├── liveassist/LiveAssist.kt
│   │       ├── gallery/Gallery.kt
│   │       ├── artistconnect/ArtistConnect.kt
│   │       └── historyfeed/HistoryFeedScreen.kt
│   └── res/
│       ├── values/strings.xml        ← English strings
│       ├── values-kn/strings.xml     ← Kannada strings
│       ├── drawable/                 ← Puppet placeholder vectors + launcher icon
│       └── raw/                      ← Add .mp3 and .mp4 files here
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/libs.versions.toml
```

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM + Repository
- **Database**: Room (5 tables, pre-populated on first launch)
- **Video**: ExoPlayer (Media3)
- **Images**: Coil
- **Navigation**: Jetpack Navigation Compose
- **Localisation**: Android resource system (EN + KN)

---

## Known Limitations & Phase 2 Ideas

- Audio playback uses raw resource IDs — replace with actual recordings of character names
- The `PuppetShopScreen` passes repos directly to avoid Hilt for simplicity — refactor to Hilt in production
- Buddy/language switcher toggle is scaffolded in nav bar — connect to `LocalConfiguration` in Phase 2
- Mahabharata and Vishnu Purana scenes show "Coming soon" — add scene data in `SeedData.scenes()`

---

*Built with ❤️ for Karnataka's most ancient storytellers.*
