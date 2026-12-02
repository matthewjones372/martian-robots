package com.matthewjones.martianrobots.parsing

import com.matthewjones.martianrobots.domain.Position

sealed interface ParseError {
    val line: Int
    val detail: String
    val message: String
        get() = "Line $line: $detail"

    data object MissingGrid : ParseError {
        override val line = 1
        override val detail = "missing grid line 'x y'"
    }

    data class MalformedGrid(
        override val line: Int,
        val text: String,
    ) : ParseError {
        override val detail
            get() = "expected grid 'x y' but was '$text'"
    }

    data class CoordinateOutOfRange(
        override val line: Int,
        val value: Int,
    ) : ParseError {
        override val detail
            get() = "coordinate $value is outside 0 to $MAX_COORDINATE"
    }

    data class MalformedPosition(
        override val line: Int,
        val text: String,
    ) : ParseError {
        override val detail
            get() = "expected position 'x y orientation' but was '$text'"
    }

    data class StartOffGrid(
        override val line: Int,
        val position: Position,
    ) : ParseError {
        override val detail
            get() = "robot starts at ${position.x} ${position.y}, outside the grid"
    }

    data class UnknownInstruction(
        override val line: Int,
        val letter: Char,
    ) : ParseError {
        override val detail
            get() = "unknown instruction '$letter'"
    }

    data class InstructionsTooLong(
        override val line: Int,
        val length: Int,
    ) : ParseError {
        override val detail
            get() = "$length instructions, must be fewer than $INSTRUCTION_LIMIT"
    }

    data class MissingInstructions(override val line: Int) : ParseError {
        override val detail
            get() = "robot has no instruction line"
    }
}
