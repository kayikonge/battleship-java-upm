# Architecture Overview

## Responsibilities

| Area | Main types | Responsibility |
|---|---|---|
| Entry point | `CITIM21_09.App` | Starts the application session. |
| Session/controller | `SesionControlador` | Coordinates login, logout, gameplay, score display and account deletion. |
| Player controller | `CJugador`, `ICJugador` | Looks up players, validates nicknames, applies roles and delegates persistence. |
| Domain model | `Jugador`, `JugadorHumano`, `Admin` | Represents a player and role-specific score views while implementing the ETSISI `IJugador` contract. |
| Game records | `Puntuacion`, `Movimientos` | Adapt score and movement records to the ETSISI game-library interfaces. |
| Console view | `MenuVista`, `Menu` | Renders menu options and validates numeric input. |
| Commands | `Command` and command implementations | Encapsulate menu actions (Command pattern). |
| Persistence | `IJugadorPersistencia`, `JugadorPersistencia` | Read and write player records and score history in local text files. |
| Console input | `ConsoleInput` | Shares a single `Scanner` across menu, session and game callbacks. |

## Main flow

1. `App.main` starts `SesionControlador`.
2. The public menu offers LDAP sign-in, the unavailable RSS placeholder and exit.
3. The ETSISI LDAP library displays its authentication dialog and returns an opaque identifier after successful authentication.
4. `CJugador` loads the matching account or asks the session to register a nickname.
5. The menu changes according to the authenticated role.
6. A match is delegated to the course-provided Battleship library. The local `Jugador` object supplies turn input and records scores/movements through the library interfaces.
7. Scores are written to `data/scores`; player records are written to `data/players.txt`.

## Design notes

- The `Command` interface separates menu actions from menu rendering.
- `ICJugador` and `IJugadorPersistencia` provide abstraction boundaries for player and storage operations.
- `Jugador` uses inheritance for the normal-player and administrator roles.
- `ConsoleInput` prevents multiple `Scanner` instances from competing for `System.in`.
- The supplied UML figures are retained in `images/`. They describe the original coursework design; this document explains the current cleaned source layout.

## Boundaries and limitations

- The Battleship rules/engine and LDAP authentication UI are provided by the ETSISI JARs.
- Persistence is file-based. No SQL database, Hibernate mapping or H2 database is implemented.
- RSS is not implemented and is labelled unavailable in the menu.
- Administrator identities must be explicitly allow-listed using `BATTLESHIP_ADMIN_IDS` or `battleship.adminIds`.
