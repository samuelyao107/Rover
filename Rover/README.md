# Mars Rover

A command-line program that moves rovers on a rectangular plateau, following the instructions of a text file.

```bash
java -jar rover.jar input.txt
```

```text
1 3 N
5 1 E
```

---

## Table of contents

- [Requirements](#requirements)
- [Quick start](#quick-start)
- [Input file](#input-file)
- [Business rules](#business-rules)
- [Errors and exit codes](#errors-and-exit-codes)
- [Architecture](#architecture)
- [How to extend](#how-to-extend)
- [Tests](#tests)

---

## Requirements

- **Java 17** or later (records and switch expressions are used)
- Linux or macOS for `run-tests.sh` (Bash)
- No external library at runtime. JUnit 5 is only needed for the tests and is downloaded automatically.

## Quick start

From the project folder:

```bash
# 1. Compile every Java file of src/ (sub-folders included)
javac --release 17 -d bin $(find src -name "*.java")

# 2. Build the executable jar (App is the entry point)
jar cfe rover.jar App -C bin .

# 3. Run
java -jar rover.jar input.txt
```

Or build and test everything at once:

```bash
./run-tests.sh
```

## Input file

```text
5 5            ← plateau: maxX maxY (the bottom-left corner is 0 0)
1 2 N          ← rover 1: x y orientation
LMLMLMLMM      ← rover 1: instructions
3 3 E          ← rover 2: x y orientation
MMRMMRMRRM     ← rover 2: instructions
```

| Value | Meaning |
|---|---|
| `N` `E` `S` `W` | orientation: north, east, south, west |
| `L` | turn 90° left, without moving |
| `R` | turn 90° right, without moving |
| `M` | move forward one cell, without turning |

**Output:** the final position of each rover, one per line, in the order of the file.

**Tolerated:** extra spaces, Windows line endings (`\r\n`), blank lines at the end of the file, UTF-8 byte order mark.

## Business rules

1. **All rovers land first**, in the order of the file, then they move **one after the other**: a rover executes all its commands before the next one starts.
2. **A rover cannot leave the plateau.** The plateau goes from `(0, 0)` to `(maxX, maxY)`, both included.
3. **Two rovers can never be on the same cell**, neither when landing nor when moving. A rover is blocked by another one even if that one has not moved yet.
4. **At the first error, the mission stops.** No position is printed (no partial result), the error is printed on the error output, and the exit code is `1`.

## Errors and exit codes

| Situation | Output | Exit code |
|---|---|---|
| Success | final positions on the standard output | `0` |
| Wrong number of arguments | `Usage: java -jar rover.jar <input.txt>` | `1` |
| File not found | `Mission failed: The file 'absent.txt' was not found.` | `1` |
| Unsupported format | `Mission failed: Unsupported file format: '.json' (expected: .txt).` | `1` |
| Invalid format | `Mission failed: Line 2: unknown orientation 'X' (expected: N, E, S, W).` | `1` |
| Unknown command | `Mission failed: Rover 2: unknown command 'X' (expected: L, R, M).` | `1` |
| Rover leaving the plateau | `Mission failed: Rover 2 cannot go to (0,-1): it is outside the plateau.` | `1` |
| Collision | `Mission failed: Rover 4 cannot go to (2,3): Rover 3 is already there.` | `1` |

Format errors give the **line number**; movement errors give the **name of the rover**.

## Architecture

### How a mission runs

```mermaid
flowchart LR
    A[App] --> F[MissionRunnerFactory]
    F --> P[ParserFactory<br/>→ InstructionParser]
    F --> S[SurfaceFactory<br/>→ Plateau + rules]
    F --> R[RoverFactory<br/>→ Rovers + Commands]
    F --> M[MissionRunner]
    A -->|run| M
    M -->|addInformation| Rep[MissionReporter]
    A -->|report| Rep
```

1. `App` asks `MissionRunnerFactory` for a runner.
2. The factory **reads** the file (the parser only returns data), **creates** the plateau and attaches its movement rules, **creates** the rovers and lands them, then returns a `MissionRunner` ready to start.
3. `App` calls `run()`: each rover executes its commands; every command is logged in the `MissionReporter`.
4. `App` calls `report()`: the reporter prints the final status.

### Project structure

```text
src/
├── App.java                        entry point: run the mission, then report
├── domain/                         business rules, readable by non-developers
│   ├── Position.java               a cell of the surface (record)
│   ├── Orientation.java            N, E, S, W and how to turn
│   ├── vehicle/
│   │   ├── Vehicle.java            abstract: turn left, turn right, move forward
│   │   └── Rover.java              a vehicle with its list of commands
│   ├── surface/
│   │   ├── Surface.java            abstract: the ground, its rules and its vehicles
│   │   └── Plateau.java            rectangular surface
│   ├── movement/
│   │   ├── MovementVerifier.java   interface: a movement rule
│   │   ├── BoundaryVerifier.java   cannot leave the surface
│   │   └── CollisionVerifier.java  cannot go on an occupied cell
│   └── command/
│       ├── Command.java            interface: an order given to a vehicle
│       ├── TurnLeftCommand.java
│       ├── TurnRightCommand.java
│       └── MoveForwardCommand.java
├── parser/
│   ├── InstructionParser.java      interface: reads a source
│   ├── TextInstructionParser.java  reads the text format of the kata
│   ├── MissionData.java            raw data read (record)
│   └── RoverData.java              raw data of one rover (record)
├── factory/
│   ├── ParserFactory.java          chooses the parser from the file extension
│   ├── SurfaceFactory.java         creates the plateau, then attaches its rules
│   ├── CommandFactory.java         letter → command (the only switch on letters)
│   ├── RoverFactory.java           data → rover, landed on the surface
│   └── MissionRunnerFactory.java   builds everything, returns a ready runner
├── mission/
│   ├── Mission.java                the rovers of the mission (record)
│   ├── MissionRunner.java          interface: run()
│   └── SequentialMissionRunner.java
├── report/
│   ├── MissionReporter.java        interface: collects information, reports the status
│   └── ConsoleMissionReporter.java
└── exception/
    ├── MissionException.java       parent of every business error
    ├── InvalidInputException.java
    ├── InvalidSurfaceException.java
    ├── UnknownCommandException.java
    ├── OutOfSurfaceException.java
    └── CollisionException.java
```

### Design choices

| Choice | Why |
|---|---|
| **Command pattern** (`Command` + one class per command) | No `if`/`switch` in the domain: each command knows what it does. |
| **Factories** | All object creation is in one place. The only `switch` statements of the project are there. |
| **The parser only reads** | It returns plain data (`MissionData`). It creates no plateau, no rover, no command. |
| **Movement rules** (`MovementVerifier`) attached to the surface | New rules (obstacles, forbidden zones) are new classes; `Vehicle` and `Surface` stay unchanged. |
| **`Vehicle` and `Surface` are abstract** | Another vehicle (a drone) or another shape of ground can be added without touching the existing code. |
| **`MissionReporter` interface** | The mission does not know where results go (console today, a file or an API tomorrow). |
| **Business exceptions** (`MissionException`) | Clear messages for the user; real bugs are not hidden behind a generic `catch`. |

### SOLID

- **S**: each class has one reason to change (format → parser, letters → `CommandFactory`, display → reporter…).
- **O**: the domain is extended by adding classes (commands, rules, parsers, vehicles); only factories are modified.
- **L**: tests replace `Plateau` and `ConsoleMissionReporter` with test doubles, and everything still works.
- **I**: small interfaces (`MovementVerifier`, `MissionRunner`, `InstructionParser`: one method each).
- **D**: `App` and the runner only depend on interfaces (`MissionRunner`, `MissionReporter`).

## How to extend

| To add… | Create | Then modify |
|---|---|---|
| a command (e.g. `B`: move backward) | `MoveBackwardCommand` + `moveBackward()` in `Vehicle` | one `case` in `CommandFactory` |
| a movement rule (e.g. obstacles) | a class implementing `MovementVerifier` | one line in `SurfaceFactory` |
| an input format (e.g. JSON) | a class implementing `InstructionParser` | one `case` in `ParserFactory` |
| a vehicle type (e.g. a drone) | a class extending `Vehicle` | its factory |
| an output (e.g. a file) | a class implementing `MissionReporter` | `App` |

## Tests

**156 tests** with JUnit 5, in three levels:

| Level | Folder | Tests | What is real |
|---|---|---|---|
| Unit | `test/unit` | 127 | one class at a time; surfaces and reporters are replaced by test doubles |
| Integration | `test/integration` | 15 | real files, real factories, real domain, real reporter |
| End-to-end | `test/e2e` | 14 | the real `rover.jar`, launched in a separate process |

```bash
./run-tests.sh                             # builds rover.jar and runs all tests
./run-tests.sh --include-tag unit          # only one level: unit | integration | e2e
```

The end-to-end tests check exactly what the user sees: the standard output, the error output and the exit code.