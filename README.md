# Martian Robots

Kotlin solution to the Martian Robots problem ([spec](docs/problem.md)).
For how it works, read the [walkthrough](docs/walkthrough.md).

## Requirements

Any JDK 17 or newer to start Gradle. The build uses JDK 21, which Gradle downloads on first run if
you don't have it. Running the installed binary directly (below) needs Java 21 or newer.

## Test

```bash
./gradlew test
```

## Run

```bash
./gradlew -q run
```

With no argument it runs [examples/sample.txt](examples/sample.txt), so run it from the project folder.
Pass any other input file:

```bash
./gradlew -q run --args="examples/single-point.txt"
```

Output for the sample:

```
1 1 E
3 3 N LOST
2 3 S
```

Invalid input prints one error naming the line to stderr and exits with 1:

```
Line 6: unknown instruction 'X'
```

When the run fails, Gradle adds its own "Build failed" text after that line. To run without Gradle:

```bash
./gradlew installDist
build/install/martian-robots/bin/martian-robots examples/sample.txt
```

To read from stdin, pass `-`:

```bash
build/install/martian-robots/bin/martian-robots - < examples/sample.txt
```

More inputs are in [examples](examples/README.md).

## Decisions and assumptions

- The grid is inclusive, from `0 0` to the upper-right corner.
- A lost robot leaves a scent on its last grid point. A scent covers the whole
  point, whichever way a later robot faces.
- A lost robot ignores its remaining instructions.
- Coordinates must be 0 to 50, and instruction lines fewer than 100 letters. Orientations and
  instructions are upper case only.
- Blank lines are skipped. A position line followed by another position line is a missing instruction
  line.
- Invalid input stops at the first error.
- Arrow is used only for `Either`, so errors are values rather than exceptions.

## AI use

I used Claude Code as a pair. [AGENTS.md](AGENTS.md) is the working agreement I gave it: strict TDD,
the architecture, and the decisions above. I've reviewed every line and can explain it.

## What I would do with more time

- Stream output robot by robot. Today the parser reads all input before the first robot runs.
- Report every input error in one pass.
- Add CI to run the tests on each push.
