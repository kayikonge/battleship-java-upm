# Refactoring Changelog

## Clean portfolio-ready working copy

### Fixes and improvements

- Fixed menu validation: option numbers are now 1-based; `0`, non-numeric input and end-of-input are handled without an index exception.
- Replaced multiple `Scanner(System.in)` instances with a shared console scanner used by the menu, session and player callbacks.
- Added confirmation before a player deletes their account and score history.
- Moved runtime persistence out of `src/main/resources` into a configurable `data/` directory.
- Added UTF-8 file handling, directory creation, temporary-file writes and safe nickname-based score paths.
- Removed debug output and made persistence errors more actionable.
- Loaded the nickname blacklist as a classpath resource rather than relying on the IDE working directory.
- Added nickname validation and duplicate credential checks at the controller boundary.
- Added administrator allow-list configuration through `BATTLESHIP_ADMIN_IDS` / `battleship.adminIds`; untrusted stored ADMIN flags are normalized to normal-player roles.
- Marked RSS as unavailable instead of presenting a maintenance message as a completed feature.
- Corrected the movement clone field reference and made score game-ID assignment null-safe.
- Replaced the original data-mutating JUnit 3 tests with JUnit 5 tests that use temporary data directories.

### Repository cleanup

- Removed real/sample player records, score data, the nested duplicate ZIP, IDE settings and old test artifacts from the public project structure.
- Kept the three supplied UML images and wrote sanitized architecture, test and CV documentation.
- Added a Git ignore policy for runtime data, IDE files, build output and the course JAR binaries.

### Verification performed

- Main source tree compiled using JDK 21 with `--release 17 -Xlint:all` and both ETSISI libraries; no compiler warnings remained.
- A standalone regression harness checked invalid menu input, nickname validation, player/score persistence round-trip, player deletion and configured administrator role loading.
- The application main menu was launched and exited via piped console input.

### Not verified in this environment

- Maven/Surefire/JUnit execution (Maven was unavailable in the review environment).
- Live UPM LDAP authentication and a complete Battleship match (requires the external UPM service and interactive play).
- Redistribution permission for ETSISI JARs (therefore they are excluded from Git by `.gitignore`).
