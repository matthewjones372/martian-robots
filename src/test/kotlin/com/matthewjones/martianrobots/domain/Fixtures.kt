package com.matthewjones.martianrobots.domain

import com.matthewjones.martianrobots.parsing.instructionsByLetter
import io.kotest.matchers.Matcher
import io.kotest.matchers.MatcherResult
import io.kotest.matchers.should
import io.kotest.matchers.shouldNot
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map

fun robot(
    x: Int,
    y: Int,
    facing: Orientation,
) = RobotState(Position(x, y), facing)

fun lostRobot(
    x: Int,
    y: Int,
    facing: Orientation,
) = RobotState(Position(x, y), facing, lost = true)

fun scentedAt(
    x: Int,
    y: Int,
): Scents = Scents.empty().record(lostRobot(x, y, Orientation.N))

fun instructions(letters: String): List<Instruction> = letters.map(instructionsByLetter::getValue)

infix fun Scents.shouldHave(position: Position) = this should haveScentAt(position)

infix fun Scents.shouldNotHave(position: Position) = this shouldNot haveScentAt(position)

private fun haveScentAt(position: Position): Matcher<Scents> = matcher { scents ->
    MatcherResult(
        position in scents,
        { "expected a scent at ${position.x} ${position.y}" },
        { "expected no scent at ${position.x} ${position.y}" },
    )
}

fun beOn(grid: Grid): Matcher<RobotState> = matcher { robot ->
    MatcherResult(
        robot.position in grid,
        { "expected robot ${robot.label} to be on grid ${grid.maxX} ${grid.maxY}" },
        { "expected robot ${robot.label} to be off grid ${grid.maxX} ${grid.maxY}" },
    )
}

fun beLost(): Matcher<RobotState> = matcher { robot ->
    MatcherResult(
        robot.lost,
        { "expected robot ${robot.label} to be lost" },
        { "expected robot ${robot.label} not to be lost" },
    )
}

fun beLostAt(position: Position): Matcher<RobotState> = matcher { robot ->
    MatcherResult(
        robot.lost && robot.position == position,
        { "expected robot ${robot.label} to be lost at ${position.x} ${position.y}" },
        { "expected robot ${robot.label} not to be lost at ${position.x} ${position.y}" },
    )
}

private fun <T> matcher(test: (T) -> MatcherResult): Matcher<T> =
    object : Matcher<T> {
        override fun test(value: T) = test(value)
    }

val RobotState.label: String
    get() = "${position.x} ${position.y} $orientation" + if (lost) " LOST" else ""

data class Scenario(
    val grid: Grid,
    val start: RobotState,
    val letters: String,
    val scents: Scents,
) {
    override fun toString() =
        "grid ${grid.maxX} ${grid.maxY}, start ${start.label}, instructions '$letters', $scents"
}

val grids: Arb<Grid> = Arb.bind(Arb.int(0..50), Arb.int(0..50), ::Grid)

// Forward is weighted up so robots travel far enough to reach edges on large grids.
fun instructionLines(lengths: IntRange = 0..99): Arb<String> =
    Arb.list(Arb.element('L', 'R', 'F', 'F', 'F'), lengths).map { it.joinToString("") }

fun everyPointScented(grid: Grid): Scents =
    Scents((0..grid.maxX).flatMap { x -> (0..grid.maxY).map { y -> Position(x, y) } }.toSet())

// Coordinates are generated independently and clamped to the grid so Arb.bind can shrink every
// part.
val scenarios: Arb<Scenario> =
    Arb.bind(
        grids,
        Arb.int(0..50),
        Arb.int(0..50),
        Arb.enum<Orientation>(),
        instructionLines(),
        Arb.list(Arb.bind(Arb.int(0..50), Arb.int(0..50), ::Position), 0..20),
    ) { grid, startX, startY, facing, instructions, scented ->
        fun Position.clamped() = Position(x.coerceAtMost(grid.maxX), y.coerceAtMost(grid.maxY))
        Scenario(
            grid,
            robot(startX.coerceAtMost(grid.maxX), startY.coerceAtMost(grid.maxY), facing),
            instructions,
            Scents(scented.map { it.clamped() }.toSet()),
        )
    }
