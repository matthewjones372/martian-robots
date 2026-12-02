package com.matthewjones.martianrobots.domain

typealias Instruction = (RobotState, Grid, Scents) -> RobotState

val Forward: Instruction = { robot, grid, scents ->
    val next = robot.position.step(robot.orientation)
    when {
        next in grid -> robot.copy(position = next)
        robot.position in scents -> robot
        else -> robot.copy(lost = true)
    }
}

val Left: Instruction = { robot, _, _ -> robot.copy(orientation = robot.orientation.turnLeft()) }

val Right: Instruction = { robot, _, _ -> robot.copy(orientation = robot.orientation.turnRight()) }
