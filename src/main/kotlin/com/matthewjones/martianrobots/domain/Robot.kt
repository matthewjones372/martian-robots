package com.matthewjones.martianrobots.domain

data class Robot(
    val start: RobotState,
    val instructions: List<Instruction>,
)

data class RobotState(
    val position: Position,
    val orientation: Orientation,
    val lost: Boolean = false,
) {
    fun execute(
        instructions: List<Instruction>,
        grid: Grid,
        scents: Scents,
    ): RobotState =
        instructions.fold(this) { robot, instruction ->
            if (robot.lost) robot else instruction(robot, grid, scents)
        }
}
