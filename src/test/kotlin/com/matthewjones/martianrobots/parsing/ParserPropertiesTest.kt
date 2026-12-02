package com.matthewjones.martianrobots.parsing

import com.matthewjones.martianrobots.domain.Grid
import com.matthewjones.martianrobots.domain.Mission
import com.matthewjones.martianrobots.domain.Orientation
import com.matthewjones.martianrobots.domain.Robot
import com.matthewjones.martianrobots.domain.grids
import com.matthewjones.martianrobots.domain.instructionLines
import com.matthewjones.martianrobots.domain.instructions
import com.matthewjones.martianrobots.domain.robot
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.core.spec.style.FunSpec
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll

class ParserPropertiesTest :
    FunSpec({
        test("parsing never throws, whatever the input") {
            checkAll(junkInput) { lines ->
                shouldNotThrowAny { parseMission(lines.asSequence()) }
            }
        }

        test("any valid mission written out as text parses back to the same mission") {
            checkAll(missions) { mission ->
                parseMission(mission.asText().asSequence()) shouldBeRight mission.toDomain()
            }
        }

        test("any instruction line of 100 or more valid letters is rejected") {
            checkAll(instructionLines(100..500)) { instructions ->
                parseMission(sequenceOf("5 3", "1 1 E", instructions)) shouldBeLeft
                    ParseError.InstructionsTooLong(line = 3, length = instructions.length)
            }
        }
    })

private data class RobotText(
    val x: Int,
    val y: Int,
    val facing: Orientation,
    val letters: String,
)

private data class MissionText(
    val grid: Grid,
    val robots: List<RobotText>,
) {
    fun asText(): List<String> =
        listOf("${grid.maxX} ${grid.maxY}") +
            robots.flatMap { listOf(format(robot(it.x, it.y, it.facing)), it.letters) }

    fun toDomain() =
        Mission(grid, robots.map { Robot(robot(it.x, it.y, it.facing), instructions(it.letters)) })

    override fun toString() = asText().joinToString(" / ")
}

private val missions =
    Arb.bind(
        grids,
        Arb.list(
            Arb.bind(
                Arb.int(0..50),
                Arb.int(0..50),
                Arb.enum<Orientation>(),
                instructionLines(1..99),
                ::RobotText,
            ),
            0..10,
        ),
    ) { grid, robots ->
        MissionText(
            grid,
            robots.map {
                it.copy(x = it.x.coerceAtMost(grid.maxX), y = it.y.coerceAtMost(grid.maxY))
            },
        )
    }

private val tokens =
    Arb.choice(
        Arb.int(-100..100).map(Int::toString),
        Arb.element(
            "N",
            "E",
            "S",
            "W",
            "L",
            "R",
            "F",
            "LOST",
            "",
            " ",
            "\t",
            "5.0",
            "99999999999",
            "-",
            "+1",
        ),
        Arb.string(0..10),
    )

private val junkLines =
    Arb.choice(Arb.list(tokens, 0..5).map { it.joinToString(" ") }, Arb.string(0..120))

// Some inputs start with a valid grid, or a valid grid and position, so junk reaches every parser.
private val junkInput =
    Arb.choice(
        Arb.list(junkLines, 0..12),
        Arb.list(junkLines, 0..12).map { listOf("5 3") + it },
        Arb.list(junkLines, 0..12).map { listOf("5 3", "1 1 E") + it },
    )
