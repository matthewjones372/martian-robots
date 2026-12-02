package com.matthewjones.martianrobots.domain

import com.matthewjones.martianrobots.domain.Orientation.E
import com.matthewjones.martianrobots.domain.Orientation.N
import com.matthewjones.martianrobots.domain.Orientation.S
import com.matthewjones.martianrobots.domain.Orientation.W
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

class RobotTest :
    FunSpec({
        context("turning left rotates 90 degrees anticlockwise") {
            withData(nameFn = { [from, to] -> "$from to $to" }, N to W, W to S, S to E, E to N) {
                [from, to] ->
                from.turnLeft() shouldBe to
            }
        }

        context("turning right rotates 90 degrees clockwise") {
            withData(nameFn = { [from, to] -> "$from to $to" }, N to E, E to S, S to W, W to N) {
                [from, to] ->
                from.turnRight() shouldBe to
            }
        }

        val grid = Grid(maxX = 5, maxY = 3)

        context("Forward") {
            context("moves one point in the facing direction") {
                withData(
                    nameFn = { [from, to] -> "${from.label} to ${to.label}" },
                    robot(2, 1, N) to robot(2, 2, N),
                    robot(2, 1, E) to robot(3, 1, E),
                    robot(2, 1, S) to robot(2, 0, S),
                    robot(2, 1, W) to robot(1, 1, W),
                ) { [from, to] ->
                    Forward(from, grid, Scents.empty()) shouldBe to
                }
            }

            context("onto an edge point stays on the grid") {
                withData(
                    nameFn = { [from, to] -> "${from.label} to ${to.label}" },
                    robot(5, 2, N) to robot(5, 3, N),
                    robot(4, 3, E) to robot(5, 3, E),
                    robot(0, 1, S) to robot(0, 0, S),
                    robot(1, 0, W) to robot(0, 0, W),
                ) { [from, to] ->
                    Forward(from, grid, Scents.empty()) shouldBe to
                }
            }

            context("off an edge leaves the robot lost at its last position") {
                withData(
                    nameFn = { it.label },
                    robot(2, 3, N),
                    robot(5, 1, E),
                    robot(2, 0, S),
                    robot(0, 1, W),
                ) { robot ->
                    Forward(robot, grid, Scents.empty()) shouldBe robot.copy(lost = true)
                }
            }

            context("off the grid from a scented point is ignored, whichever way the robot faces") {
                withData(N, E) { facing ->
                    val corner = robot(5, 3, facing)

                    Forward(corner, grid, scentedAt(5, 3)) shouldBe corner
                }
            }

            test("within the grid from a scented point still moves") {
                Forward(robot(5, 3, S), grid, scentedAt(5, 3)) shouldBe robot(5, 2, S)
            }
        }

        context("Forward on odd-shaped grids") {
            context("a single-point grid loses the robot whichever way it faces") {
                withData(Orientation.entries) { facing ->
                    Forward(robot(0, 0, facing), Grid(0, 0), Scents.empty()) shouldBe
                        lostRobot(0, 0, facing)
                }
            }

            context("a one-wide column allows only north and south") {
                val column = Grid(maxX = 0, maxY = 3)
                withData(
                    nameFn = { [from, to] -> "${from.label} to ${to.label}" },
                    robot(0, 1, N) to robot(0, 2, N),
                    robot(0, 1, S) to robot(0, 0, S),
                    robot(0, 1, E) to lostRobot(0, 1, E),
                    robot(0, 1, W) to lostRobot(0, 1, W),
                ) { [from, to] ->
                    Forward(from, column, Scents.empty()) shouldBe to
                }
            }

            context("a one-tall row allows only east and west") {
                val row = Grid(maxX = 3, maxY = 0)
                withData(
                    nameFn = { [from, to] -> "${from.label} to ${to.label}" },
                    robot(1, 0, E) to robot(2, 0, E),
                    robot(1, 0, W) to robot(0, 0, W),
                    robot(1, 0, N) to lostRobot(1, 0, N),
                    robot(1, 0, S) to lostRobot(1, 0, S),
                ) { [from, to] ->
                    Forward(from, row, Scents.empty()) shouldBe to
                }
            }
        }

        test("Left turns the robot without moving it") {
            Left(robot(2, 1, N), grid, Scents.empty()) shouldBe robot(2, 1, W)
        }

        test("Right turns the robot without moving it") {
            Right(robot(2, 1, N), grid, Scents.empty()) shouldBe robot(2, 1, E)
        }

        test("instructions after an ignored fall still execute") {
            robot(3, 3, N).execute(instructions("FRF"), grid, scentedAt(3, 3)) shouldBe
                robot(4, 3, E)
        }

        test("a robot that falls ignores its remaining instructions") {
            robot(3, 3, N).execute(instructions("FRFL"), grid, Scents.empty()) shouldBe
                lostRobot(3, 3, N)
        }
    })
