package com.matthewjones.martianrobots.domain

import com.matthewjones.martianrobots.domain.Orientation.E
import com.matthewjones.martianrobots.domain.Orientation.N
import com.matthewjones.martianrobots.domain.Orientation.S
import com.matthewjones.martianrobots.domain.Orientation.W
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class MissionTest :
    FunSpec({
        val grid = Grid(maxX = 5, maxY = 3)

        test("a mission yields the final state of each robot in order") {
            val mission =
                Mission(
                    grid,
                    listOf(
                        Robot(robot(1, 1, E), instructions("F")),
                        Robot(robot(0, 0, N), instructions("R")),
                    ),
                )

            mission.run() shouldBe listOf(robot(2, 1, E), robot(0, 0, E))
        }

        test("a later robot is saved by the scent of an earlier lost robot") {
            val fallsNorth = Robot(robot(3, 3, N), instructions("F"))

            Mission(grid, listOf(fallsNorth, fallsNorth)).run() shouldBe
                listOf(lostRobot(3, 3, N), robot(3, 3, N))
        }

        test("the sample mission from the spec") {
            val mission =
                Mission(
                    grid,
                    listOf(
                        Robot(robot(1, 1, E), instructions("RFRFRFRF")),
                        Robot(robot(3, 2, N), instructions("FRRFLLFFRRFLL")),
                        Robot(robot(0, 3, W), instructions("LLFFFLFLFL")),
                    ),
                )

            mission.run() shouldBe listOf(robot(1, 1, E), lostRobot(3, 3, N), robot(2, 3, S))
        }

        test("a lost robot leaves a scent at its last position") {
            val scents = Scents.empty().record(lostRobot(3, 3, N))

            scents shouldHave Position(3, 3)
        }

        test("a robot still on the grid leaves no scent") {
            val scents = Scents.empty().record(robot(1, 1, E))

            scents shouldNotHave Position(1, 1)
        }
    })
