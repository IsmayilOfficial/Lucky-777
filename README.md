# Lucky 777 Arcade

![Lucky 777 Arcade Hero Banner](docs/media/hero_banner.jpg)

**Lucky 777 Arcade** is a native **Kotlin** and **Jetpack Compose (Material 3)** mobile arcade game styled in a bold **Neon Arcade** aesthetic. Featuring pitch-black and midnight-purple surfaces, electric cyan and hot magenta highlights, and glowing **Gold 777** symbols, it pairs smooth reel animations with procedural PCM sound effects, tactile vibration haptics, a 7-day daily reward streak, unlockable achievements, and lifetime player stats.

It launches straight into play—**100% offline and local to your device** via AndroidX Room, with **no sign-in**, **no internet permission**, and **no API keys or secrets**.

> **Entertainment Only — No Real-Money Betting**
> Lucky 777 Arcade uses **free virtual arcade tokens only**. There is no real-money wagering, no in-app purchases, and no cash or real-world prizes. Whenever your virtual balance drops below 10 tokens, you can claim a free instant **1,000-token** arcade refill.

---

## Gameplay Preview

<p align="center">
  <img src="docs/media/gameplay_preview.gif" alt="Lucky 777 Arcade Gameplay Preview" width="320" />
</p>

- **Short Gameplay Clip (MP4):** [`docs/media/gameplay_preview.mp4`](docs/media/gameplay_preview.mp4) *(H.264 showcase clip cycling through the Home Dashboard, Neon Slot Cabinet, and Daily Rewards & Stats)*
- **Inline Loop Preview (GIF):** `docs/media/gameplay_preview.gif`

---

## Screenshots

| Home Dashboard | Neon Slot Cabinet | Daily Rewards & Stats |
| :---: | :---: | :---: |
| <img src="docs/media/screen_home.jpg" alt="Home Dashboard" width="240" /> | <img src="docs/media/screen_cabinet.jpg" alt="Neon Slot Cabinet" width="240" /> | <img src="docs/media/screen_rewards_stats.jpg" alt="Daily Rewards and Stats" width="240" /> |

---

## Key Features

- **Neon Arcade Visuals & Unlockable Theme Shop:** Pitch-black and midnight-purple defaults with 4 unlockable neon palettes (**Midnight Neon**, **Cyber Emerald**, **Solar Gold**, and **Vapor Sunset**) purchased using virtual tokens inside the Rewards tab.
- **Variable Spin Stakes, Auto-Spin & Tiered Paytable:** Choose between **10**, **25**, or **50** virtual tokens per spin, run hands-free **Auto-Spin** rounds (`5×`, `10×`, `25×`) with an instant **STOP** control, and chase a massive **50×** Mega Jackpot for triple **Gold 777** symbols.
- **Smooth Reel Motion, Floating Payouts & Neon Confetti:** Staggered reel-lock cadence with vertical `AnimatedContent` transitions, glowing laser paylines, floating `+$payout` win popups, and neon confetti particle bursts on jackpots.
- **Daily Bonus Prize Wheel & 7-Day Rewards Calendar:** Spin the free animated 8-wedge **Daily Prize Wheel** (up to `+1,000` virtual tokens) plus escalating UTC daily streak bonuses (`+150` through `+1,000` tokens) with unread badges.
- **Procedural Audio & Tactile Haptics:** `SlotSoundEngine` synthesizes real-time PCM sound effects via `AudioTrack` (spin ticks, reel stops, wins, jackpots, reward claims, achievement chimes), while `SlotHapticEngine` triggers `VibrationEffect` patterns—both toggleable from the header bar.
- **7 Unlockable Achievements:** Milestone tracking with progress bars, bonus token payouts, and animated unlock banners (*Neon Ignition*, *Double Voltage*, *Triple Crown*, *Golden 777*, *Arcade Regular*, *High Voltage*, and *Streak Starter*).
- **Customizable Profile, Trend Chart & Recent Spins Feed:** Edit your arcade nickname and choose from 6 neon avatar badges in **Stats**, view a live **Token Balance Trend Chart**, browse your **Recent Spins Feed**, and track lifetime arcade stats.
- **Adaptive Responsive Layout:** Uses a bottom `NavigationBar` on phones and automatically switches to a side `NavigationRail` + two-column cabinet layout on tablets and foldables (`Home`, `Play`, `Rewards`, `Stats`).
- **Privacy-First & Offline:** Zero network access (`INTERNET` permission removed; only `VIBRATE` is requested) and zero external credentials. All player state persists locally in SQLite via **Room**.

