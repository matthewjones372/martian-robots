package com.matthewjones.martianrobots.domain

import io.kotest.common.ExperimentalKotest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNot
import io.kotest.property.checkAll
import io.kotest.property.statistics.withCoveragePercentage

class RobotPropertiesTest :
    FunSpec({
        test("a robot always ends on the grid, whether lost or not") {
            checkAll(scenarios) { scenario ->
                with(scenario) {
                    val end = start.execute(instructions(letters), grid, scents)
                    end should beOn(grid)
                }
            }
        }

        test("a lost robot ignores any instructions") {
            checkAll(scenarios) { scenario ->
                with(scenario) {
                    val lost = start.copy(lost = true)

                    lost.execute(instructions(letters), grid, scents) shouldBe lost
                }
            }
        }

        test("on a grid where every point is scented, no robot is ever lost") {
            checkAll(scenarios) { scenario ->
                with(scenario) {
                    val end = start.execute(instructions(letters), grid, everyPointScented(grid))
                    end shouldNot beLost()
                }
            }
        }

        @OptIn(ExperimentalKotest::class)
        test("a robot repeating a lost robot's route never falls at the same point") {
            withCoveragePercentage("first robot lost", 30.0) {
                checkAll(scenarios) { scenario ->
                    with(scenario) {
                        val plan = Robot(start, instructions(letters))
                        val [first, second] = Mission(grid, listOf(plan, plan)).run()
                        collect(if (first.lost) "first robot lost" else "first robot survived")

                        if (first.lost) second shouldNot beLostAt(first.position)
                    }
                }
            }
        }
    })
