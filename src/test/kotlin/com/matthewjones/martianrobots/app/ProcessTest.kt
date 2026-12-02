package com.matthewjones.martianrobots.app

import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ProcessTest :
    FunSpec({
        test("the sample input from the spec produces the sample output") {
            val input =
                """
                5 3
                1 1 E
                RFRFRFRF
                3 2 N
                FRRFLLFFRRFLL
                0 3 W
                LLFFFLFLFL
                """
                    .trimIndent()

            process(input.lineSequence()).shouldBeRight().toList() shouldBe
                listOf("1 1 E", "3 3 N LOST", "2 3 S")
        }

        test("invalid input comes back as an error naming the line") {
            process(sequenceOf("5 3", "1 1 E", "FFX")).shouldBeLeft().message shouldBe
                "Line 3: unknown instruction 'X'"
        }
    })
