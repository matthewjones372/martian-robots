# AGENTS.md

Martian Robots tech test in Kotlin. Spec: `docs/problem.md`. Read it fully before any work.

## Build

- Single-module Gradle (Kotlin DSL), wrapper committed, JDK 21 toolchain (downloaded by Gradle if missing), Kotlin 2.5.0.
- `./gradlew test` runs the tests.
- `./gradlew run --args="input.txt"` runs on a file; with no argument it runs `examples/sample.txt`.
- Output to stdout. Errors to stderr with a non-zero exit code.
- Tests: Kotest framework (`FunSpec`) on the JUnit Platform, with `kotest-assertions-core` and
  `kotest-assertions-arrow` (`shouldBeRight` / `shouldBeLeft`).
  - Tests should read like the rule they check. Name tests and contexts in plain sentences.
  - Use `withData` for tables, with a `nameFn` so each row reads well in the report.
  - Build domain values with the test fixtures in `domain/Fixtures.kt` (`robot(2, 1, N)`,
    `lostRobot(...)`, `scentedAt(x, y)`, `instructions("LRF")`). Add a fixture only when it improves reading.
  - Property tests (`kotest-property`) guard invariants across every grid shape. Generators live in
    `domain/Fixtures.kt`; build them with `Arb.bind` so failures shrink to the smallest case.
  - A property that passes on arrival must be shown to fail against a deliberately broken
    implementation before it is committed. Use `checkCoverage` when a property only bites under a condition.
- Production dependency: `arrow-core`, for `Either` and the `either {}` / `ensure` / `bind` DSL in
  `parsing`. The domain stays plain Kotlin.
- No other dependencies: no other Arrow modules, DI, logging framework, and no coroutines in our own
  code (Kotest uses them internally).

## Working method: strict TDD

- Red, green, refactor. Write one failing test, run it, and see it fail for the right reason. Write
  the minimum code to pass. Refactor with tests green.
- Never write production code without a failing test that demands it.
- One behaviour per cycle.
- Commit after each green and after each refactor, with small descriptive messages. The work is
  squashed into one commit before submission.
- Stop after each cycle group (below) and wait for review before continuing.

## Architecture

Base package `com.matthewjones.martianrobots`. Three packages; dependencies point inwards only
(`app` -> `parsing` -> `domain`).

- `domain`: pure. No I/O, no parsing, no strings. `Grid`, `Position`, `Orientation`, `RobotState`
  (including lost), `Scents`, `Instruction`. All immutable.
  - An instruction is a function `(RobotState, Grid, Scents) -> RobotState`.
  - Running a robot is a fold over its instructions.
  - Running a mission is a fold over robots that threads the scent set and yields one result per robot.
- `parsing`: text to domain and domain to text. Owns the instruction-letter to `Instruction` map. That map
  is the only place a new instruction type is registered.
- `app`: `main` only. Reads a file (the sample by default, `-` for stdin) and prints the result. The core
  entry point is `process(Sequence<String>): Either<ParseError, Sequence<String>>`, so transport is irrelevant.

## Decisions already made

- Grid is inclusive from (0,0) to the upper-right corner.
- Scent is per grid point, not per point and direction.
- A lost robot ignores remaining instructions. Model lost as an absorbing state, not an early exit.
- Invalid input fails fast with a clear message including the line number. Parsers return
  `Either<ParseError, T>`; `ParseError` is a small sealed type. No exceptions for control flow.
  Invalid cases:
  - coordinate negative or above 50
  - instruction string of 100 characters or more
  - unknown instruction letter
  - robot starting off the grid
  - missing instruction line
- Blank lines are skipped wherever they appear.
- A position line must be followed by an instruction line. If input ends, or the next line is another
  position line, the error is a missing instruction line on the first position line.

## Code style

- Small functions, meaningful names, idiomatic Kotlin: data classes, enums, sealed types, `when`.
- Functional style: pure functions, immutable values, expressions over statements, folds over loops.
  No mutable state (`var`, mutable collections) in domain or parsing.
- No comments unless they explain a non-obvious why. No KDoc on self-explanatory code.
- No speculative abstractions: no interfaces with one implementation beyond `Instruction`, no generics of our own,
  no configuration, no HTTP, no extra instruction types.
- If something feels like it needs more machinery, stop and ask.

## Order of work

Each item is a cycle group. Pause for review after each.

1. Orientation: turning left and right.
2. Forward movement inside the grid.
3. Falling off: robot becomes lost at its last position, scent recorded.
4. Scent: off-grid move from a scented point is ignored; in-grid moves from it still work; remaining
   instructions still execute.
5. Lost robot ignores further instructions.
6. Mission: several robots in sequence sharing scents, including the spec sample.
7. Parsing and formatting, including the invalid input cases.
8. End to end: sample input text in, sample output text out, through the app entry point.
9. README: build, run and test; decisions and assumptions; what I would do with more time.
