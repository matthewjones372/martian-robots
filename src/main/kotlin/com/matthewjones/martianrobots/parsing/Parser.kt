package com.matthewjones.martianrobots.parsing

import arrow.core.Either
import arrow.core.raise.Raise
import arrow.core.raise.either
import arrow.core.raise.ensure
import com.matthewjones.martianrobots.domain.Forward
import com.matthewjones.martianrobots.domain.Grid
import com.matthewjones.martianrobots.domain.Instruction
import com.matthewjones.martianrobots.domain.Left
import com.matthewjones.martianrobots.domain.Mission
import com.matthewjones.martianrobots.domain.Orientation
import com.matthewjones.martianrobots.domain.Position
import com.matthewjones.martianrobots.domain.Right
import com.matthewjones.martianrobots.domain.Robot
import com.matthewjones.martianrobots.domain.RobotState

internal const val MAX_COORDINATE = 50
internal const val INSTRUCTION_LIMIT = 100

val instructionsByLetter: Map<Char, Instruction> =
    mapOf(
        'L' to Left,
        'R' to Right,
        'F' to Forward,
    )

private data class Line(val number: Int, val text: String)

fun parseMission(lines: Sequence<String>): Either<ParseError, Mission> = either {
    val content =
        lines
            .mapIndexed { index, text -> Line(index + 1, text.trim()) }
            .filter { it.text.isNotEmpty() }
            .toList()
    val grid = parseGrid(content.firstOrNull() ?: raise(ParseError.MissingGrid))
    val robots =
        content.drop(1).chunked(2).map { pair ->
            val position = pair.first()
            val start = parseStart(position, grid)
            val instructions =
                pair.getOrNull(1)?.takeUnless { it.positionFields() != null }
                    ?: raise(ParseError.MissingInstructions(position.number))
            Robot(start, parseInstructions(instructions))
        }
    Mission(grid, robots)
}

private fun Raise<ParseError>.parseGrid(line: Line): Grid {
    val fields = line.text.fields()
    val numbers = fields.mapNotNull(String::toIntOrNull)
    ensure(fields.size == 2 && numbers.size == 2) {
        ParseError.MalformedGrid(line.number, line.text)
    }
    val [x, y] = numbers.map { inRange(it, line) }
    return Grid(x, y)
}

private fun Raise<ParseError>.inRange(value: Int, line: Line): Int {
    ensure(value in 0..MAX_COORDINATE) { ParseError.CoordinateOutOfRange(line.number, value) }
    return value
}

private fun Raise<ParseError>.parseStart(line: Line, grid: Grid): RobotState {
    val [x, y, orientation] =
        line.positionFields() ?: raise(ParseError.MalformedPosition(line.number, line.text))
    val start = Position(inRange(x, line), inRange(y, line))
    ensure(start in grid) { ParseError.StartOffGrid(line.number, start) }
    return RobotState(start, orientation)
}

private fun Raise<ParseError>.parseInstructions(line: Line): List<Instruction> {
    ensure(line.text.length < INSTRUCTION_LIMIT) {
        ParseError.InstructionsTooLong(line.number, line.text.length)
    }
    return line.text.map { letter ->
        instructionsByLetter[letter] ?: raise(ParseError.UnknownInstruction(line.number, letter))
    }
}

private val whitespace = Regex("\\s+")

private fun String.fields(): List<String> = split(whitespace)

private fun Line.positionFields(): Triple<Int, Int, Orientation>? {
    val fields = text.fields()
    if (fields.size != 3) return null
    val x = fields[0].toIntOrNull() ?: return null
    val y = fields[1].toIntOrNull() ?: return null
    val orientation = Orientation.entries.find { it.name == fields[2] } ?: return null
    return Triple(x, y, orientation)
}

fun format(robot: RobotState): String {
    val placement = "${robot.position.x} ${robot.position.y} ${robot.orientation.name}"
    return if (robot.lost) "$placement LOST" else placement
}
