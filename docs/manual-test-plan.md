# Manual Test Plan

Run these checks in IntelliJ IDEA after adding the two course JARs to `libs/` and setting JDK 17+.

## A. Startup and menu validation

1. Run `CITIM21_09.App`.
2. Enter `0` at the main menu. Expected: an out-of-range message; the application must not crash.
3. Enter text such as `abc`. Expected: an invalid-input message; the menu remains active.
4. Enter the `Exit` option. Expected: the application exits cleanly.

## B. LDAP and nickname registration

1. Start the application and select LDAP.
2. Authenticate with an authorized UPM account using the course-provided dialog.
3. On first login, enter a nickname with 3–10 letters/digits (for example `pilot01`).
4. Try a short name, a name containing punctuation, a blacklisted name such as `admin`, and an existing nickname. Expected: each invalid name is rejected and the program asks again.
5. Log out and authenticate again with the same LDAP account. Expected: the existing nickname is loaded without registering a duplicate.

LDAP tests require access to the actual UPM/ETSISI authentication service and cannot be simulated by the offline regression checks.

## C. Gameplay and score tracking

1. Sign in as a normal player.
2. Select the play option and choose a difficulty accepted by the course game library (EASY/NORMAL/HARD as supported by that library; the original UI prompts in Spanish).
3. Complete a match using valid row/column coordinates from 0 to 9.
4. Return to the application menu and open the score option. Expected: the latest score appears in the player's score history/top 10.
5. Exit normally and inspect the local `data/` directory. Expected: `players.txt` and a score file exist. Do not commit these files.

## D. Account deletion confirmation

1. Sign in as a normal player with at least one saved score.
2. Select account deletion and answer `no`. Expected: the account remains registered and the session remains active.
3. Repeat and answer `si`. Expected: the session ends, the player record is removed and the player's score file is deleted.

## E. Administrator access

1. Configure the administrator's LDAP-derived identifier locally using `BATTLESHIP_ADMIN_IDS`.
2. Start the application and authenticate with that UPM account.
3. Expected: the administrator role is applied and the score view can inspect other players' scores.
4. Remove the environment setting and restart. Expected: the stored administrator role is not trusted without the allow-list and is normalized to a normal player.

## F. Regression scope already checked in the review environment

- Main sources compile with JDK 21 using `javac --release 17 -Xlint:all` and both course JARs.
- Menu option `0` and non-numeric input are rejected without crashing.
- File persistence round-trip for a player and scores was exercised with a temporary directory.
- Player deletion removed the corresponding score file.
- Administrator creation/reload was exercised with an allow-listed test identifier.

Full LDAP login and a full game were not tested in the review environment because they require the UPM service and interactive gameplay. Maven/JUnit execution must be performed locally because Maven was not available in the review environment.
