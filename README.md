# Chess Theory (Android)

An Android Studio Kotlin/Jetpack Compose project for Android 9+ (minSdk 28). This repository currently contains an early playable-board and opening-catalogue foundation, **not** the complete product requested.

## Current implementation
- Compose app shell with dark navy/gold styling and Russian/English labels based on the device locale.
- Interactive 8×8 board backed by `chesslib`; legal-move list, legal move execution, position status, flip, undo, reset, and current FEN display.
- Searchable catalogue containing the 20 requested opening names and short first-move/family labels.

## Not implemented yet (do not treat as finished)
- Stockfish binary distribution, UCI process integration, engine analysis, strength/depth controls, best-move arrows, and game analysis.
- Opening articles, variants, SAN/PGN import-export, grandmaster games, favourites, filtering, and a real opening database.
- Room persistence, saved games, clocks, computer opponent, promotion selection UI, and end-to-end testing/build verification.
- APK and source ZIP artifacts. No build runner or Android device is available from the GitHub tools used to create this repository change.

## Build
Open in Android Studio with JDK 17 and Android SDK 35, or run `gradle assembleDebug` with a compatible Gradle installation. This repository does not yet include the Gradle wrapper. Resolve any dependency/build issues and run tests on an emulator/device before release.

## Licensing note
`chesslib` and any future Stockfish integration have their own licensing obligations. Before distributing an APK, include all required notices and corresponding source/materials, verify the exact dependency license versions, and comply with Stockfish's GPL terms. No Stockfish binary is included here.
