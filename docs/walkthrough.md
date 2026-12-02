# Walkthrough

![The sample mission on a 5 by 3 grid](sample-mission.svg)

To watch it move one instruction at a time, open [simulator.html](simulator.html) in a browser. It's a
JavaScript illustration of the same rules, not part of the solution.

Robot 1 loops a square and ends where it started. Robot 2 walks off the north edge at `3 3`, is lost,
and leaves a scent there. Robot 3 later tries to go north from `3 3`; the scent means that move is
ignored, so it carries on and ends at `2 3 S`.

## The code

Three packages, dependencies pointing inwards: `domain` (pure, no I/O or strings), `parsing` (text to
domain and back), `app` (`main`).

Everything in the domain is an immutable value. An instruction is a plain function:

```kotlin
typealias Instruction = (RobotState, Grid, Scents) -> RobotState
```

Running a robot is a fold over its instructions. Lost is an absorbing state rather than an early exit:

```kotlin
instructions.fold(this) { robot, instruction -> if (robot.lost) robot else instruction(robot, grid, scents) }
```

Running a mission is a fold over robots that passes the scents from one robot to the next.

**Adding an instruction** is one value in the domain and one entry in `instructionsByLetter`.

Parsing returns `Either<ParseError, Mission>`, so errors are values the compiler makes callers handle.
I use Arrow only for `Either`: Kotlin's `Result` fixes the error type to `Throwable`. `main` is a thin
adapter over `process`, so another transport would only need a new adapter.

## Tests

Built test-first, one behaviour at a time. Example tests cover the edges, lost robots and scents.
Property tests check random grids of every shape from `0 0` to `50 50`: a robot always ends on the grid, a lost
robot ignores the rest, a scent stops a repeat fall, and the parser never throws.