---

## Virtual Paytable & Daily Streak

All spins use selectable virtual stakes of **10**, **25**, or **50 tokens**:

| Event | Multiplier | Reward *(10 / 25 / 50 stake)* |
| :--- | :---: | :--- |
| **3× Gold 777** *(Mega Jackpot)* | **50×** | **+500 / +1,250 / +2,500 tokens** |
| **3× Neon Bell** *(Jackpot)* | **15×** | **+150 / +375 / +750 tokens** |
| **3× Neon Lemon** *(Jackpot)* | **12×** | **+120 / +300 / +600 tokens** |
| **3× Neon Cherry** *(Jackpot)* | **10×** | **+100 / +250 / +500 tokens** |
| **2× Gold 777** | **4×** | **+40 / +100 / +200 tokens** |
| **2× Bell / Lemon / Cherry** | **2×** | **+20 / +50 / +100 tokens** |
| **Out of Tokens (`< 10`)** | Free | **+1,000 token refill** |
| **Daily Bonus Prize Wheel** | Free (1/UTC day) | **+100 to +1,000 tokens** |
| **7-Day Daily Streak** | Free (1/UTC day) | **+150 → +200 → +250 → +300 → +400 → +500 → +1,000 tokens** |

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                        # Edge-to-edge Compose entry point
├── audio/
│   ├── SlotSoundEngine.kt                 # Real-time PCM AudioTrack synthesizer
│   └── SlotHapticEngine.kt                # VibrationEffect tactile feedback engine
├── data/
│   ├── ArcadeDatabase.kt                  # Room database (v3), entities, migrations & DAOs
│   └── PlayerProfileRepository.kt         # Local persistence repository
├── model/
│   └── SlotModels.kt                      # Symbols, themes, paytable, wheel & UI state
├── ui/
│   ├── SlotMachineScreen.kt               # Adaptive scaffold & dynamic theme provider
│   ├── components/
│   │   ├── HomeDashboardScreen.kt         # Hero dashboard, daily spotlight & snapshot
│   │   ├── SlotCabinetComponents.kt       # Reels, stake/auto-spin controls & paytable
│   │   ├── SlotSymbolArtwork.kt           # Custom Neon Cherry, Lemon, Bell & Gold 777
│   │   ├── PrizeWheelCard.kt              # Animated 8-wedge Daily Bonus Prize Wheel
│   │   ├── ThemeShopCard.kt               # Unlockable Neon Cabinet Theme Shop
│   │   ├── RewardsScreen.kt               # Wheel, streak calendar, shop & achievements
│   │   ├── SpinHistoryComponents.kt       # Balance trend chart & recent spins feed
│   │   ├── StatsScreen.kt                 # Local player profile & lifetime stats
│   │   └── WinFlashOverlay.kt             # Confetti burst & floating payout popup
│   └── theme/                             # Dynamic ArcadePalette & Material 3 theme
└── viewmodel/
    └── SlotMachineViewModel.kt            # Coroutine spin, auto-spin & wheel state
```

---

## Setup & Build Instructions

### Prerequisites

- **Android Studio** (Ladybug or newer recommended)
- **JDK 11+**
- **Android SDK** (`minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`)

No Firebase project, Google Sign-In setup, `.env` file, or API keys are needed.

### 1. Clone & Open

```bash
git clone <your-repository-url>
cd lucky-777-arcade
```

Open the root folder in Android Studio and let Gradle sync dependencies.

### 2. Build the Debug APK

```bash
./gradlew :app:assembleDebug
```

Or click **Run** in Android Studio to install directly onto an Android device or emulator.

### 3. Run Unit Tests

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.SlotMachineLogicTest"
```
