package com.matthewjones.martianrobots.domain

enum class Orientation {
    N,
    E,
    S,
    W;

    fun turnLeft(): Orientation =
        when (this) {
            N -> W
            W -> S
            S -> E
            E -> N
        }

    fun turnRight(): Orientation =
        when (this) {
            N -> E
            E -> S
            S -> W
            W -> N
        }
}

data class Position(
    val x: Int,
    val y: Int,
) {
    fun step(orientation: Orientation): Position =
        when (orientation) {
            Orientation.N -> copy(y = y + 1)
            Orientation.E -> copy(x = x + 1)
            Orientation.S -> copy(y = y - 1)
            Orientation.W -> copy(x = x - 1)
        }
}

data class Grid(
    val maxX: Int,
    val maxY: Int,
) {
    operator fun contains(position: Position): Boolean =
        position.x in 0..maxX && position.y in 0..maxY
}
