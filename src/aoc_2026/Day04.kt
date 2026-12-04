package aoc_2026

import aoc_util.CombinatorialIterator
import aoc_util.readInput2026

fun main() {
    val testLines = readInput2026("Day04_test")
    println("Test result 1: ${countInstructions(testLines)}")
    println("Test result 2: ${countInstructions2(testLines)}")


    val lines = readInput2026("Day04")
    println("Result 1: ${countInstructions(lines)}")
    println("Result 2: ${countInstructions2(lines)}")
}

fun countInstructions(input: List<String>): Int {
    var result = 0

    for (line in input) {
        val instructions = countInstructions(line)
//        println(instructions)
        result += instructions
    }

    return result
}

fun countInstructions2(input: List<String>): Int {
    var barcode = ""
    var instructions = ""

    for (line in input) {
        barcode += line
        if (instructions.isEmpty()) {
            instructions += line.trimEnd('?')
        }

        var match = checkMatch(barcode, instructions)
        if (match.matches) {
            continue
        }

        while (!match.matches) {
            val (_, i, b) = match
            if (instructions[i] == '?') {
                val instructionsArray = instructions.toCharArray()
                instructionsArray[i] = barcode[b]
                instructions = String(instructionsArray)
            } else {
                // TODO: some kind of local search ... fill the gaps with wildcards, but how many?
                // TODO: maybe double the barcode so far?
                instructions =
                    barcode.trimEnd('?') // Wow, that works for the actual input, but not for the test input ... WHY????
            }
            match = checkMatch(barcode, instructions)
        }

    }

    return instructions.length
}

private fun checkMatch(barcode: String, instructions: String): MatchResult {
    var b = 0
    var i = 0
    while (b < barcode.length) {
        val bc: Char = barcode[b]
        val ic: Char = instructions[i]
        if (ic != '?' && bc != '?' && ic != bc) {
            return MatchResult(false, i, b)
        }
        b += 1
        i = (i + 1) % instructions.length
    }
    return MatchResult(true)
}

private data class MatchResult(
    val matches: Boolean,
    val firstFailedInstructionIndex: Int = -1,
    val firstFailedBarcodeIndex: Int = -1
)

private fun countInstructions(inputLine: String): Int {
    val asRegex = inputLine.replace('?', '.').toRegex()

    var result = -1

    val containment = inputLine.asSequence()
        .filter { it != '?' }
        .toSet()

    if (containment.size <= 1) {
        return 1
    }

    for (depth in containment.size..inputLine.length) {
        val iter = CombinatorialIterator(containment, depth, distinct = false)

        iter.iterate {
            val singleton = String(it.toCharArray())
            val times = 1 + inputLine.length / singleton.length
            val probe = singleton.repeat(times).substring(0, inputLine.length)
            if (asRegex.matches(probe)) {
                result = singleton.length
                return@iterate
            }
        }

        if (result > 0) {
            break
        }
    }

    return result
}