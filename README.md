# Battleship – Java Game Management System

A Java console application developed as a team coursework project for **Fundamentos de Ingeniería del Software** at Universidad Politécnica de Madrid (UPM), ETSISI.

The project provides the application layer around the ETSISI Battleship game library: LDAP-based sign-in, player registration, role-aware menus, score tracking, local persistence and account management.

> **Scope note:** the Battleship game engine and LDAP dialog are provided by course libraries. This repository contains the surrounding application, domain model, controllers, console UI and file-persistence code. It does not claim to implement the Battleship engine or a database-backed persistence layer.

## Features

- Sign in through the course-provided UPM/ETSISI LDAP dialog.
- Register a game nickname after successful LDAP authentication.
- Validate nicknames (3–10 alphanumeric characters), check the bundled blacklist and prevent duplicates.
- Distinguish normal players and administrators.
- Start a Battleship match through the supplied game library.
- Track and display a player's top scores; administrators can inspect player scores.
- Persist player records and scores in local text files.
- Confirm account deletion before removing a player and their score history.
- Share a single console input reader across the menu, session and game callbacks.

## Architecture

The original coursework separates responsibilities into four main areas:

- **Model:** `Jugador`, `JugadorHumano`, `Admin`, `Puntuacion` and `Movimientos`.
- **Controller:** `SesionControlador` coordinates the application session; `CJugador` manages player records and nickname validation.
- **View / Command:** `MenuVista` renders the CLI and the `Command` implementations represent menu actions.
- **Persistence:** `IJugadorPersistencia` abstracts storage and `JugadorPersistencia` reads/writes local files.

The command interface is a lightweight application of the **Command pattern**. The design diagrams supplied with the coursework are included under [`docs/images`](docs/images/).

![Class diagram](docs/images/class-diagram.jpg)

![Component diagram](docs/images/component-diagram.jpg)

![Deployment diagram](docs/images/deployment-diagram.jpg)

## Technology

- Java 17+
- Maven
- JUnit 5
- UPM/ETSISI course libraries: Battleship 1.11 and Externals 5.1
- Java NIO file operations for local persistence

## Requirements and local libraries

The two ETSISI libraries are **not Maven Central dependencies**. They were supplied with the coursework and are required to compile and run the complete application.

Place the course-provided files at these paths:

```text
libs/
├── Battleship-1.11.jar
└── externals-5.1.jar
```

The review ZIP includes the JARs from the uploaded source archive to make local IntelliJ testing easier. They are listed in `.gitignore`; they will not be added by `git add .`. Do not publish or redistribute them unless the course/rights holder permits it. See [`libs/README.md`](libs/README.md).

## Open and run in IntelliJ IDEA

1. Extract the ZIP and open the project root (the folder containing `pom.xml`).
2. Select JDK 17 or newer under **File → Project Structure → Project SDK**.
3. Wait for IntelliJ to import Maven dependencies.
4. Check that the two course JARs are present under `libs/` and are visible as Maven system dependencies.
5. Run `CITIM21_09.App` from `src/main/java`.

The application opens the course-provided LDAP sign-in dialog. A successful LDAP login is required before the application can create or load a player account. LDAP authentication cannot be fully verified offline.

## Configure administrator access

New accounts are normal players by default. To grant administrator access, configure the LDAP-derived credential identifier in the environment variable `BATTLESHIP_ADMIN_IDS` (comma-separated for multiple administrators) or the JVM property `battleship.adminIds`.

The course library returns an obfuscated identifier using `utilidades.Cifrado.cifrar`. You can calculate the same identifier locally with JShell (do not publish the resulting identifier):

```text
jshell --class-path libs/externals-5.1.jar
import utilidades.Cifrado;
System.out.println(Cifrado.cifrar("YOUR_UPM_LOGIN"));
```

PowerShell example for the current terminal:

```powershell
$env:BATTLESHIP_ADMIN_IDS = "<your-local-obfuscated-id>"
```

Keep this setting local. Never commit real LDAP identifiers, passwords or runtime data. An administrator role loaded from the local data file is accepted only when its identifier is also present in the configured allow-list.

## Data storage

Runtime data is written to the `data/` directory, not to `src/main/resources`:

```text
data/
├── players.txt
└── scores/
    └── <nickname>.txt
```

You can change the location with the JVM property `-Dbattleship.dataDir=/path/to/data`. The entire `data/` directory is ignored by Git because it can contain LDAP-derived identifiers and player scores.

This is **file-based persistence**, not SQL, Hibernate or H2. The RSS menu entry is retained for compatibility with the coursework menu, but RSS is not implemented in the supplied version and is clearly labelled as unavailable.

## Build and tests

From the project root, after placing the two course JARs in `libs/`:

```bash
mvn clean test
```

The tests cover menu input validation, nickname rules, player registration, persistence round-trips, administrator allow-listing and deletion of score files. They use temporary directories and do not touch real player data.

## Repository hygiene and privacy

- Runtime `data/`, IDE metadata, compiled classes and logs are ignored.
- Original sample user records and score files containing personal or account-related data were deliberately not copied into this clean project.
- The original coursework PDFs containing individual names/attributions are not included. Only the project diagrams without personal identifiers are included; add team attribution and course documents only after checking team consent and publication rules.
- Verify the redistribution terms for the ETSISI JARs before publishing them.

## Known limitations

- LDAP requires the UPM/ETSISI service and its course library; an offline run cannot complete authentication.
- RSS is not implemented.
- Persistence uses local text files rather than a database.
- The game logic is supplied by the Battleship course library.

## Academic context

Team coursework project, UPM ETSISI. Update the team attribution section only with the names/roles that all teammates have agreed to publish.
