# Project status

This document describes the submitted Practical 4 implementation and the checks performed while preparing it for a public portfolio.

## Implemented scope

The app generates complete Sudoku solution grids, displays an individual grid and provides a concurrent batch workflow. Batch workers filter duplicates under rotation and reflection and write text files in private app storage. There is no puzzle-playing interface, clue-removal step, difficulty rating or unique-solution puzzle checker.

## Validation performed

- Compiled the original `SudokuGrid`, `SudokuGenerator` and `BoardTransformer` classes with the available Java 21 compiler.
- Generated 10 completed boards in a temporary harness outside the application source.
- Independently checked every row, column and 3 × 3 block in the 80 original/rotated/reflected board variants.
- Checked canonical-form consistency for all 80 variants and 20 inverse-transform cases.
- All checks passed. The checked Java source files were unchanged.

The harness was used only for this bounded preparation check; it is not part of the repository's automated tests. No Android classes were replaced with stubs.

## Not yet verified

- Gradle dependency resolution and a complete Android build.
- Behaviour on a device or emulator, including different Android versions.
- End-to-end batch execution, successful writing of 10,000 files or worker shutdown.
- Performance, long-running stability, activity recreation and interrupted runs.

The existing `ExampleUnitTest` and `ExampleInstrumentedTest` are Android Studio examples for arithmetic and application identity. They do not test the generator, duplicate handling, concurrency or storage.

## Known limitations and proposed improvements

| Area | Current behaviour | Improvement |
| --- | --- | --- |
| Single-grid responsiveness | Generation runs on the main UI thread and restarts without an attempt limit. | Run it off the UI thread and add cancellation or an attempt budget. |
| Progress accuracy | The counter increments before a file write completes. An I/O error throws a runtime exception and has no recoverable UI state. | Count confirmed successful writes and report failures to the user. |
| Starting another batch | The counter and duplicate set are static and are not reset. After reaching the target, another tap does not create a fresh batch in the same process. | Give each batch its own state and explicit start/stop lifecycle. |
| Process restart | Existing files remain, but the counter starts again at zero. Later runs can overwrite earlier files. | Use separate batch folders or rebuild the file index before resuming. |
| Worker shutdown | There is no explicit cancellation, thread joining or queue draining. Workers blocked on queue insertion can remain blocked after the target is reached. | Coordinate completion and cancellation across every pipeline stage. |
| Activity lifecycle | Progress callbacks and worker ownership are not managed across activity recreation or shutdown. | Add lifecycle-aware ownership and cleanup. |
| Duplicate scope | Eight rotations/reflections are normalized. Digit relabelling, row/band and column/stack permutations are not. | Extend equivalence handling only if the intended output requires it. |
| UI terminology | The label “Invalid boxes” counts individual cells with a row, column or block conflict. | Rename it to describe the count accurately. |
| Export | Saved files are in app-private storage with no share/export action. | Add an explicit export option if users need to access the files. |

## Packaging changes

Added the README and this status document, and expanded the root `.gitignore`. Preserved the submitted Java, XML and Gradle configuration. Removed local build output, IDE metadata and machine-specific files from the upload package. No licence has been assigned as part of packaging.

The supplied screenshot shows Android Studio's About window, so it is not presented as a screenshot of the app.
