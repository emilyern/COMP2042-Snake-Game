# Advanced Snake Game — COMP2042 Developing Maintainable Software Coursework

This coursework maintains and extends the supplied JavaFX Snake game. The original implementation was refactored, existing defects were corrected, and new features were introduced with regression tests and an incremental Git workflow. This README identifies the locations and rationale of the changes so the implementation can be assessed efficiently.

## 1. GitHub

Repository: https://github.com/emilyern/COMP2042-Snake-Game

The supplied baseline is commit `5b2a716` (original file). Development uses focused branches, issues, pull requests and merge commits. The final implementation contains 133 production Java source files across 13 packages.

## 2. Compilation Instructions

### Requirements

- JDK 25 (required for the documented build, test and runtime configuration; Maven compiles application source with `--release 21`).
- Apache Maven 3.9.x, installed and available on PATH. The supplied wrapper configuration is not relied on here.
- JavaFX 25.0.1, including Controls, FXML, Graphics, Media and Base; Maven downloads these dependencies using [pom.xml](pom.xml). No separate JavaFX SDK configuration is required for the Maven run command. JavaFX 25 itself requires JDK 23 or later ([OpenJFX release notes](https://openjfx.io/highlights/25/)); JDK 25 is the supported coursework environment. Do not substitute an older JavaFX release for the Maven-managed dependencies. For example, [`LeaderboardView`](src/main/java/com/comp2042/view/LeaderboardView.java) uses `TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN`, introduced in JavaFX 20 ([API documentation](https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/TableView.html)). This API is unavailable in JavaFX versions before 20.
- A graphical desktop environment for gameplay and JavaFX tests; audio output for manual audio testing. Internet access is required for the first Maven dependency download.

### Compile, package and run

1. Clone the repository (with repository access), or extract the submitted project ZIP:

   ```bash
   git clone https://github.com/emilyern/COMP2042-Snake-Game.git
   cd COMP2042-Snake-Game
   ```

2. Open a terminal in the project root, where `pom.xml` is located. Check the active JDK and Maven:

   ```bash
   java -version
   mvn -version
   ```

   Both should use JDK 25. In IntelliJ IDEA, import `pom.xml` as a Maven project and set the Project SDK and Maven runner JDK to 25.

3. Compile the Java source and copy resources:

   ```bash
   mvn clean compile
   ```

4. Run tests and package the application:

   ```bash
   mvn clean verify
   ```

   The configured Maven Shade plugin produces `target/snake-javafx.jar`. The application entry point is `com.comp2042.app.Main`. Use the Maven launch command below rather than assuming that a standalone `java -jar` invocation works on every JavaFX installation.

5. Launch the application:

   ```bash
   mvn javafx:run
   ```

   In IntelliJ, the same goal is available under the Maven tool window. On Linux CI, JavaFX tests run under a virtual display (`xvfb-run -a mvn --batch-mode clean test`); see [.github/workflows/ci.yml](.github/workflows/ci.yml).

### Documentation and quality reports

- `mvn clean test` — JUnit 5.11.4 tests and JaCoCo 0.8.14 coverage. Open `target/site/jacoco/index.html` after the run.
- `mvn javadoc:javadoc` — generate HTML API documentation; open `target/reports/apidocs/index.html`. The separately submitted Javadoc can be opened at `Javadoc/index.html` from the coursework submission folder.
- [Design.pdf](Design.pdf) — high-level UML class diagrams and supplementary package overview; editable sources are in [docs/uml/](docs/uml/).

## 3. Implemented and Working Properly

The following features are implemented in the final source and supported by the recorded automated test suite. The accompanying demonstration video shows representative gameplay and feature workflows.

### 3.1 Feature extensions

| Feature | Implementation | Source locations | Rationale |
|---|---|---|---|
| Pause / resume | Pause overlay, restart/menu actions and frozen timed effects while paused. Key guard prevents repeated toggles. | [`GameController`](src/main/java/com/comp2042/controller/GameController.java), [`PlaybackControl`](src/main/java/com/comp2042/controller/PlaybackControl.java), [`PauseActions`](src/main/java/com/comp2042/controller/PauseActions.java), [`PauseKeyGuard`](src/main/java/com/comp2042/controller/PauseKeyGuard.java), [`PauseOverlay`](src/main/java/com/comp2042/view/PauseOverlay.java), [`PowerUpLifecycle`](src/main/java/com/comp2042/controller/PowerUpLifecycle.java) | Improves control without losing session state. |
| Main menu and navigation | Redesigned menu provides game selection, instructions, continued games, rankings and settings. | [`MainMenuController`](src/main/java/com/comp2042/controller/MainMenuController.java), [`MenuActions`](src/main/java/com/comp2042/controller/MenuActions.java), [`SceneNavigator`](src/main/java/com/comp2042/app/SceneNavigator.java), [`ViewManager`](src/main/java/com/comp2042/app/ViewManager.java) | Makes features discoverable and separates navigation from gameplay. |
| Instructions | Dedicated How to Play screen with structured topics and gameplay guidance. | [`InstructionsController`](src/main/java/com/comp2042/controller/InstructionsController.java), [`GameInstructions`](src/main/java/com/comp2042/model/GameInstructions.java), [`InstructionTopic`](src/main/java/com/comp2042/model/InstructionTopic.java) | Explains controls and extensions consistently. |
| Game modes | Adventure uses a fixed coin objective; Endless uses board capacity and survival scoring. | [`GameMode`](src/main/java/com/comp2042/model/GameMode.java), [`GameConfig`](src/main/java/com/comp2042/model/GameConfig.java), [`GameModeRules`](src/main/java/com/comp2042/model/mode/GameModeRules.java), [`AdventureModeRules`](src/main/java/com/comp2042/model/mode/AdventureModeRules.java), [`EndlessModeRules`](src/main/java/com/comp2042/model/mode/EndlessModeRules.java), [`GameModeRulesFactory`](src/main/java/com/comp2042/model/mode/GameModeRulesFactory.java) | Strategy pattern separates mode-specific rules. |
| Difficulty selection | Easy, Normal and Hard Endless profiles configure gameplay and leaderboard categories. | [`Difficulty`](src/main/java/com/comp2042/model/Difficulty.java), [`DifficultySelectionController`](src/main/java/com/comp2042/controller/DifficultySelectionController.java), [`GameConfig`](src/main/java/com/comp2042/model/GameConfig.java) | Centralises and validates difficulty settings. |
| Adventure levels | Five predefined levels, level selection, objectives, unlock progression, retry and next-level navigation. Progress is persisted. | [`LevelConfig`](src/main/java/com/comp2042/model/level/LevelConfig.java), [`LevelRepository`](src/main/java/com/comp2042/model/level/LevelRepository.java), [`LevelProgression`](src/main/java/com/comp2042/model/level/LevelProgression.java), [`AdventureProgressService`](src/main/java/com/comp2042/model/level/AdventureProgressService.java), [`LevelSelectionController`](src/main/java/com/comp2042/controller/LevelSelectionController.java), [`AdventureBoardSetup`](src/main/java/com/comp2042/model/AdventureBoardSetup.java), [`AdventureHud`](src/main/java/com/comp2042/view/AdventureHud.java), [`AdventureWinDialog`](src/main/java/com/comp2042/view/AdventureWinDialog.java), [`FileAdventureProgressRepository`](src/main/java/com/comp2042/persistence/FileAdventureProgressRepository.java) | Adds progressive challenges and retains progress between sessions. |
| Game over and victory | In-game outcome overlays distinguish victory, fatal collision and exhausted placement, with appropriate navigation. | [`GameOutcome`](src/main/java/com/comp2042/model/GameOutcome.java), [`GameEndOverlay`](src/main/java/com/comp2042/view/GameEndOverlay.java), [`AdventureWinDialog`](src/main/java/com/comp2042/view/AdventureWinDialog.java), [`GameController`](src/main/java/com/comp2042/controller/GameController.java) | Makes session outcomes explicit and prevents continued gameplay after termination. |
| Power-ups | Timed Rainbow and Blue effects, Shield and Slow Motion coins, duration refresh, conflict handling and HUD indicators. Gold scoring and Silver obstacle effects retained. | [`CoinType`](src/main/java/com/comp2042/model/powerup/CoinType.java), [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`PowerUpEffect`](src/main/java/com/comp2042/model/powerup/PowerUpEffect.java), [`PowerUpManager`](src/main/java/com/comp2042/model/powerup/PowerUpManager.java), [`TimedPowerUpContext`](src/main/java/com/comp2042/model/powerup/TimedPowerUpContext.java), [`ShieldCoin`](src/main/java/com/comp2042/model/powerup/ShieldCoin.java), [`SlowMotionCoin`](src/main/java/com/comp2042/model/powerup/SlowMotionCoin.java), [`PowerUpHud`](src/main/java/com/comp2042/view/PowerUpHud.java) | Makes effects extensible, testable and visible to players. |
| High scores and leaderboard | Top ten entries per category; Adventure levels and Endless difficulty have independent rankings; completed scores can be submitted and persisted. | [`Leaderboard`](src/main/java/com/comp2042/model/leaderboard/Leaderboard.java), [`LeaderboardService`](src/main/java/com/comp2042/model/leaderboard/LeaderboardService.java), [`LeaderboardCategory`](src/main/java/com/comp2042/model/leaderboard/LeaderboardCategory.java), [`LeaderboardSession`](src/main/java/com/comp2042/controller/LeaderboardSession.java), [`LeaderboardSubmission`](src/main/java/com/comp2042/controller/LeaderboardSubmission.java), [`HighScoreDialog`](src/main/java/com/comp2042/view/HighScoreDialog.java), [`HighScoreHud`](src/main/java/com/comp2042/view/HighScoreHud.java), [`LeaderboardView`](src/main/java/com/comp2042/view/LeaderboardView.java), [`FileLeaderboardRepository`](src/main/java/com/comp2042/persistence/FileLeaderboardRepository.java) | Adds replay value and prevents unrelated categories from competing. |
| Sound and settings | Background music, gameplay feedback, independent music/effects preferences and persisted volume settings. | [`ApplicationAudio`](src/main/java/com/comp2042/audio/ApplicationAudio.java), [`AudioManager`](src/main/java/com/comp2042/audio/AudioManager.java), [`AudioService`](src/main/java/com/comp2042/audio/AudioService.java), [`JavaFxAudioService`](src/main/java/com/comp2042/audio/JavaFxAudioService.java), [`AudioEventListener`](src/main/java/com/comp2042/audio/AudioEventListener.java), [`AudioSettingsView`](src/main/java/com/comp2042/view/AudioSettingsView.java), [`FileAudioSettingsRepository`](src/main/java/com/comp2042/persistence/FileAudioSettingsRepository.java) | Decouples playback from gameplay and enables independent testing. |
| Save and load | Separate mode-specific slots; save snapshots, overwrite confirmation, load/delete interface, paused restoration and completed-session protection. | [`GameSnapshot`](src/main/java/com/comp2042/model/save/GameSnapshot.java), [`SaveGameService`](src/main/java/com/comp2042/model/save/SaveGameService.java), [`SaveGameController`](src/main/java/com/comp2042/controller/SaveGameController.java), [`FileSaveGameRepository`](src/main/java/com/comp2042/persistence/FileSaveGameRepository.java), [`SaveGameCodec`](src/main/java/com/comp2042/persistence/SaveGameCodec.java), [`CompletedSessionStore`](src/main/java/com/comp2042/persistence/CompletedSessionStore.java), [`SavedGameView`](src/main/java/com/comp2042/view/SavedGameView.java), [`BoardStateRestorer`](src/main/java/com/comp2042/model/BoardStateRestorer.java), [`PowerUpStateRestorer`](src/main/java/com/comp2042/model/powerup/PowerUpStateRestorer.java) | Preserves gameplay and prevents replaying completed sessions for duplicate submissions. |
| Improved movement controls | Arrow keys and WASD share a two-entry FIFO direction buffer that rejects duplicates and invalid reversals; buffered state is saved/restored. | [`InputHandler`](src/main/java/com/comp2042/controller/InputHandler.java), [`InputState`](src/main/java/com/comp2042/controller/InputState.java), [`DirectionInputBuffer`](src/main/java/com/comp2042/controller/DirectionInputBuffer.java), [`DirectionValidator`](src/main/java/com/comp2042/controller/DirectionValidator.java), [`SnakeSnapshot`](src/main/java/com/comp2042/model/save/SnakeSnapshot.java) | Improves responsiveness without allowing illegal movement. |
| Improved appearance | Shared beige theme, keyboard and coin guides, dynamic objectives and responsive gameplay layout while retaining original board/window dimensions. | [`WindowAppearance`](src/main/java/com/comp2042/app/WindowAppearance.java), [`GameView`](src/main/java/com/comp2042/view/GameView.java), [`GameplayBoardPane`](src/main/java/com/comp2042/view/GameplayBoardPane.java), [`ControlsGuideView`](src/main/java/com/comp2042/view/ControlsGuideView.java), [`CoinGuideView`](src/main/java/com/comp2042/view/CoinGuideView.java), [`ObjectiveGuideView`](src/main/java/com/comp2042/view/ObjectiveGuideView.java), [`CoinMarkerRenderer`](src/main/java/com/comp2042/view/CoinMarkerRenderer.java) | Improves readability and feedback without changing fundamental gameplay dimensions. |

The FXML and CSS resources for menus and gameplay are located in [src/main/resources/resources/views/](src/main/resources/resources/views/) and [src/main/resources/css/](src/main/resources/css/). Audio assets and their provenance notes are in [src/main/resources/audio/](src/main/resources/audio/).

### 3.2 System maintenance and refactoring

| Maintenance area | Change | Source locations | Rationale |
|---|---|---|---|
| Dead code and naming | Removed redundant fields, unused calculations, overrides and imports; improved encapsulation. | [`GameController`](src/main/java/com/comp2042/controller/GameController.java), [`Game`](src/main/java/com/comp2042/model/Game.java), [`Snake`](src/main/java/com/comp2042/model/Snake.java), [`GameView`](src/main/java/com/comp2042/view/GameView.java), [`Coin`](src/main/java/com/comp2042/model/powerup/Coin.java), [`ViewManager`](src/main/java/com/comp2042/app/ViewManager.java) | Reduces unnecessary complexity. |
| Type-safe coordinates and direction | Replaced AWT Point and character directions with an immutable record and enum. | [`GridPoint`](src/main/java/com/comp2042/model/GridPoint.java), [`Direction`](src/main/java/com/comp2042/model/Direction.java), [`Snake`](src/main/java/com/comp2042/model/Snake.java), [`Obstacle`](src/main/java/com/comp2042/model/Obstacle.java), [`InputState`](src/main/java/com/comp2042/controller/InputState.java) | Avoids invalid direction values and improves clarity. |
| Injectable randomness | Extracted random generation behind an interface. | [`RandomSource`](src/main/java/com/comp2042/util/RandomSource.java), [`DefaultRandomSource`](src/main/java/com/comp2042/util/DefaultRandomSource.java), [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`Obstacle`](src/main/java/com/comp2042/model/Obstacle.java) | Allows deterministic placement tests. |
| Model/view split and package restructuring | Separated gameplay data, JavaFX rendering and controllers into responsibility-based packages. | [`Snake`](src/main/java/com/comp2042/model/Snake.java), [`BoardRenderer`](src/main/java/com/comp2042/view/BoardRenderer.java), [`GameView`](src/main/java/com/comp2042/view/GameView.java), [`GameController`](src/main/java/com/comp2042/controller/GameController.java) | Reduces coupling and improves testability. |
| Board and collision rules | Extracted spatial rules and stateless collision checks. | [`Board`](src/main/java/com/comp2042/model/Board.java), [`CollisionChecker`](src/main/java/com/comp2042/model/CollisionChecker.java), [`PlacementFinder`](src/main/java/com/comp2042/util/PlacementFinder.java), [`Snake`](src/main/java/com/comp2042/model/Snake.java) | Centralises rule validation and avoids duplicate logic. |
| Coin creation and strategies | Centralised creation, metadata and effect delegation. | [`Coin`](src/main/java/com/comp2042/model/powerup/Coin.java), [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`CoinType`](src/main/java/com/comp2042/model/powerup/CoinType.java), [`PowerUpEffect`](src/main/java/com/comp2042/model/powerup/PowerUpEffect.java), [`PowerUpContext`](src/main/java/com/comp2042/model/powerup/PowerUpContext.java) | Factory and Strategy patterns reduce branching and facilitate extensions. |
| Configuration and lifecycle | Centralised immutable configuration, difficulty and valid state transitions. | [`GameConfig`](src/main/java/com/comp2042/model/GameConfig.java), [`Difficulty`](src/main/java/com/comp2042/model/Difficulty.java), [`GameState`](src/main/java/com/comp2042/model/GameState.java), [`GameStateMachine`](src/main/java/com/comp2042/model/GameStateMachine.java), [`PlaybackControl`](src/main/java/com/comp2042/controller/PlaybackControl.java) | Makes invalid configurations and state transitions easier to prevent. |
| Input and game loop | Extracted keyboard processing, fullscreen operations and tick coordination. | [`InputHandler`](src/main/java/com/comp2042/controller/InputHandler.java), [`InputState`](src/main/java/com/comp2042/controller/InputState.java), [`GameLoop`](src/main/java/com/comp2042/controller/GameLoop.java), [`FullscreenControl`](src/main/java/com/comp2042/controller/FullscreenControl.java) | Reduces GameController responsibilities. |
| Rendering and view decomposition | Extracted rendering, sprites, turns, HUD and layout calculations. | [`BoardRenderer`](src/main/java/com/comp2042/view/BoardRenderer.java), [`SpriteCache`](src/main/java/com/comp2042/view/SpriteCache.java), [`TurnTracker`](src/main/java/com/comp2042/view/TurnTracker.java), [`HudView`](src/main/java/com/comp2042/view/HudView.java), [`HudLayoutCalculator`](src/main/java/com/comp2042/view/HudLayoutCalculator.java) | Supports independent changes and avoids redundant rendering work. |
| Event-driven architecture | Introduced event publication, dispatch and listener abstraction. | [`GameEvent`](src/main/java/com/comp2042/event/GameEvent.java), [`GameEventPublisher`](src/main/java/com/comp2042/event/GameEventPublisher.java), [`GameEventDispatcher`](src/main/java/com/comp2042/event/GameEventDispatcher.java), [`GameEventListener`](src/main/java/com/comp2042/event/GameEventListener.java) | Observer pattern separates notifications from consumers. |
| Scene navigation | Separated transitions and window management. | [`SceneNavigator`](src/main/java/com/comp2042/app/SceneNavigator.java), [`ViewManager`](src/main/java/com/comp2042/app/ViewManager.java), [`MainMenuController`](src/main/java/com/comp2042/controller/MainMenuController.java) | Improves navigation lifecycle consistency. |
| Resources and error handling | Centralised resource paths, loading, logging and scaling. | [`GameResources`](src/main/java/com/comp2042/util/GameResources.java), [`ResourceLoader`](src/main/java/com/comp2042/util/ResourceLoader.java), [`GameLogger`](src/main/java/com/comp2042/util/GameLogger.java), [`ScaleCalculator`](src/main/java/com/comp2042/util/ScaleCalculator.java) | Improves diagnostics and classpath portability. |
| Persistence abstraction | Services depend on repository interfaces, with file implementations. | [`SaveGameRepository`](src/main/java/com/comp2042/persistence/SaveGameRepository.java), [`LeaderboardRepository`](src/main/java/com/comp2042/persistence/LeaderboardRepository.java), [`AdventureProgressRepository`](src/main/java/com/comp2042/persistence/AdventureProgressRepository.java), [`AudioSettingsRepository`](src/main/java/com/comp2042/persistence/AudioSettingsRepository.java) | Dependency inversion and separation of storage concerns. |

### 3.3 Bug fixes and regression evidence

| Issue | Fix commit | Current source locations | Resolution / rationale |
|---|---|---|---|
| Rainbow coin unreachable | [`9bfbdec`](https://github.com/emilyern/COMP2042-Snake-Game/commit/9bfbdec) | [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`CoinType`](src/main/java/com/comp2042/model/powerup/CoinType.java) | Corrected spawn selection. |
| Direction reversal | [`46b9a63`](https://github.com/emilyern/COMP2042-Snake-Game/commit/46b9a63) | [`Direction`](src/main/java/com/comp2042/model/Direction.java), [`DirectionValidator`](src/main/java/com/comp2042/controller/DirectionValidator.java), [`InputState`](src/main/java/com/comp2042/controller/InputState.java) | Reject invalid opposite direction. |
| Stale input on reset | [`72f8cbe`](https://github.com/emilyern/COMP2042-Snake-Game/commit/72f8cbe) | [`InputState`](src/main/java/com/comp2042/controller/InputState.java), [`GameController`](src/main/java/com/comp2042/controller/GameController.java) | Keep session input independent and clear reset state. |
| Win detection | [`42283f1`](https://github.com/emilyern/COMP2042-Snake-Game/commit/42283f1) | [`Game`](src/main/java/com/comp2042/model/Game.java), [`GameController`](src/main/java/com/comp2042/controller/GameController.java), [`GameOutcome`](src/main/java/com/comp2042/model/GameOutcome.java) | Ensure completion and final presentation are updated. |
| Win threshold | [`1a6e7a0`](https://github.com/emilyern/COMP2042-Snake-Game/commit/1a6e7a0) | [`Game`](src/main/java/com/comp2042/model/Game.java), [`Board`](src/main/java/com/comp2042/model/Board.java), [`GameModeRules`](src/main/java/com/comp2042/model/mode/GameModeRules.java) | Correct completion threshold calculation. |
| Reset maximum score | [`0df4a45`](https://github.com/emilyern/COMP2042-Snake-Game/commit/0df4a45) | [`Game`](src/main/java/com/comp2042/model/Game.java), [`GameController`](src/main/java/com/comp2042/controller/GameController.java) | Restore baseline objective/capacity state on reset. |
| Obstacle bounds | [`07c71fe`](https://github.com/emilyern/COMP2042-Snake-Game/commit/07c71fe) | [`Obstacle`](src/main/java/com/comp2042/model/Obstacle.java), [`Board`](src/main/java/com/comp2042/model/Board.java) | Generate coordinates within board bounds. |
| Duplicate obstacles | [`9f21613`](https://github.com/emilyern/COMP2042-Snake-Game/commit/9f21613) | [`Obstacle`](src/main/java/com/comp2042/model/Obstacle.java), [`PlacementFinder`](src/main/java/com/comp2042/util/PlacementFinder.java) | Avoid duplicate placements. |
| Collision after wrapping | [`141789d`](https://github.com/emilyern/COMP2042-Snake-Game/commit/141789d) | [`Snake`](src/main/java/com/comp2042/model/Snake.java), [`Board`](src/main/java/com/comp2042/model/Board.java), [`CollisionChecker`](src/main/java/com/comp2042/model/CollisionChecker.java) | Check wrapped destination for obstacles. |
| Movement and growth | [`1030bb7`](https://github.com/emilyern/COMP2042-Snake-Game/commit/1030bb7) | [`Snake`](src/main/java/com/comp2042/model/Snake.java), [`CollisionChecker`](src/main/java/com/comp2042/model/CollisionChecker.java) | Correct movement/growth contract. |
| Unbounded placement | [`d399776`](https://github.com/emilyern/COMP2042-Snake-Game/commit/d399776) | [`PlacementFinder`](src/main/java/com/comp2042/util/PlacementFinder.java), [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`Obstacle`](src/main/java/com/comp2042/model/Obstacle.java) | Terminate placement attempts and handle exhausted space. |
| Invalid difficulty | [`e09791c`](https://github.com/emilyern/COMP2042-Snake-Game/commit/e09791c) | [`Difficulty`](src/main/java/com/comp2042/model/Difficulty.java), [`GameConfig`](src/main/java/com/comp2042/model/GameConfig.java) | Reject unsupported configuration. |
| Pause/resume | [`dd4c0f7`](https://github.com/emilyern/COMP2042-Snake-Game/commit/dd4c0f7) | [`PlaybackControl`](src/main/java/com/comp2042/controller/PlaybackControl.java), [`GameStateMachine`](src/main/java/com/comp2042/model/GameStateMachine.java) | Correct lifecycle transitions. |
| Animation leak on exit | [`37c8003`](https://github.com/emilyern/COMP2042-Snake-Game/commit/37c8003) | [`GameController`](src/main/java/com/comp2042/controller/GameController.java), [`GameLoop`](src/main/java/com/comp2042/controller/GameLoop.java), [`SceneNavigator`](src/main/java/com/comp2042/app/SceneNavigator.java) | Stop gameplay when leaving the session. |
| Game over loop | [`fd20d3f`](https://github.com/emilyern/COMP2042-Snake-Game/commit/fd20d3f) | [`GameController`](src/main/java/com/comp2042/controller/GameController.java), [`GameLoop`](src/main/java/com/comp2042/controller/GameLoop.java) | Stop animation after completion. |
| Duplicate fullscreen scaling | [`d41a3f1`](https://github.com/emilyern/COMP2042-Snake-Game/commit/d41a3f1) | [`SpriteCache`](src/main/java/com/comp2042/view/SpriteCache.java), [`BoardRenderer`](src/main/java/com/comp2042/view/BoardRenderer.java), [`ScaleCalculator`](src/main/java/com/comp2042/util/ScaleCalculator.java) | Avoid redundant sprite scaling. |
| Turn tracking | [`fa423c1`](https://github.com/emilyern/COMP2042-Snake-Game/commit/fa423c1) | [`TurnTracker`](src/main/java/com/comp2042/view/TurnTracker.java), [`BoardRenderer`](src/main/java/com/comp2042/view/BoardRenderer.java) | Correct turn dimensions and reset. |
| HUD layout | [`6aceb98`](https://github.com/emilyern/COMP2042-Snake-Game/commit/6aceb98) | [`HudLayoutCalculator`](src/main/java/com/comp2042/view/HudLayoutCalculator.java), [`HudView`](src/main/java/com/comp2042/view/HudView.java) | Correct positioning and scaling. |
| Fullscreen controls | [`faae650`](https://github.com/emilyern/COMP2042-Snake-Game/commit/faae650) | [`FullscreenControl`](src/main/java/com/comp2042/controller/FullscreenControl.java), [`InputHandler`](src/main/java/com/comp2042/controller/InputHandler.java) | Synchronise fullscreen state and commands. |
| Rendering performance | [`eaf7fcb`](https://github.com/emilyern/COMP2042-Snake-Game/commit/eaf7fcb) | [`SpriteCache`](src/main/java/com/comp2042/view/SpriteCache.java), [`BoardRenderer`](src/main/java/com/comp2042/view/BoardRenderer.java) | Cache rotated sprites and optimise body rendering. |
| Resource loading | [`5b9c4f5`](https://github.com/emilyern/COMP2042-Snake-Game/commit/5b9c4f5) | [`GameResources`](src/main/java/com/comp2042/util/GameResources.java), [`ResourceLoader`](src/main/java/com/comp2042/util/ResourceLoader.java) | Standardise and validate classpath resource loading. |
| Hardcoded configuration | [`7e7e488`](https://github.com/emilyern/COMP2042-Snake-Game/commit/7e7e488) | [`GameConfig`](src/main/java/com/comp2042/model/GameConfig.java), [`Difficulty`](src/main/java/com/comp2042/model/Difficulty.java) | Centralise and validate configuration. |

The Git history includes regression tests committed before fixes (for example `8ecaa3b` before the Rainbow spawn fix, `25a5f5e` before the direction reversal fix, and `a851ee3` before the bounded placement fix). Relevant tests are in [src/test/java/](src/test/java/).

### 3.4 Recorded verification

| Metric | Recorded result |
|---|---:|
| JUnit tests | 1,913 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Line coverage | 85.07% (5,429 / 6,382) |
| Branch coverage | 81.63% (1,502 / 1,840) |

**Recorded verification on JDK 25, 6 December 2026:** 1,913 tests, 0 failures, 0 errors, 0 skipped, 85.07% line coverage and 81.63% branch coverage (Surefire and JaCoCo reports). The Maven command to reproduce the results is `mvn clean verify`.

### 3.5 SOLID principles and design decisions

The architecture applies SOLID principles to reduce coupling and isolate responsibilities. The examples below describe concrete design choices, not a claim that every class satisfies every principle perfectly.

#### SOLID principles

| Principle | Implementation | Rationale |
|---|---|---|
| Single Responsibility (SRP) | [`GameLoop`](src/main/java/com/comp2042/controller/GameLoop.java), [`InputHandler`](src/main/java/com/comp2042/controller/InputHandler.java), [`BoardRenderer`](src/main/java/com/comp2042/view/BoardRenderer.java), [`CollisionChecker`](src/main/java/com/comp2042/model/CollisionChecker.java) | Timing, input, rendering and collision rules have focused responsibilities rather than being concentrated in the game controller. |
| Open/Closed (OCP) | [`GameModeRules`](src/main/java/com/comp2042/model/mode/GameModeRules.java), [`PowerUpEffect`](src/main/java/com/comp2042/model/powerup/PowerUpEffect.java), [`CoinType`](src/main/java/com/comp2042/model/powerup/CoinType.java) | Alternative rule and effect implementations can be introduced through existing contracts; adding a selectable coin or mode still requires registration/configuration changes. |
| Liskov Substitution (LSP) | [`GameModeRules`](src/main/java/com/comp2042/model/mode/GameModeRules.java), [`AdventureModeRules`](src/main/java/com/comp2042/model/mode/AdventureModeRules.java), [`EndlessModeRules`](src/main/java/com/comp2042/model/mode/EndlessModeRules.java), [`RandomSource`](src/main/java/com/comp2042/util/RandomSource.java), [`DefaultRandomSource`](src/main/java/com/comp2042/util/DefaultRandomSource.java) | Both mode rules implement the same completion contract, and random providers can be substituted through their interface. The shared caller does not need to know the concrete implementation. |
| Interface Segregation (ISP) | [`RandomSource`](src/main/java/com/comp2042/util/RandomSource.java), [`GameEventListener`](src/main/java/com/comp2042/event/GameEventListener.java), [`PowerUpEffect`](src/main/java/com/comp2042/model/powerup/PowerUpEffect.java), [`SaveGameRepository`](src/main/java/com/comp2042/persistence/SaveGameRepository.java), [`AudioSettingsRepository`](src/main/java/com/comp2042/persistence/AudioSettingsRepository.java) | Small, purpose-specific contracts let consumers depend on the operations relevant to their responsibilities. |
| Dependency Inversion (DIP) | [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`RandomSource`](src/main/java/com/comp2042/util/RandomSource.java), [`LeaderboardService`](src/main/java/com/comp2042/model/leaderboard/LeaderboardService.java), [`LeaderboardRepository`](src/main/java/com/comp2042/persistence/LeaderboardRepository.java), [`SaveGameService`](src/main/java/com/comp2042/model/save/SaveGameService.java), [`SaveGameRepository`](src/main/java/com/comp2042/persistence/SaveGameRepository.java) | Creation and persistence services receive abstractions instead of hard-wiring random generators or file storage, enabling controlled tests and alternative implementations. |

#### Design patterns and architectural decisions

| Pattern / decision | Source locations | Rationale |
|---|---|---|
| MVC-oriented architecture | [`Snake`](src/main/java/com/comp2042/model/Snake.java), [`GameController`](src/main/java/com/comp2042/controller/GameController.java), [`GameView`](src/main/java/com/comp2042/view/GameView.java), [`BoardRenderer`](src/main/java/com/comp2042/view/BoardRenderer.java) | Separates gameplay state and rules from JavaFX presentation and coordination. |
| Strategy | [`GameModeRules`](src/main/java/com/comp2042/model/mode/GameModeRules.java), [`AdventureModeRules`](src/main/java/com/comp2042/model/mode/AdventureModeRules.java), [`EndlessModeRules`](src/main/java/com/comp2042/model/mode/EndlessModeRules.java), [`PowerUpEffect`](src/main/java/com/comp2042/model/powerup/PowerUpEffect.java), [`CoinType`](src/main/java/com/comp2042/model/powerup/CoinType.java) | Encapsulates completion rules and coin effects to avoid duplicating the gameplay engine. |
| Factory | [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`GameModeRulesFactory`](src/main/java/com/comp2042/model/mode/GameModeRulesFactory.java) | Centralises selection and creation of coins and game mode rules. |
| Observer | [`GameEventPublisher`](src/main/java/com/comp2042/event/GameEventPublisher.java), [`GameEventDispatcher`](src/main/java/com/comp2042/event/GameEventDispatcher.java), [`GameEventListener`](src/main/java/com/comp2042/event/GameEventListener.java), [`AudioEventListener`](src/main/java/com/comp2042/audio/AudioEventListener.java) | Publishes gameplay events to registered consumers; audio and presentation can react without being embedded in movement logic. |
| Repository | [`SaveGameRepository`](src/main/java/com/comp2042/persistence/SaveGameRepository.java), [`FileSaveGameRepository`](src/main/java/com/comp2042/persistence/FileSaveGameRepository.java), [`LeaderboardRepository`](src/main/java/com/comp2042/persistence/LeaderboardRepository.java), [`FileLeaderboardRepository`](src/main/java/com/comp2042/persistence/FileLeaderboardRepository.java), [`AdventureProgressRepository`](src/main/java/com/comp2042/persistence/AdventureProgressRepository.java), [`AudioSettingsRepository`](src/main/java/com/comp2042/persistence/AudioSettingsRepository.java) | Separates storage contracts from the gameplay and service layers. |
| Dependency injection | [`RandomSource`](src/main/java/com/comp2042/util/RandomSource.java), [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`AudioService`](src/main/java/com/comp2042/audio/AudioService.java), [`AudioManager`](src/main/java/com/comp2042/audio/AudioManager.java) | Allows controllable random values and replaceable audio services in tests. |
| Explicit state machine | [`GameStateMachine`](src/main/java/com/comp2042/model/GameStateMachine.java), [`GameState`](src/main/java/com/comp2042/model/GameState.java), [`PlaybackControl`](src/main/java/com/comp2042/controller/PlaybackControl.java) | Centralises valid ready, running, paused, finished and disposed transitions; this is a state machine, not a claim that the GoF State pattern is implemented. |
| Snapshot-based persistence | [`GameSnapshot`](src/main/java/com/comp2042/model/save/GameSnapshot.java), [`SnakeSnapshot`](src/main/java/com/comp2042/model/save/SnakeSnapshot.java), [`SaveGameCodec`](src/main/java/com/comp2042/persistence/SaveGameCodec.java) | Captures and reconstructs gameplay state without serialising JavaFX presentation objects. |

The [high-level class diagrams](Design.pdf) document the structural relationships supporting these decisions. Section 3.2 explains the maintenance changes, and Sections 6 and 7 identify the new and modified Java types.

### 3.6 Test plan, test cases and results

#### Test plan

The testing strategy combines JUnit 5 unit tests, regression tests, component/integration tests and JavaFX presentation tests. The objectives are to preserve original game behaviour during refactoring, reproduce and prevent known defects, validate new features and check interactions between components. Deterministic random sources and fake audio services isolate behaviour from external dependencies. Temporary file-based repositories and real controller integration tests exercise persistence and lifecycle behaviour. GitHub Actions runs the Maven test suite on JDK 25 with a virtual display for JavaFX tests.

**Execution environment:** JDK 25, JavaFX 25.0.1, Maven, JUnit 5.11.4 and JaCoCo 0.8.14. Run `mvn clean test` for the test suite or `mvn clean verify` for full Maven verification. Success criteria are zero failures/errors, correct expected behaviour in the cases below and no unexpected regressions. Coverage is a supporting quality measure, not proof that the application is defect-free.

#### Representative automated test cases

The following cases are drawn from the actual test classes. The result column reports the saved Surefire results for the entire named class on 6 December 2026, rather than a newly executed test or an invented manual result.

| ID | Test area / scenario | Expected result | Automated test evidence | Recorded class result |
|---|---|---|---|---|
| TC-01 | Input buffering | Reject reverse, duplicate or invalid inputs; enforce capacity two. | [`DirectionInputBufferTest`](src/test/java/com/comp2042/controller/DirectionInputBufferTest.java) | 20/20 passed |
| TC-02 | Collision detection | Detect obstacles and body collisions; permit valid unoccupied movement. | [`CollisionCheckerTest`](src/test/java/com/comp2042/model/CollisionCheckerTest.java) | 16/16 passed |
| TC-03 | Random placement | Retry occupied positions with a bounded fallback; handle full boards. | [`PlacementFinderTest`](src/test/java/com/comp2042/util/PlacementFinderTest.java) | 5/5 passed |
| TC-04 | Power-up lifecycle | Refresh repeated effects; replace conflicting speed effects and retain compatible ones. | [`PowerUpManagerTest`](src/test/java/com/comp2042/model/powerup/PowerUpManagerTest.java) | 22/22 passed |
| TC-05 | Shield protection | Protect against fatal wall, obstacle or self collision when active. | [`ShieldCollisionTest`](src/test/java/com/comp2042/model/ShieldCollisionTest.java) | 14/14 passed |
| TC-06 | Game lifecycle | Allow valid start, pause, resume, finish, reset and dispose transitions. | [`GameStateMachineTest`](src/test/java/com/comp2042/model/GameStateMachineTest.java) | 38/38 passed |
| TC-07 | Game mode rules | Adventure completes at its target; Endless completes when board capacity is reached. | [`GameModeRulesTest`](src/test/java/com/comp2042/model/GameModeRulesTest.java) | 9/9 passed |
| TC-08 | Adventure progression | Initially unlock Level 1; completion unlocks the next level; replay does not reduce progress. | [`LevelProgressionTest`](src/test/java/com/comp2042/model/level/LevelProgressionTest.java) | 8/8 passed |
| TC-09 | Save/load integration | Round-trip actual Adventure and Endless controller state and restore the paused lifecycle. | [`LiveSaveLoadIntegrationTest`](src/test/java/com/comp2042/controller/LiveSaveLoadIntegrationTest.java) | 5/5 passed |
| TC-10 | Save format | Encode/decode game state, body order and remaining power-up durations. | [`SaveGameCodecTest`](src/test/java/com/comp2042/persistence/SaveGameCodecTest.java) | 25/25 passed |
| TC-11 | Completed sessions | Reject duplicate completion and restored completed saves; preserve unrelated save slots. | [`CompletedSessionTest`](src/test/java/com/comp2042/persistence/CompletedSessionTest.java) | 12/12 passed |
| TC-12 | Leaderboard | Record valid high scores and reject zero-score submissions. | [`LeaderboardTest`](src/test/java/com/comp2042/model/leaderboard/LeaderboardTest.java) | 28/28 passed |
| TC-13 | Audio settings | Apply configured sound volume and validate settings/service dependencies. | [`AudioManagerTest`](src/test/java/com/comp2042/audio/AudioManagerTest.java) | 55/55 passed |
| TC-14 | Game outcomes | Display the appropriate end overlay and permit replay. | [`GameEndIntegrationTest`](src/test/java/com/comp2042/controller/GameEndIntegrationTest.java) | 4/4 passed |
| TC-15 | Fullscreen controls | Enter and exit fullscreen using supported keyboard commands. | [`FullscreenControlTest`](src/test/java/com/comp2042/controller/FullscreenControlTest.java) | 15/15 passed |
| TC-16 | Responsive layout | Preserve board position and avoid overlapping guides during scaling. | [`ResponsiveGameplayLayoutTest`](src/test/java/com/comp2042/view/ResponsiveGameplayLayoutTest.java) | 11/11 passed |

The full suite records 1,913 passing tests; the cases above are representative subsets, not additional tests. The complete test sources are in [src/test/java/](src/test/java/). Section 3.4 reports overall results and coverage.

#### Manual demonstration evidence

The submitted `Demo.mp4` complements automated tests with representative user workflows: menu/instructions, audio settings, Adventure gameplay and power-ups, level completion, save/load, game over and replay, Endless difficulty selection and leaderboard interaction. These are demonstrations of selected workflows rather than an exhaustive cross-platform manual test report.

## 4. Implemented but Not Working Properly

No functional defects are known from the recorded automated test results and the demonstrated gameplay workflows. Cross-platform manual verification has not been completed.

### Known design limitations

| Limitation | Explanation |
|---|---|
| Keyboard-only gameplay | Movement uses arrow keys or WASD; touch and gamepad controls are outside the implemented scope. |
| One save slot per mode | Adventure and Endless each have one saved-session slot; replacing an existing save requires confirmation. |
| Five fixed Adventure levels | Level objectives and difficulty configurations are predefined; there is no level editor or procedural level progression. |
| Local persistence | Progress, saved games, leaderboards and preferences are stored locally rather than synchronised online. |
| Audio environment | Audible music and sound effects depend on JavaFX Media support, the machine's audio output and its volume/mute settings. |

## 5. Features Not Implemented

The following optional enhancements were considered but not implemented:

- **Scoring combo system:** not included in the final scope; scoring uses the implemented coin-based points system.
- **Adaptive difficulty:** not included in the final scope; Adventure uses predefined levels and Endless uses selectable difficulty profiles.
- **Poison coin and separate double-points power-up:** not included in the final scope; the existing Gold Coin provides bonus points.

These optional enhancements were not pursued in the final implementation.

## 6. New Java Classes

Comparing the original commit with the submitted source inventory identifies **120 new production Java source types** (including classes, interfaces, records and enums) and **13 retained original classes**. The relocated original classes are listed in Section 7, not counted as new. Every source link below points to its exact location under `src/main/java/com/comp2042/`.

### 6.1 Production Java types

#### `com.comp2042.app` (2 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`SceneNavigator`](src/main/java/com/comp2042/app/SceneNavigator.java) | Coordinates navigation between the main menu and gameplay windows. |
| [`WindowAppearance`](src/main/java/com/comp2042/app/WindowAppearance.java) | Utility for maintaining consistent application window appearance. |

#### `com.comp2042.audio` (8 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`ApplicationAudio`](src/main/java/com/comp2042/audio/ApplicationAudio.java) | Application-wide audio lifecycle management. |
| [`AudioEventListener`](src/main/java/com/comp2042/audio/AudioEventListener.java) | Gameplay audio feedback. |
| [`AudioManager`](src/main/java/com/comp2042/audio/AudioManager.java) | Coordinates sound effects, background music and audio configuration. |
| [`AudioService`](src/main/java/com/comp2042/audio/AudioService.java) | Defines the operations required for application audio playback. |
| [`AudioSettings`](src/main/java/com/comp2042/audio/AudioSettings.java) | Represents immutable application audio preferences. |
| [`JavaFxAudioService`](src/main/java/com/comp2042/audio/JavaFxAudioService.java) | JavaFX implementation of the audio playback service. |
| [`MusicTrack`](src/main/java/com/comp2042/audio/MusicTrack.java) | Defines the background music tracks available within the game. |
| [`SoundEffect`](src/main/java/com/comp2042/audio/SoundEffect.java) | Defines the sound effects available within the application. |

#### `com.comp2042.controller` (19 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`DifficultySelectionController`](src/main/java/com/comp2042/controller/DifficultySelectionController.java) | Handles player interactions on the Endless difficulty selection screen. |
| [`DirectionInputBuffer`](src/main/java/com/comp2042/controller/DirectionInputBuffer.java) | Stores at most two upcoming direction changes in FIFO order. |
| [`DirectionValidator`](src/main/java/com/comp2042/controller/DirectionValidator.java) | Provides validation for requested movement directions. |
| [`FullscreenControl`](src/main/java/com/comp2042/controller/FullscreenControl.java) | Coordinates fullscreen keyboard commands and layout updates. |
| [`GameLoop`](src/main/java/com/comp2042/controller/GameLoop.java) | Coordinates the operations performed during a gameplay tick. |
| [`GameModeController`](src/main/java/com/comp2042/controller/GameModeController.java) | Handles player interactions on the game mode selection screen. |
| [`InputHandler`](src/main/java/com/comp2042/controller/InputHandler.java) | Routes gameplay keyboard commands to their corresponding controller operations. |
| [`InputState`](src/main/java/com/comp2042/controller/InputState.java) | Manages movement direction and pending keyboard input. |
| [`InstructionsController`](src/main/java/com/comp2042/controller/InstructionsController.java) | Manages the How to Play screen and instructional navigation. |
| [`LeaderboardSession`](src/main/java/com/comp2042/controller/LeaderboardSession.java) | Manages leaderboard result capture for a gameplay attempt. |
| [`LeaderboardSubmission`](src/main/java/com/comp2042/controller/LeaderboardSubmission.java) | Coordinates submission of a completed gameplay result to the leaderboard. |
| [`LevelSelectionController`](src/main/java/com/comp2042/controller/LevelSelectionController.java) | Manages the Adventure level selection screen. |
| [`MenuActions`](src/main/java/com/comp2042/controller/MenuActions.java) | Coordinates the primary actions available from the main menu. |
| [`PauseActions`](src/main/java/com/comp2042/controller/PauseActions.java) | Coordinates the shared pause-menu and keyboard actions for an active gameplay session. |
| [`PauseKeyGuard`](src/main/java/com/comp2042/controller/PauseKeyGuard.java) | Prevents repeated pause actions while a keyboard key remains pressed. |
| [`PauseKeyboardControl`](src/main/java/com/comp2042/controller/PauseKeyboardControl.java) | Manages pause-related keyboard events for a gameplay scene. |
| [`PlaybackControl`](src/main/java/com/comp2042/controller/PlaybackControl.java) | Coordinates gameplay lifecycle transitions and playback operations. |
| [`PowerUpLifecycle`](src/main/java/com/comp2042/controller/PowerUpLifecycle.java) | Controls timed power-up advancement according to the current gameplay lifecycle. |
| [`SaveGameController`](src/main/java/com/comp2042/controller/SaveGameController.java) | Coordinates player-initiated saving. |

#### `com.comp2042.event` (5 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`GameEvent`](src/main/java/com/comp2042/event/GameEvent.java) | Represents an immutable snapshot of a gameplay notification. |
| [`GameEventDispatcher`](src/main/java/com/comp2042/event/GameEventDispatcher.java) | Manages event subscriptions and dispatches gameplay notifications to registered observers. |
| [`GameEventListener`](src/main/java/com/comp2042/event/GameEventListener.java) | Defines the common observer contract for gameplay events. |
| [`GameEventPublisher`](src/main/java/com/comp2042/event/GameEventPublisher.java) | Constructs and publishes immutable gameplay events. |
| [`GameEventType`](src/main/java/com/comp2042/event/GameEventType.java) | Defines the supported gameplay notification types. |

#### `com.comp2042.model` (14 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`AdventureBoardSetup`](src/main/java/com/comp2042/model/AdventureBoardSetup.java) | Initialises the obstacle layout for Adventure gameplay. |
| [`Board`](src/main/java/com/comp2042/model/Board.java) | Represents the fixed dimensions and spatial boundaries of the game board. |
| [`BoardStateRestorer`](src/main/java/com/comp2042/model/BoardStateRestorer.java) | Reconstructs board configuration and obstacles from a validated gameplay snapshot. |
| [`CollisionChecker`](src/main/java/com/comp2042/model/CollisionChecker.java) | Provides stateless collision detection operations for snake movement. |
| [`Difficulty`](src/main/java/com/comp2042/model/Difficulty.java) | Defines the supported difficulty profiles for gameplay. |
| [`Direction`](src/main/java/com/comp2042/model/Direction.java) | Type-safe cardinal movement directions. |
| [`GameConfig`](src/main/java/com/comp2042/model/GameConfig.java) | Represents the immutable configuration of a game session. |
| [`GameInstructions`](src/main/java/com/comp2042/model/GameInstructions.java) | Provides the instructional content displayed on the How to Play screen. |
| [`GameMode`](src/main/java/com/comp2042/model/GameMode.java) | Defines the supported game modes. |
| [`GameOutcome`](src/main/java/com/comp2042/model/GameOutcome.java) | Resolves finished-session outcomes consistently, prioritising collisions and placement exhaustion. |
| [`GameState`](src/main/java/com/comp2042/model/GameState.java) | Represents the possible lifecycle states of a game session. |
| [`GameStateMachine`](src/main/java/com/comp2042/model/GameStateMachine.java) | Manages the lifecycle transitions of a game session. |
| [`GridPoint`](src/main/java/com/comp2042/model/GridPoint.java) | Immutable board coordinate. |
| [`InstructionTopic`](src/main/java/com/comp2042/model/InstructionTopic.java) | Defines the categories used to organise game instructions. |

#### `com.comp2042.model.leaderboard` (6 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`CompletedScore`](src/main/java/com/comp2042/model/leaderboard/CompletedScore.java) | Represents the immutable result of a completed gameplay session. |
| [`Leaderboard`](src/main/java/com/comp2042/model/leaderboard/Leaderboard.java) | Manages independent collections of ranked high score records. |
| [`LeaderboardCategories`](src/main/java/com/comp2042/model/leaderboard/LeaderboardCategories.java) | Provides the leaderboard categories available to players. |
| [`LeaderboardCategory`](src/main/java/com/comp2042/model/leaderboard/LeaderboardCategory.java) | Identifies an independent leaderboard ranking category. |
| [`LeaderboardEntry`](src/main/java/com/comp2042/model/leaderboard/LeaderboardEntry.java) | Represents an immutable named leaderboard record. |
| [`LeaderboardService`](src/main/java/com/comp2042/model/leaderboard/LeaderboardService.java) | Coordinates leaderboard qualification, ranking and persistent storage operations. |

#### `com.comp2042.model.level` (4 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`AdventureProgressService`](src/main/java/com/comp2042/model/level/AdventureProgressService.java) | Coordinates Adventure level progression and persistent storage. |
| [`LevelConfig`](src/main/java/com/comp2042/model/level/LevelConfig.java) | Represents the immutable configuration of an Adventure level. |
| [`LevelProgression`](src/main/java/com/comp2042/model/level/LevelProgression.java) | Manages the completion and unlocking of Adventure levels. |
| [`LevelRepository`](src/main/java/com/comp2042/model/level/LevelRepository.java) | Provides the predefined configurations for Adventure levels. |

#### `com.comp2042.model.mode` (4 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`AdventureModeRules`](src/main/java/com/comp2042/model/mode/AdventureModeRules.java) | Implements the completion strategy for Adventure Mode. |
| [`EndlessModeRules`](src/main/java/com/comp2042/model/mode/EndlessModeRules.java) | Implements the completion strategy for Endless Mode. |
| [`GameModeRules`](src/main/java/com/comp2042/model/mode/GameModeRules.java) | Defines the completion rules for a gameplay mode. |
| [`GameModeRulesFactory`](src/main/java/com/comp2042/model/mode/GameModeRulesFactory.java) | Creates the appropriate completion strategy for a configured gameplay mode. |

#### `com.comp2042.model.powerup` (12 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`ActivePowerUp`](src/main/java/com/comp2042/model/powerup/ActivePowerUp.java) | Represents the immutable state of an active timed power-up. |
| [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java) | Selects and creates collectible coins for gameplay. |
| [`CoinType`](src/main/java/com/comp2042/model/powerup/CoinType.java) | Defines the supported collectible coin types. |
| [`PowerUpContext`](src/main/java/com/comp2042/model/powerup/PowerUpContext.java) | Defines the gameplay operations available to coin effects. |
| [`PowerUpEffect`](src/main/java/com/comp2042/model/powerup/PowerUpEffect.java) | Defines a strategy for applying a collectible coin effect. |
| [`PowerUpManager`](src/main/java/com/comp2042/model/powerup/PowerUpManager.java) | Manages activation, countdown, expiration and consumption of timed power-up effects. |
| [`PowerUpSnapshot`](src/main/java/com/comp2042/model/powerup/PowerUpSnapshot.java) | Represents an immutable snapshot of active timed power-ups. |
| [`PowerUpStateRestorer`](src/main/java/com/comp2042/model/powerup/PowerUpStateRestorer.java) | Captures, validates and restores timed power-up states. |
| [`PowerUpType`](src/main/java/com/comp2042/model/powerup/PowerUpType.java) | Defines the supported timed power-up effects. |
| [`ShieldCoin`](src/main/java/com/comp2042/model/powerup/ShieldCoin.java) | Represents a collectible that activates temporary one-hit collision protection. |
| [`SlowMotionCoin`](src/main/java/com/comp2042/model/powerup/SlowMotionCoin.java) | Represents a collectible that temporarily reduces the snake's movement rate. |
| [`TimedPowerUpContext`](src/main/java/com/comp2042/model/powerup/TimedPowerUpContext.java) | Applies timed power-up effects to the current gameplay session. |

#### `com.comp2042.model.save` (7 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`CoinSnapshot`](src/main/java/com/comp2042/model/save/CoinSnapshot.java) | Immutable position and type of the current coin. |
| [`GameConfigurationSnapshot`](src/main/java/com/comp2042/model/save/GameConfigurationSnapshot.java) | Immutable configuration required to recreate a game. |
| [`GameSnapshot`](src/main/java/com/comp2042/model/save/GameSnapshot.java) | Immutable memento representing unfinished gameplay. |
| [`PowerUpSaveState`](src/main/java/com/comp2042/model/save/PowerUpSaveState.java) | Immutable state of an active timed power-up. |
| [`SaveGameService`](src/main/java/com/comp2042/model/save/SaveGameService.java) | Coordinates saving, loading and completion protection for gameplay sessions. |
| [`SavedGame`](src/main/java/com/comp2042/model/save/SavedGame.java) | A saved gameplay snapshot with persistent metadata. |
| [`SnakeSnapshot`](src/main/java/com/comp2042/model/save/SnakeSnapshot.java) | Immutable snake body and movement state. |

#### `com.comp2042.persistence` (10 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`AdventureProgressRepository`](src/main/java/com/comp2042/persistence/AdventureProgressRepository.java) | Persistence abstraction for Adventure progression. |
| [`AudioSettingsRepository`](src/main/java/com/comp2042/persistence/AudioSettingsRepository.java) | Persistent audio settings abstraction. |
| [`CompletedSessionStore`](src/main/java/com/comp2042/persistence/CompletedSessionStore.java) | Persistent record of completed gameplay sessions. |
| [`FileAdventureProgressRepository`](src/main/java/com/comp2042/persistence/FileAdventureProgressRepository.java) | File-based storage for Adventure progression. |
| [`FileAudioSettingsRepository`](src/main/java/com/comp2042/persistence/FileAudioSettingsRepository.java) | File-based persistence for audio preferences. |
| [`FileLeaderboardRepository`](src/main/java/com/comp2042/persistence/FileLeaderboardRepository.java) | Provides file-based persistence for leaderboard records. |
| [`FileSaveGameRepository`](src/main/java/com/comp2042/persistence/FileSaveGameRepository.java) | File-based saved game persistence. |
| [`LeaderboardRepository`](src/main/java/com/comp2042/persistence/LeaderboardRepository.java) | Defines persistent storage operations for leaderboard records. |
| [`SaveGameCodec`](src/main/java/com/comp2042/persistence/SaveGameCodec.java) | Encodes and decodes versioned saved game data. |
| [`SaveGameRepository`](src/main/java/com/comp2042/persistence/SaveGameRepository.java) | Persistent gameplay storage and completed session protection. |

#### `com.comp2042.util` (7 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`DefaultRandomSource`](src/main/java/com/comp2042/util/DefaultRandomSource.java) | Default implementation of the random source abstraction. |
| [`GameLogger`](src/main/java/com/comp2042/util/GameLogger.java) | Provides centralised logging utilities for the application. |
| [`GameResources`](src/main/java/com/comp2042/util/GameResources.java) | Centralised definitions of application resource paths. |
| [`PlacementFinder`](src/main/java/com/comp2042/util/PlacementFinder.java) | Provides bounded random placement within a gameplay board. |
| [`RandomSource`](src/main/java/com/comp2042/util/RandomSource.java) | Abstraction for random integer generation. |
| [`ResourceLoader`](src/main/java/com/comp2042/util/ResourceLoader.java) | Centralised application resource loading and diagnostic reporting. |
| [`ScaleCalculator`](src/main/java/com/comp2042/util/ScaleCalculator.java) | Provides reusable graphical scaling calculations. |

#### `com.comp2042.view` (22 new types)

| New Java type (source link) | Purpose |
|---|---|
| [`AdventureHud`](src/main/java/com/comp2042/view/AdventureHud.java) | Displays the current Adventure level and objective progress. |
| [`AdventureWinDialog`](src/main/java/com/comp2042/view/AdventureWinDialog.java) | Displays the victory overlay following successful completion of an Adventure level. |
| [`AudioSettingsView`](src/main/java/com/comp2042/view/AudioSettingsView.java) | User interface for persistent audio preferences. |
| [`BoardRenderer`](src/main/java/com/comp2042/view/BoardRenderer.java) | Renders the Snake gameplay board using a JavaFX canvas. |
| [`CoinGuideView`](src/main/java/com/comp2042/view/CoinGuideView.java) | Displays a compact reference guide for coins and their associated effects. |
| [`CoinMarkerRenderer`](src/main/java/com/comp2042/view/CoinMarkerRenderer.java) | Provides graphical identification markers for special coins. |
| [`ControlsGuideView`](src/main/java/com/comp2042/view/ControlsGuideView.java) | Displays a compact keyboard reference beside the gameplay board. |
| [`GameEndOverlay`](src/main/java/com/comp2042/view/GameEndOverlay.java) | Displays the standard end-of-game overlay within the gameplay scene. |
| [`GameplayBoardPane`](src/main/java/com/comp2042/view/GameplayBoardPane.java) | Displays gameplay information in the unused space surrounding the existing board. |
| [`HighScoreDialog`](src/main/java/com/comp2042/view/HighScoreDialog.java) | Presents a dialog for submitting a qualifying leaderboard result. |
| [`HighScoreHud`](src/main/java/com/comp2042/view/HighScoreHud.java) | Displays the best score associated with the current gameplay category. |
| [`HudLayoutCalculator`](src/main/java/com/comp2042/view/HudLayoutCalculator.java) | Provides layout and scaling calculations for gameplay presentation. |
| [`HudView`](src/main/java/com/comp2042/view/HudView.java) | Presents the current gameplay score in the main heads-up display. |
| [`LeaderboardView`](src/main/java/com/comp2042/view/LeaderboardView.java) | Displays persisted leaderboard rankings for individual game categories. |
| [`ObjectiveGuideView`](src/main/java/com/comp2042/view/ObjectiveGuideView.java) | Displays the current gameplay objective. |
| [`PauseOverlay`](src/main/java/com/comp2042/view/PauseOverlay.java) | Displays an in-game overlay while gameplay is paused. |
| [`PauseSaveButton`](src/main/java/com/comp2042/view/PauseSaveButton.java) | Save Game action for the pause menu. |
| [`PowerUpHud`](src/main/java/com/comp2042/view/PowerUpHud.java) | Presents active timed power-ups during gameplay. |
| [`SavedGameView`](src/main/java/com/comp2042/view/SavedGameView.java) | Displays saved Adventure and Endless gameplay. |
| [`SpriteCache`](src/main/java/com/comp2042/view/SpriteCache.java) | Caches generated sprites according to their type and rotation. |
| [`SpriteType`](src/main/java/com/comp2042/view/SpriteType.java) | Identifies the graphical sprites used to render the snake. |
| [`TurnTracker`](src/main/java/com/comp2042/view/TurnTracker.java) | Maintains graphical turn information for the gameplay board. |

### 6.2 New test classes and support types

The original game had no production test sources under `src/test/java`. The final snapshot contains 143 test/support Java source files. The following package-grouped inventory links each test class; class names identify the component or scenario under test. These tests are separate from the 120 production types above.

**`com.comp2042`:** [`BuildSmokeTest`](src/test/java/com/comp2042/BuildSmokeTest.java).

**`app`:** [`BeigeThemeTest`](src/test/java/com/comp2042/app/BeigeThemeTest.java), [`SceneNavigatorTest`](src/test/java/com/comp2042/app/SceneNavigatorTest.java).

**`audio`:** [`ApplicationAudioTest`](src/test/java/com/comp2042/audio/ApplicationAudioTest.java), [`AudioEventListenerTest`](src/test/java/com/comp2042/audio/AudioEventListenerTest.java), [`AudioGameplayIntegrationTest`](src/test/java/com/comp2042/audio/AudioGameplayIntegrationTest.java), [`AudioManagerTest`](src/test/java/com/comp2042/audio/AudioManagerTest.java), [`AudioResourceDefinitionsTest`](src/test/java/com/comp2042/audio/AudioResourceDefinitionsTest.java), [`AudioResourceTest`](src/test/java/com/comp2042/audio/AudioResourceTest.java), [`AudioSettingsTest`](src/test/java/com/comp2042/audio/AudioSettingsTest.java), [`AudioSettingsViewTest`](src/test/java/com/comp2042/audio/AudioSettingsViewTest.java), [`FakeAudioService`](src/test/java/com/comp2042/audio/FakeAudioService.java), [`GameplayMusicOutcomeTest`](src/test/java/com/comp2042/audio/GameplayMusicOutcomeTest.java), [`JavaFxAudioServiceTest`](src/test/java/com/comp2042/audio/JavaFxAudioServiceTest.java), [`LoadedGameAudioTest`](src/test/java/com/comp2042/audio/LoadedGameAudioTest.java).

**`controller`:** [`BufferedInputStateTest`](src/test/java/com/comp2042/controller/BufferedInputStateTest.java), [`DifficultySelectionControllerTest`](src/test/java/com/comp2042/controller/DifficultySelectionControllerTest.java), [`DirectionInputBufferTest`](src/test/java/com/comp2042/controller/DirectionInputBufferTest.java), [`DirectionValidatorTest`](src/test/java/com/comp2042/controller/DirectionValidatorTest.java), [`FullscreenControlTest`](src/test/java/com/comp2042/controller/FullscreenControlTest.java), [`GameEndIntegrationTest`](src/test/java/com/comp2042/controller/GameEndIntegrationTest.java), [`GameEndTestLeaderboard`](src/test/java/com/comp2042/controller/GameEndTestLeaderboard.java), [`GameLoopExecutionTest`](src/test/java/com/comp2042/controller/GameLoopExecutionTest.java), [`GameLoopTest`](src/test/java/com/comp2042/controller/GameLoopTest.java), [`GameModeIntegrationTest`](src/test/java/com/comp2042/controller/GameModeIntegrationTest.java), [`GameStateTest`](src/test/java/com/comp2042/controller/GameStateTest.java), [`InputHandlerTest`](src/test/java/com/comp2042/controller/InputHandlerTest.java), [`InputStateRestorationTest`](src/test/java/com/comp2042/controller/InputStateRestorationTest.java), [`InputStateTest`](src/test/java/com/comp2042/controller/InputStateTest.java), [`InstructionsControllerTest`](src/test/java/com/comp2042/controller/InstructionsControllerTest.java), [`LeaderboardGameplayIntegrationTest`](src/test/java/com/comp2042/controller/LeaderboardGameplayIntegrationTest.java), [`LeaderboardSessionTest`](src/test/java/com/comp2042/controller/LeaderboardSessionTest.java), [`LeaderboardSubmissionTest`](src/test/java/com/comp2042/controller/LeaderboardSubmissionTest.java), [`LiveSaveLoadIntegrationTest`](src/test/java/com/comp2042/controller/LiveSaveLoadIntegrationTest.java), [`MenuActionsTest`](src/test/java/com/comp2042/controller/MenuActionsTest.java), [`MovementControlsIntegrationTest`](src/test/java/com/comp2042/controller/MovementControlsIntegrationTest.java), [`MovementLifecycleIntegrationTest`](src/test/java/com/comp2042/controller/MovementLifecycleIntegrationTest.java), [`PauseKeyGuardTest`](src/test/java/com/comp2042/controller/PauseKeyGuardTest.java), [`PauseStateTest`](src/test/java/com/comp2042/controller/PauseStateTest.java), [`PowerUpGameplayIntegrationTest`](src/test/java/com/comp2042/controller/PowerUpGameplayIntegrationTest.java), [`PowerUpLifecycleTest`](src/test/java/com/comp2042/controller/PowerUpLifecycleTest.java), [`PowerUpStateRestorationTest`](src/test/java/com/comp2042/controller/PowerUpStateRestorationTest.java).

**`event`:** [`GameEventDispatcherTest`](src/test/java/com/comp2042/event/GameEventDispatcherTest.java), [`GameEventFailureTest`](src/test/java/com/comp2042/event/GameEventFailureTest.java), [`GameEventIntegrationTest`](src/test/java/com/comp2042/event/GameEventIntegrationTest.java), [`GameEventTest`](src/test/java/com/comp2042/event/GameEventTest.java).

**`model`:** [`AudioInstructionsTest`](src/test/java/com/comp2042/model/AudioInstructionsTest.java), [`BoardStateRestorerTest`](src/test/java/com/comp2042/model/BoardStateRestorerTest.java), [`BoardTest`](src/test/java/com/comp2042/model/BoardTest.java), [`CoinFactoryWeightedTest`](src/test/java/com/comp2042/model/CoinFactoryWeightedTest.java), [`CollisionCheckerTest`](src/test/java/com/comp2042/model/CollisionCheckerTest.java), [`DifficultyProfileTest`](src/test/java/com/comp2042/model/DifficultyProfileTest.java), [`DifficultyTest`](src/test/java/com/comp2042/model/DifficultyTest.java), [`DirectionTest`](src/test/java/com/comp2042/model/DirectionTest.java), [`EncapsulationTest`](src/test/java/com/comp2042/model/EncapsulationTest.java), [`EndlessDifficultyTest`](src/test/java/com/comp2042/model/EndlessDifficultyTest.java), [`GameConfigEnumTest`](src/test/java/com/comp2042/model/GameConfigEnumTest.java), [`GameConfigTest`](src/test/java/com/comp2042/model/GameConfigTest.java), [`GameInstructionsTest`](src/test/java/com/comp2042/model/GameInstructionsTest.java), [`GameModeRulesTest`](src/test/java/com/comp2042/model/GameModeRulesTest.java), [`GameModeTest`](src/test/java/com/comp2042/model/GameModeTest.java), [`GameOutcomeTest`](src/test/java/com/comp2042/model/GameOutcomeTest.java), [`GameStateMachineTest`](src/test/java/com/comp2042/model/GameStateMachineTest.java), [`GridPointTest`](src/test/java/com/comp2042/model/GridPointTest.java), [`LeaderboardInstructionsTest`](src/test/java/com/comp2042/model/LeaderboardInstructionsTest.java), [`MovementInstructionsTest`](src/test/java/com/comp2042/model/MovementInstructionsTest.java), [`ObstacleEncapsulationTest`](src/test/java/com/comp2042/model/ObstacleEncapsulationTest.java), [`ObstacleTest`](src/test/java/com/comp2042/model/ObstacleTest.java), [`PlacementTest`](src/test/java/com/comp2042/model/PlacementTest.java), [`PowerUpInstructionsTest`](src/test/java/com/comp2042/model/PowerUpInstructionsTest.java), [`ScoreTrackerTest`](src/test/java/com/comp2042/model/ScoreTrackerTest.java), [`ShieldCollisionTest`](src/test/java/com/comp2042/model/ShieldCollisionTest.java), [`ShieldRecoveryInputTest`](src/test/java/com/comp2042/model/ShieldRecoveryInputTest.java), [`SnakeTest`](src/test/java/com/comp2042/model/SnakeTest.java).

**`model.leaderboard`:** [`CompletedScoreTest`](src/test/java/com/comp2042/model/leaderboard/CompletedScoreTest.java), [`LeaderboardCategoriesTest`](src/test/java/com/comp2042/model/leaderboard/LeaderboardCategoriesTest.java), [`LeaderboardCategoryTest`](src/test/java/com/comp2042/model/leaderboard/LeaderboardCategoryTest.java), [`LeaderboardEntryTest`](src/test/java/com/comp2042/model/leaderboard/LeaderboardEntryTest.java), [`LeaderboardServiceTest`](src/test/java/com/comp2042/model/leaderboard/LeaderboardServiceTest.java), [`LeaderboardTest`](src/test/java/com/comp2042/model/leaderboard/LeaderboardTest.java).

**`model.level`:** [`AdventureLevelIntegrationTest`](src/test/java/com/comp2042/model/level/AdventureLevelIntegrationTest.java), [`AdventureProgressServiceTest`](src/test/java/com/comp2042/model/level/AdventureProgressServiceTest.java), [`LevelConfigTest`](src/test/java/com/comp2042/model/level/LevelConfigTest.java), [`LevelProgressionTest`](src/test/java/com/comp2042/model/level/LevelProgressionTest.java), [`LevelRepositoryTest`](src/test/java/com/comp2042/model/level/LevelRepositoryTest.java), [`LevelResourceTest`](src/test/java/com/comp2042/model/level/LevelResourceTest.java).

**`model.powerup`:** [`ActivePowerUpTest`](src/test/java/com/comp2042/model/powerup/ActivePowerUpTest.java), [`CoinFactoryTest`](src/test/java/com/comp2042/model/powerup/CoinFactoryTest.java), [`CoinScoringTest`](src/test/java/com/comp2042/model/powerup/CoinScoringTest.java), [`CoinTest`](src/test/java/com/comp2042/model/powerup/CoinTest.java), [`NewCoinEffectsTest`](src/test/java/com/comp2042/model/powerup/NewCoinEffectsTest.java), [`PowerUpContextTest`](src/test/java/com/comp2042/model/powerup/PowerUpContextTest.java), [`PowerUpEffectTest`](src/test/java/com/comp2042/model/powerup/PowerUpEffectTest.java), [`PowerUpManagerTest`](src/test/java/com/comp2042/model/powerup/PowerUpManagerTest.java), [`PowerUpSnapshotTest`](src/test/java/com/comp2042/model/powerup/PowerUpSnapshotTest.java), [`PowerUpTypeTest`](src/test/java/com/comp2042/model/powerup/PowerUpTypeTest.java), [`ShieldEffectTest`](src/test/java/com/comp2042/model/powerup/ShieldEffectTest.java), [`SlowMotionEffectTest`](src/test/java/com/comp2042/model/powerup/SlowMotionEffectTest.java), [`TimedPowerUpContextTest`](src/test/java/com/comp2042/model/powerup/TimedPowerUpContextTest.java).

**`model.save`:** [`GameSnapshotTest`](src/test/java/com/comp2042/model/save/GameSnapshotTest.java).

**`persistence`:** [`BufferedSaveLoadRegressionTest`](src/test/java/com/comp2042/persistence/BufferedSaveLoadRegressionTest.java), [`CompletedSessionTest`](src/test/java/com/comp2042/persistence/CompletedSessionTest.java), [`FileAdventureProgressRepositoryTest`](src/test/java/com/comp2042/persistence/FileAdventureProgressRepositoryTest.java), [`FileAudioSettingsRepositoryTest`](src/test/java/com/comp2042/persistence/FileAudioSettingsRepositoryTest.java), [`FileLeaderboardRepositoryTest`](src/test/java/com/comp2042/persistence/FileLeaderboardRepositoryTest.java), [`FileSaveGameRepositoryTest`](src/test/java/com/comp2042/persistence/FileSaveGameRepositoryTest.java), [`SaveGameCodecTest`](src/test/java/com/comp2042/persistence/SaveGameCodecTest.java), [`SaveGameTestData`](src/test/java/com/comp2042/persistence/SaveGameTestData.java), [`SaveGameWorkflowTest`](src/test/java/com/comp2042/persistence/SaveGameWorkflowTest.java), [`SaveLoadRegressionTest`](src/test/java/com/comp2042/persistence/SaveLoadRegressionTest.java), [`SavedGameViewTest`](src/test/java/com/comp2042/persistence/SavedGameViewTest.java).

**`util`:** [`DifficultyResourceTest`](src/test/java/com/comp2042/util/DifficultyResourceTest.java), [`ErrorDiagnosticsTest`](src/test/java/com/comp2042/util/ErrorDiagnosticsTest.java), [`FakeRandomSource`](src/test/java/com/comp2042/util/FakeRandomSource.java), [`FxTestSupport`](src/test/java/com/comp2042/util/FxTestSupport.java), [`GameLoggerTest`](src/test/java/com/comp2042/util/GameLoggerTest.java), [`GameModeResourceTest`](src/test/java/com/comp2042/util/GameModeResourceTest.java), [`GameResourcesTest`](src/test/java/com/comp2042/util/GameResourcesTest.java), [`HudStylesheetTest`](src/test/java/com/comp2042/util/HudStylesheetTest.java), [`InstructionsResourceTest`](src/test/java/com/comp2042/util/InstructionsResourceTest.java), [`MenuResourceTest`](src/test/java/com/comp2042/util/MenuResourceTest.java), [`PauseResourceTest`](src/test/java/com/comp2042/util/PauseResourceTest.java), [`PlacementFinderTest`](src/test/java/com/comp2042/util/PlacementFinderTest.java), [`RandomSourceTest`](src/test/java/com/comp2042/util/RandomSourceTest.java), [`ResourceImageTest`](src/test/java/com/comp2042/util/ResourceImageTest.java), [`ResourceLoaderTest`](src/test/java/com/comp2042/util/ResourceLoaderTest.java), [`ScaleCalculatorTest`](src/test/java/com/comp2042/util/ScaleCalculatorTest.java).

**`view`:** [`AdventureHudTest`](src/test/java/com/comp2042/view/AdventureHudTest.java), [`AdventureWinDialogTest`](src/test/java/com/comp2042/view/AdventureWinDialogTest.java), [`CoinMarkerRendererTest`](src/test/java/com/comp2042/view/CoinMarkerRendererTest.java), [`CoinSpriteResourceTest`](src/test/java/com/comp2042/view/CoinSpriteResourceTest.java), [`GameEndOverlayTest`](src/test/java/com/comp2042/view/GameEndOverlayTest.java), [`GameplayBoardPaneTest`](src/test/java/com/comp2042/view/GameplayBoardPaneTest.java), [`GameplayInformationTest`](src/test/java/com/comp2042/view/GameplayInformationTest.java), [`HighScoreDialogTest`](src/test/java/com/comp2042/view/HighScoreDialogTest.java), [`HighScoreHudTest`](src/test/java/com/comp2042/view/HighScoreHudTest.java), [`HudLayoutCalculatorTest`](src/test/java/com/comp2042/view/HudLayoutCalculatorTest.java), [`HudViewTest`](src/test/java/com/comp2042/view/HudViewTest.java), [`LeaderboardViewTest`](src/test/java/com/comp2042/view/LeaderboardViewTest.java), [`PowerUpHudTest`](src/test/java/com/comp2042/view/PowerUpHudTest.java), [`ResponsiveGameplayLayoutTest`](src/test/java/com/comp2042/view/ResponsiveGameplayLayoutTest.java), [`SpriteCacheTest`](src/test/java/com/comp2042/view/SpriteCacheTest.java), [`TurnTrackerTest`](src/test/java/com/comp2042/view/TurnTrackerTest.java).

Test support types include `FakeAudioService` (records playback interactions), `FakeRandomSource` (controlled random values), `FxTestSupport` (JavaFX toolkit support), `SaveGameTestData` (snapshot fixtures), and `GameEndTestLeaderboard` (leaderboard fixture for outcome tests).

## 7. Modified Java Classes

All 13 original production classes were retained under more focused packages. The original locations were `src/main/java/com/comp2042/<Class>.java`; the links show their current paths. The table describes the substantive changes and why they were made.

| Original class (current source link) | Changes | Rationale |
|---|---|---|
| [`Main`](src/main/java/com/comp2042/app/Main.java) | Moved to app; initialises JavaFX window management, shared audio and persistence configuration. | Separates startup/lifecycle from gameplay and closes audio resources appropriately. |
| [`ViewManager`](src/main/java/com/comp2042/app/ViewManager.java) | Moved to app; manages menu/game stages, appearance and navigation integration. | Centralises stage management and reduces duplicated window logic. |
| [`MainMenuController`](src/main/java/com/comp2042/controller/MainMenuController.java) | Moved to controller; creates sessions and integrates modes, levels, difficulty, saved games, instructions, leaderboard and audio settings. | Keeps menu navigation and session setup separate from gameplay. |
| [`GameController`](src/main/java/com/comp2042/controller/GameController.java) | Moved to controller; delegates input, tick processing, lifecycle, power-ups, event publishing, saving and leaderboard submission. | Reduces monolithic control logic and enables focused testing and reliable cleanup. |
| [`GameView`](src/main/java/com/comp2042/view/GameView.java) | Moved to view; delegates rendering, sprite management, HUD, outcome overlays and gameplay guide layout. | Separates presentation from movement and scoring and improves responsive layout. |
| [`Game`](src/main/java/com/comp2042/model/Game.java) | Moved to model; centralises configuration, score, coin count, board capacity and mode-specific completion rules. | Corrects reset and win logic and supports Adventure/Endless without duplicated rules. |
| [`Snake`](src/main/java/com/comp2042/model/Snake.java) | Moved to model; uses GridPoint, Direction, Board and CollisionChecker; handles growth, wrap/collision and shield recovery. | Removes AWT coordinate coupling and corrects movement/collision behaviour. |
| [`Obstacle`](src/main/java/com/comp2042/model/Obstacle.java) | Moved to model; uses typed coordinates, injected RandomSource and bounded PlacementFinder; supports controlled board setup/restoration. | Prevents out-of-bounds, duplicate and unbounded placement. |
| [`Coin`](src/main/java/com/comp2042/model/powerup/Coin.java) | Moved to model.powerup; stores typed position and coin type; delegates points and effects to CoinType. | Centralises collectible behaviour and reduces duplicate subclass logic. |
| [`BlueCoin`](src/main/java/com/comp2042/model/powerup/BlueCoin.java) | Moved to model.powerup; uses CoinType.BLUE for the temporary Ghost/border-wrapping effect. | Makes effect metadata and duration consistent. |
| [`GoldCoin`](src/main/java/com/comp2042/model/powerup/GoldCoin.java) | Moved to model.powerup; uses CoinType.GOLD for higher-value scoring. | Preserves original scoring while avoiding duplicated score logic. |
| [`RainbowCoin`](src/main/java/com/comp2042/model/powerup/RainbowCoin.java) | Moved to model.powerup; uses CoinType.RAINBOW for timed speed enhancement. | Fixes spawn/effect handling and integrates timed lifecycle. |
| [`SilverCoin`](src/main/java/com/comp2042/model/powerup/SilverCoin.java) | Moved to model.powerup; uses CoinType.SILVER for additional obstacle generation. | Centralises the effect and routes placement through validated logic. |

## 8. Unexpected Problems

The following challenges and resolutions are evidenced by the Git history and implementation. They are not presented as unresolved issues unless indicated.

| Challenge | Resolution | Evidence / source locations |
|---|---|---|
| JavaFX tests require a graphical environment | CI config uses Xvfb and GTK dependencies with JDK 25; Maven manages JavaFX dependencies. | [CI workflow](.github/workflows/ci.yml), [pom.xml](pom.xml) |
| Random placement can exhaust free board cells | Bounded placement replaced unbounded retry loops and placement exhaustion is handled as a distinct outcome. | [`PlacementFinder`](src/main/java/com/comp2042/util/PlacementFinder.java), [`GameOutcome`](src/main/java/com/comp2042/model/GameOutcome.java), [`CoinFactory`](src/main/java/com/comp2042/model/powerup/CoinFactory.java), [`Obstacle`](src/main/java/com/comp2042/model/Obstacle.java) |
| Border wrapping can hide an obstacle collision | Regression test and corrected collision checks inspect the wrapped destination. | [`Snake`](src/main/java/com/comp2042/model/Snake.java), [`CollisionChecker`](src/main/java/com/comp2042/model/CollisionChecker.java), [`Board`](src/main/java/com/comp2042/model/Board.java) |
| Accidental B08 commits on main | The accidental commits were reverted (`ae88dee`) and the fix plus regression tests reapplied through the intended workflow (`141789d`). | [Revert](https://github.com/emilyern/COMP2042-Snake-Game/commit/ae88dee), [reapplied fix](https://github.com/emilyern/COMP2042-Snake-Game/commit/141789d) |
| Game lifecycle can leave animation running | Pause/finish/exit paths coordinate explicit state transitions and stop the gameplay loop. | [`GameStateMachine`](src/main/java/com/comp2042/model/GameStateMachine.java), [`PlaybackControl`](src/main/java/com/comp2042/controller/PlaybackControl.java), [`GameLoop`](src/main/java/com/comp2042/controller/GameLoop.java), [`GameController`](src/main/java/com/comp2042/controller/GameController.java) |
| Fullscreen scaling and HUD rendering regressions | Centralised layout calculations and cached sprites; regression tests cover responsive presentation. | [`HudLayoutCalculator`](src/main/java/com/comp2042/view/HudLayoutCalculator.java), [`SpriteCache`](src/main/java/com/comp2042/view/SpriteCache.java), [`FullscreenControl`](src/main/java/com/comp2042/controller/FullscreenControl.java), [`GameplayBoardPane`](src/main/java/com/comp2042/view/GameplayBoardPane.java) |
| Power-up interactions with pause, save and restore | Timed state is managed separately, captured in snapshots and restored with validation. | [`PowerUpManager`](src/main/java/com/comp2042/model/powerup/PowerUpManager.java), [`PowerUpLifecycle`](src/main/java/com/comp2042/controller/PowerUpLifecycle.java), [`PowerUpStateRestorer`](src/main/java/com/comp2042/model/powerup/PowerUpStateRestorer.java), [`PowerUpSaveState`](src/main/java/com/comp2042/model/save/PowerUpSaveState.java) |
| Save format changed after movement buffering | Versioned codec and backward-compatible migration preserve old saves while adding pending direction state. | [`SaveGameCodec`](src/main/java/com/comp2042/persistence/SaveGameCodec.java), [`SnakeSnapshot`](src/main/java/com/comp2042/model/save/SnakeSnapshot.java), [`DirectionInputBuffer`](src/main/java/com/comp2042/controller/DirectionInputBuffer.java) |
| Completed games could be resubmitted after restoring a save | Completed session identifiers are persisted and checked before loading/submission. | [`CompletedSessionStore`](src/main/java/com/comp2042/persistence/CompletedSessionStore.java), [`FileSaveGameRepository`](src/main/java/com/comp2042/persistence/FileSaveGameRepository.java), [`SaveGameService`](src/main/java/com/comp2042/model/save/SaveGameService.java) |
| High-level UML export initially contained detailed class members | PlantUML sources were simplified and exports regenerated for the coursework design document. | [UML sources](docs/uml/), [Design.pdf](Design.pdf) |

### Resources and acknowledgement

The original game was provided as the COMP2042 starting codebase. Dependencies are declared in `pom.xml`. Audio asset provenance is documented in [src/main/resources/audio/README.txt](src/main/resources/audio/README.txt).

**AI-use declaration:** I used ChatGPT to assist with development planning, refactoring and design suggestions, generation and revision of Java implementation code and automated tests, debugging, documentation (including Javadocs, UML and README content), and drafting the demonstration script and visual summary. ChatGPT also generated Python code used to synthesise the original audio resources in `tools/generate_audio.py` and assisted with coin sprite generation. I integrated the assisted material into the coursework project using IntelliJ and Git and recorded the gameplay demonstration. The AI-assisted contributions include code and written material, not only explanations.