package com.matthewjones.martianrobots.domain

data class Mission(val grid: Grid, val robots: List<Robot>) {

    fun run(): List<RobotState> =
        robots
            .fold(Scents.empty() to emptyList<RobotState>()) { [scents, results], robot ->
                val end = robot.start.execute(robot.instructions, grid, scents)
                scents.record(end) to results + end
            }
            .second
}

data class Scents(private val points: Set<Position>) {
    operator fun contains(position: Position): Boolean = position in points

    fun record(robot: RobotState): Scents =
        if (robot.lost) Scents(points + robot.position) else this

    companion object {
        fun empty(): Scents = Scents(emptySet())
    }
}
