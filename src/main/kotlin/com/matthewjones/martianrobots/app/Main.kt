package com.matthewjones.martianrobots.app

import arrow.core.Either
import com.matthewjones.martianrobots.parsing.ParseError
import com.matthewjones.martianrobots.parsing.format
import com.matthewjones.martianrobots.parsing.parseMission
import java.io.File
import java.io.IOException
import kotlin.system.exitProcess

private const val SAMPLE = "examples/sample.txt"

fun process(input: Sequence<String>): Either<ParseError, Sequence<String>> =
    parseMission(input).map { mission -> mission.run().asSequence().map(::format) }

fun main(args: Array<String>) {
    val lines =
        when (args.toList()) {
            emptyList<String>() -> readFile(SAMPLE)
            listOf("-") -> generateSequence(::readlnOrNull).toList()
            else -> readFile(args.singleOrNull() ?: fail(USAGE))
        }
    process(lines.asSequence()).fold({ fail(it.message) }, { output -> output.forEach(::println) })
}

private const val USAGE =
    "Usage: martian-robots [input-file | -], defaults to $SAMPLE; - reads stdin"

private fun readFile(path: String): List<String> {
    val file = File(path)
    if (!file.exists()) fail("No such file: $path")
    if (!file.isFile) fail("Not a file: $path")
    return try {
        file.readLines()
    } catch (e: IOException) {
        fail("Cannot read file: ${e.message}")
    }
}

private fun fail(message: String): Nothing {
    System.err.println(message)
    exitProcess(1)
}
