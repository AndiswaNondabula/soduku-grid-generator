# Sudoku Generator

An Android coursework project in Java that generates complete **9 × 9 Sudoku solution grids** and explores concurrent batch processing. It combines randomized constraint propagation, duplicate filtering by rotation and reflection, and local text-file storage.

**Author:** Andiswa Nondabula  
**Context:** Practical 4 coursework  
**Status:** Academic prototype. The core generation and transformation classes passed a small Java smoke check; the Android app and full batch workflow have not been verified during portfolio preparation.

## What the project demonstrates

- **Algorithms:** chooses a cell with the fewest remaining candidates, assigns a random candidate and propagates constraints to its peers.
- **Java concurrency:** uses four generator threads, four duplicate-checking threads and one saver thread, connected by bounded blocking queues.
- **Duplicate detection:** computes a canonical representation across eight rotations and reflections.
- **Android UI:** displays a generated grid and updates batch progress on the main thread.
- **File handling:** writes accepted boards as formatted text files in the app's private storage.

## Features

- Generate and display a completed Sudoku grid with **Generate Sudoku** or the volume-up key.
- Count cells with row, column or 3 × 3-block conflicts.
- Start a batch with a target of **10,000 boards** using **Run Task 2**.
- Filter out rotation/reflection-equivalent boards during the current process.
- Display a progress count, percentage and progress bar.
- Save numbered text files in `files/SudokuBoards/` inside the app's private storage.

The current output consists of fully filled solution grids. Interactive play, clue removal, puzzle difficulty and checking whether a partially filled puzzle has exactly one solution are future improvements.

## How generation works

Each empty cell starts with candidates 1–9. The generator chooses a cell with the fewest candidates, breaking ties randomly, then chooses a random candidate for that cell. It removes that value from other cells in the same row, column and 3 × 3 block. If an empty cell loses every candidate, generation restarts with an empty grid. This is constraint propagation with whole-grid restarts.

For batch generation, the pipeline has three stages:

| Stage | Implementation | Responsibility |
| --- | --- | --- |
| Generate | Four `GeneratorThread` workers | Produce completed grids and put their 81-character representations into a queue. |
| Compare | Four `CheckerThread` workers | Find a canonical representation and admit previously unseen keys to a shared concurrent set. |
| Save | One `SaverThread` worker | Write accepted boards to app-private text files. |

The two `ArrayBlockingQueue` instances each hold up to 500 boards. Duplicate comparison considers the original board, its three rotations, a reflection and the reflection's three rotations. It does not normalize digit relabelling or row/column permutations, and it does not count solutions to a puzzle.

## Technology and build configuration

| Component | Configured value |
| --- | --- |
| App language | Java, source and target compatibility 11 |
| User interface | Android XML layouts and programmatically populated `GridLayout` |
| Android Gradle plugin | 8.13.2 |
| Gradle wrapper | 8.13 |
| Compile / target SDK | 36 / 36 |
| Declared minimum SDK | 24 |
| Libraries | AndroidX AppCompat, Activity, ConstraintLayout and Material Components |
| Application ID | `com.example.sudokugenerator` |

Use Android Studio with support for Android Gradle plugin 8.13.2, Android SDK Platform 36 and a compatible Gradle JDK. JDK 17 is the minimum for AGP 8.13; the Java 11 setting above controls source compatibility. See the official [AGP 8.13 compatibility table](https://developer.android.com/build/releases/agp-8-13-0-release-notes) and [Android build JDK guide](https://developer.android.com/build/jdks).

## Open and run

1. Clone or download this repository.
2. In Android Studio, choose **Open** and select the repository folder containing `settings.gradle.kts`.
3. Install Android SDK Platform 36 if Android Studio requests it. Configure the Gradle JDK and allow Gradle sync to download dependencies.
4. Choose an emulator or connected Android device, select the `app` run configuration and click **Run**. An API 36 emulator is a suitable first validation target.
5. Tap **Generate Sudoku** to display a completed grid. Volume up also generates another grid.
6. Tap **Run Task 2** to start batch generation and watch the progress display.

For a clean completed batch, output filenames run from `0.txt` to `9999.txt`. Files are saved in `context.getFilesDir()/SudokuBoards/`, rather than the device's Downloads folder. Use Android Studio's device file tools to inspect that private app directory on a suitable debug device or emulator. The app has no export button.

Once the SDK, JDK and dependencies are available, a debug build can also be requested from the repository root:

**Windows PowerShell**

```powershell
.\gradlew.bat assembleDebug
```

**macOS / Linux**

```bash
bash ./gradlew assembleDebug
```

These build commands are provided as setup instructions; a full Android build was not run during portfolio preparation.

## Source guide

The Java classes are in [`app/src/main/java/com/example/sudokugenerator/`](app/src/main/java/com/example/sudokugenerator/).

| File | Purpose |
| --- | --- |
| `MainActivity.java` | Grid display, button actions, volume-key shortcut and progress polling. |
| `SudokuGrid.java` | Grid data and row, column and block conflict checks. |
| `SudokuGenerator.java` | Randomized generation and constraint propagation. |
| `SudokuBatchGenerator.java` | Queue coordination, duplicate set and batch counter. |
| `GeneratorThread.java`, `CheckerThread.java`, `SaverThread.java` | Worker loops for the three batch stages. |
| `BoardTransformer.java` | Rotation, reflection and canonical board representation. |
| `BoardSaver.java` | Formatted text-file output. |

The main screen layout is [`activity_main.xml`](app/src/main/res/layout/activity_main.xml).

## Validation and current limitations

A Java 21 smoke check compiled the three platform-independent classes and generated 10 completed boards. It checked row, column and 3 × 3-block validity across 80 original/rotated/reflected variants, canonical-form consistency and inverse transformations. This is a small sample, not an exhaustive correctness or performance result.

The Android build, device UI, nine-thread pipeline and 10,000-file batch remain unverified. The included Android Studio example tests do not cover those behaviours.

The main follow-up work is to make file-write counting accurate, reset state for later batches, stop workers cleanly and move single-grid generation off the UI thread. See [Project status](docs/PROJECT_STATUS.md) for the exact limitations and validation scope.

## Portfolio preparation

The original application source and build configuration have been preserved. This repository adds documentation and excludes generated builds, IDE state, machine-specific settings and compiled app packages.
