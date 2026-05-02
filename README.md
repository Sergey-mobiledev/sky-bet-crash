# Sky Bet Crash

Sky Bet Crash is a small Android arcade game where the player controls a plane, avoids moving obstacles, progresses through levels, and customizes the pilot profile, audio settings, and game state.

This is an older personal project that I built during my second year as an Android developer. I originally implemented the game logic manually, without AI tools: movement, obstacle generation, collision checks, rendering, navigation, persistence, and gameplay behavior were all researched, designed, tested, and refined step by step. I later revisited the project to modernize the build setup and improve performance for portfolio presentation.

## Highlights

- Custom game rendering implemented with a dedicated `View` and manual `Canvas`/`Drawable` drawing.
- Hand-written game loop that moves the background and obstacles, updates plane coordinates, tracks score, and detects collisions by comparing frame coordinates.
- Dynamic obstacle generation with level-specific obstacle assets and dimensions.
- Plane movement controls with collision checks for upward and downward movement.
- Local player profile with username, selected avatar/plane, level, score, music state, and sound state.
- Nested navigation flow for gameplay overlays such as main menu, pause, settings, game over, and next-level screens.
- Audio support for looping background music and lightweight sound effects.
- Recent performance pass focused on smoother gameplay and less main-thread work.

## Demo

Short gameplay clip (GIF):

![Sky Bet Crash gameplay](assets/demo/demo-sky.gif)

## Screenshots

In-repo assets:

| File | What it shows |
| --- | --- |
| `assets/screenshots/start.jpg` | Start / entry screen |
| `assets/screenshots/game_l1.jpg` | Gameplay level 1 |
| `assets/screenshots/game_l2.jpg` | Gameplay level 2 |
| `assets/screenshots/pause.jpg` | Pause overlay |
| `assets/screenshots/settings.jpg` | Settings (music / sound) |
| `assets/screenshots/profile.jpg` | Profile / pilot selection |
| `assets/screenshots/game_over.jpg` | Game over |

Preview:

<p>
  <img src="assets/screenshots/start.jpg" width="240" alt="Start screen" />
  <img src="assets/screenshots/game_l1.jpg" width="240" alt="Gameplay level 1" />
  <img src="assets/screenshots/game_l2.jpg" width="240" alt="Gameplay level 2" />
</p>

<p>
  <img src="assets/screenshots/pause.jpg" width="240" alt="Pause" />
  <img src="assets/screenshots/settings.jpg" width="240" alt="Settings" />
  <img src="assets/screenshots/profile.jpg" width="240" alt="Profile" />
  <img src="assets/screenshots/game_over.jpg" width="240" alt="Game over" />
</p>

## Gameplay And Engineering Notes

### Custom Game Loop

The game treats gameplay as a frame-based loop. The repository updates the progress field over time, moves the world horizontally, calculates the current plane position, and checks whether the plane intersects with an obstacle in the current frame.

The loop currently targets a 16 ms tick, roughly matching a 60 FPS rendering cadence, while using delta-time style calculations to reduce visible jumps when the scheduler is not perfectly stable.

### Custom Rendering

`SkyBetCrashView` is responsible for drawing the game field:

- scrolling background;
- current plane or explosion frame;
- generated obstacle blocks;
- repeated background segment for continuous movement.

The project uses manual `Drawable.setBounds(...)` and `Drawable.draw(...)` calls rather than a game engine. This made the project a useful exercise in understanding Android drawing, invalidation, and frame pacing.

### Collision Detection

Collision logic is implemented manually in `GameRepository`. The current version uses rectangle-style coordinate checks between the plane and active obstacles. This replaced earlier heavier list/set-based checks and reduced allocations in the hot path.

### Persistence

Player state is stored locally with Room:

- username;
- selected avatar / plane;
- music enabled;
- sound enabled;
- current level;
- score.

The database has a single `User` entity and `UserDao` exposes both direct queries and `Flow` streams for reactive UI updates.

### Media

The app uses:

- `MediaPlayer` for looping background music;
- `SoundPool` for short game sound effects.

This separation keeps short input sounds lightweight while preserving simple music playback.

### Navigation And UI

The UI is built with XML layouts, ViewBinding, Material Components, and Android Navigation:

- root navigation for splash, loading, gameplay, privacy, and profile screens;
- child navigation inside the game screen for main menu, pause, settings, game over, and next-level flows;
- custom animations for transitions and menu appearance.

## What I Improved

When revisiting the project, I focused on making the codebase easier to present and smoother to run:

- Updated the build stack to `compileSdk 35`, AGP `8.5.2`, Gradle `8.7`, and Kotlin `1.9.24`.
- Migrated Room annotation processing from KAPT to KSP.
- Split frequent render updates from rare game events using `StateFlow` for render state and `SharedFlow` for one-time events.
- Reduced UI redraw pressure with frame-coalesced invalidation in the custom game view.
- Reworked collision checks to avoid temporary collections during active gameplay.
- Added cached obstacle dimensions and current block metadata for the collision hot path.
- Switched short sound effects from repeated `MediaPlayer.create(...)` calls to `SoundPool`.
- Cached explosion frames instead of loading drawables during every animation frame.
- Reduced database write frequency for score persistence and kept a final flush on important game events.
- Throttled score UI updates to reduce unnecessary text redraws.

## Tech Stack

- Kotlin
- Android Views and XML layouts
- Custom `View` rendering with `Canvas` and `Drawable`
- Coroutines and Flow
- Room + KSP
- Koin for dependency injection
- Android Navigation Component
- ViewModel and ViewBinding
- Material Components
- SoundPool and MediaPlayer
- Gradle / Android Gradle Plugin

## Android APIs Used

- `View.onDraw(...)`
- `Canvas`
- `Drawable`
- `ValueAnimator`
- `SoundPool`
- `MediaPlayer`
- `RoomDatabase`
- `Flow`
- `ViewModel`
- `NavHostFragment`
- `WindowCompat`

Declared permissions:

- `READ_EXTERNAL_STORAGE`
- `READ_MEDIA_AUDIO`

The current app is primarily local/offline. The media permissions are present in the manifest, but the core gameplay does not depend on network or remote services.

## Project Structure

```text
app/src/main/java/com/skybet/crash/
├── data/
│   ├── database/      # Room database and DAO
│   ├── model/         # User, avatar, level background, and obstacle models
│   ├── repository/    # Game, audio, and user repositories
│   └── service/       # Game state, animations, and extensions
├── di/                # Koin modules and application setup
└── ui/                # Activities, fragments, ViewModels, and custom game view
```

## Project Status

Portfolio-ready personal project.

The app is functional and has been revisited with build and performance improvements. There are still areas that could be improved further, especially around game-loop architecture, lifecycle handling, tests, asset optimization, and polishing older UI code. I keep it in the portfolio as a good example of early hands-on engineering work and custom Android rendering.

## Requirements

- Android Studio
- JDK 17+
- Android SDK 35
- Gradle wrapper included in the project
- Minimum Android version: Android 7.0 / API 24
- Target SDK: 35

## Running The Project

1. Clone the repository.
2. Open the project in Android Studio.
3. Install Android SDK 35 if it is not already installed.
4. Sync Gradle.
5. Run the `app` configuration on an emulator or physical device.

If Android Studio reports SDK platform or `android.jar` issues, reinstall the affected Android SDK platform from SDK Manager and sync again.

## Notes For Reviewers

This project is intentionally not presented as a game-engine-based app. Its value is in the manual implementation: custom drawing, movement, collision detection, local persistence, audio handling, and iterative performance improvements inside a standard Android application.
