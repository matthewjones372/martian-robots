package com.matthewjones.martianrobots.parsing

import com.matthewjones.martianrobots.domain.Forward
import com.matthewjones.martianrobots.domain.Grid
import com.matthewjones.martianrobots.domain.Left
import com.matthewjones.martianrobots.domain.Mission
import com.matthewjones.martianrobots.domain.Orientation.E
import com.matthewjones.martianrobots.domain.Orientation.N
import com.matthewjones.martianrobots.domain.Position
import com.matthewjones.martianrobots.domain.Right
import com.matthewjones.martianrobots.domain.Robot
import com.matthewjones.martianrobots.domain.instructions
import com.matthewjones.martianrobots.domain.lostRobot
import com.matthewjones.martianrobots.domain.robot
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

class ParserTest :
    FunSpec({
        fun parse(vararg lines: String) = parseMission(lines.asSequence())

        context("a valid mission") {
            test("the first line is the upper-right corner of the grid") {
                parse("5 3") shouldBeRight Mission(Grid(5, 3), emptyList())
            }

            test("each robot is a position line followed by an instruction line") {
                parse("5 3", "1 1 E", "LRF") shouldBeRight
                    Mission(
                        Grid(5, 3),
                        listOf(Robot(robot(1, 1, E), listOf(Left, Right, Forward))),
                    )
            }

            test("blank lines between robots are skipped") {
                parse("5 3", "", "1 1 E", "F", "", "  ", "2 2 N", "L") shouldBeRight
                    Mission(
                        Grid(5, 3),
                        listOf(
                            Robot(robot(1, 1, E), instructions("F")),
                            Robot(robot(2, 2, N), instructions("L")),
                        ),
                    )
            }

            test("fields may be separated by any whitespace and lines may be padded") {
                parse(" 5\t3 ", "1   1 E ", " F") shouldBeRight
                    Mission(
                        Grid(5, 3),
                        listOf(Robot(robot(1, 1, E), instructions("F"))),
                    )
            }

            test("grid coordinates of 0 and 50 are accepted") {
                parse("50 0") shouldBeRight Mission(Grid(50, 0), emptyList())
            }

            test("an instruction line of 99 characters is accepted") {
                parse("5 3", "1 1 E", "L".repeat(99))
                    .shouldBeRight()
                    .robots
                    .single()
                    .instructions shouldHaveSize 99
            }
        }

        context("invalid input is rejected, naming the line at fault") {
            test("input without a grid line") {
                parse("", " ") shouldBeLeft ParseError.MissingGrid
            }

            context("a grid line that is not two integers") {
                withData("5", "5 x", "5 3 1", "5.0 3") { gridLine ->
                    parse(gridLine) shouldBeLeft ParseError.MalformedGrid(line = 1, text = gridLine)
                }
            }

            context("a grid coordinate outside 0 to 50") {
                withData(
                    nameFn = { it.first },
                    "51 3" to 51,
                    "5 51" to 51,
                    "-1 3" to -1,
                ) { [gridLine, coordinate] ->
                    parse(gridLine) shouldBeLeft
                        ParseError.CoordinateOutOfRange(line = 1, value = coordinate)
                }
            }

            context("a position line that is not two integers and an orientation") {
                withData("1 1", "1 1 E X", "a 1 E", "1 1 Q", "1 1 e") { positionLine ->
                    parse("5 3", "", positionLine, "F") shouldBeLeft
                        ParseError.MalformedPosition(line = 3, text = positionLine)
                }
            }

            context("a robot coordinate outside 0 to 50") {
                withData(
                    nameFn = { it.first },
                    "-1 1 E" to -1,
                    "1 51 E" to 51,
                ) { [positionLine, coordinate] ->
                    parse("50 50", "", positionLine, "F") shouldBeLeft
                        ParseError.CoordinateOutOfRange(line = 3, value = coordinate)
                }
            }

            test("a robot starting off the grid") {
                parse("5 3", "6 1 E", "F") shouldBeLeft
                    ParseError.StartOffGrid(line = 2, position = Position(6, 1))
            }

            context("an unknown instruction letter") {
                withData(
                    nameFn = { [instructions, letter] -> "'$letter' in '$instructions'" },
                    "FFX" to 'X',
                    "fRL" to 'f',
                    "F F" to ' ',
                ) { [instructions, letter] ->
                    parse("5 3", "1 1 E", "", instructions) shouldBeLeft
                        ParseError.UnknownInstruction(line = 4, letter = letter)
                }
            }

            test("an instruction line of 100 characters or more") {
                parse("5 3", "1 1 E", "L".repeat(100)) shouldBeLeft
                    ParseError.InstructionsTooLong(line = 3, length = 100)
            }

            test("a position line with no instruction line after it") {
                parse("5 3", "1 1 E", "F", "2 2 N", "") shouldBeLeft
                    ParseError.MissingInstructions(line = 4)
            }

            test("a stray instruction line where a position is expected") {
                parse("5 3", "1 1 E", "F", "LLL") shouldBeLeft
                    ParseError.MalformedPosition(line = 4, text = "LLL")
            }

            test("a position line followed by another position line") {
                parse("5 3", "1 1 E", "", "2 2 N", "F") shouldBeLeft
                    ParseError.MissingInstructions(line = 2)
            }
        }

        test("a robot on the grid is formatted as position and orientation") {
            format(robot(1, 1, E)) shouldBe "1 1 E"
        }

        test("a lost robot is formatted with LOST after its last position") {
            format(lostRobot(3, 3, N)) shouldBe "3 3 N LOST"
        }

        context("every error explains itself with its line number") {
            withData(
                nameFn = { [error, _] -> error::class.simpleName.orEmpty() },
                ParseError.MissingGrid to "Line 1: missing grid line 'x y'",
                ParseError.MalformedGrid(1, "5") to "Line 1: expected grid 'x y' but was '5'",
                ParseError.CoordinateOutOfRange(3, 51) to
                    "Line 3: coordinate 51 is outside 0 to 50",
                ParseError.MalformedPosition(3, "1 1") to
                    "Line 3: expected position 'x y orientation' but was '1 1'",
                ParseError.StartOffGrid(2, Position(6, 1)) to
                    "Line 2: robot starts at 6 1, outside the grid",
                ParseError.UnknownInstruction(4, 'X') to "Line 4: unknown instruction 'X'",
                ParseError.InstructionsTooLong(3, 100) to
                    "Line 3: 100 instructions, must be fewer than 100",
                ParseError.MissingInstructions(4) to "Line 4: robot has no instruction line",
            ) { [error, message] ->
                error.message shouldBe message
            }
        }
    })
