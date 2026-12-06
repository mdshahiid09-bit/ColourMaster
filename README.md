# Colour Master — Ball Sort Puzzle

A native Android Ball Sort Puzzle game built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, and a pure-Kotlin puzzle engine, solver, and deterministic 1000+ level generator.

## Project Identity
- **Game Name:** Colour Master
- **Subtitle:** Ball Sort Puzzle
- **Package ID / Namespace:** `com.colourmaster.shahid.free`
- **Language:** Kotlin (100% native Android)
- **Orientation:** Portrait

## Technology Stack
- **UI & Graphics:** Jetpack Compose, Material 3, Compose Navigation, Compose Canvas, Compose Animation APIs
- **State & Concurrency:** MVVM, Kotlin Coroutines, `StateFlow`
- **Persistence:** Room Database (progress, active game auto-save, coins, transactions, boosters, achievements, history, custom themes, daily challenges) + Preferences DataStore (settings, audio, haptics, accessibility, theme selection)
- **Build System:** Gradle Kotlin DSL (`8.9`) + Version Catalog (`gradle/libs.versions.toml`)
- **CI/CD:** GitHub Actions (`.github/workflows/android-build.yml` and `.github/workflows/android-release.yml`)

## Architecture
- `game.models`: Immutable `BallItem`, `TubeState`, `LevelConfig`, `GameState`, `GameMode`, `Difficulty`, `BoosterType`
- `game.engine`: Pure-Kotlin `BallSortEngine` (move validation, stacking, mystery reveal, undo snapshots, restart, extra tube, remove ball, timer/move-limit failure, star & score calculation)
- `game.solver`: `BallSortSolver` (bounded best-first search with canonical state hashing for smart hints and solvability verification)
- `game.generator`: `LevelGenerator` (deterministic 1000+ levels across 7 difficulty tiers, deterministic date-seeded Daily Challenge, solver-verified `safeShuffle`)
- `game.ui`: Custom Compose Canvas `BallGraphic` (8 skins + accessibility patterns), `TubeItem` (6 glass skins + lift/shake animations), `GameBoard` (tap-to-move & drag-and-drop), `VictoryConfettiOverlay`
- `core.storage`: Room database, DAOs, DataStore, and transactional repositories (`GameRepository`, `EconomyRepository`, `ThemeRepository`)
- `features.*`: Onboarding, Home & Modes, Level Map & Progression, Gameplay, Daily/Weekly Rewards, Achievements, Statistics, Custom Theme Studio, Shop & Wallet, Settings & Accessibility

## Game Rules
1. Only the top ball of a non-empty tube can be moved.
2. A ball can be placed into an empty tube or onto a ball of the same colour if the destination tube has space.
3. Victory is detected automatically when every non-empty tube holds a complete monochromatic stack.

## Customization Studio
- **12 Predefined Themes:** Classic, Candy, Neon, Ocean, Forest, Sunset, Galaxy, Midnight, Pastel, Gold, Crystal, Aurora.
- **8 Ball Skins & 6 Tube Skins:** Live Canvas previews and coin unlock persistence.
- **Custom Theme Studio:** Edit all 11 global UI colours and 8 game board colours (plus 14 ball colours) using Visual HSL, RGB, or HEX pickers, with live preview and JSON export/import validation.

## How to Open & Build Locally
1. Extract the ZIP and open the `ColourMaster` folder in **Android Studio (Ladybug or newer)** with **JDK 17**.
2. Let Android Studio sync Gradle (or run `gradle wrapper --gradle-version 8.9` if `gradle-wrapper.jar` is not yet generated).
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub Upload & Automated APK Generation
1. Initialize a Git repository inside `ColourMaster` and push to GitHub:
   ```bash
   git init
   git add .
   git commit -m "Initial commit: Colour Master"
   git branch -M main
   git remote add origin <YOUR_GITHUB_REPO_URL>
   git push -u origin main
   ```
2. Open the **Actions** tab on GitHub to watch **Android Debug Build & Tests** run automatically (or trigger it manually via `workflow_dispatch`).
3. Download `colour-master-debug-apk` from the workflow run's **Artifacts** section.

## Release Signing Setup (GitHub Actions)
Never commit `.jks` keystores or passwords to Git. To use `.github/workflows/android-release.yml`:
1. Generate a keystore locally with `keytool` and keep a secure backup so future app updates keep the same signing identity.
2. Base64-encode your keystore (`base64 -w 0 release-keystore.jks`).
3. Add these GitHub Repository Secrets:
   - `KEYSTORE_BASE64`
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS`
   - `KEY_PASSWORD`
4. Run the **Android Signed Release Build** workflow manually from the Actions tab.
