package aoc_2026

import aoc_util.readInput2026

fun main() {
    val testInput = readInput2026("Day08_test")
    val testGenerator = parseInput(testInput)
    val testResult = testGenerator.getPassword()
    println("Test result: $testResult")

    val i: Long = 100_000_000_000_000


    val input = readInput2026("Day08")
    val generator = parseInput(input)
    val result = generator.getPassword()
    println("Result: $result")

    // Idee für Teil 2:
    // - Ermitteln welche Position für das finale Passwort relevant ist?
    // - Dazu die Größe des GAPs in der Mitte bestimmen. Der GAP wird sehr schnell sehr groß (vermutlich)
}

private fun parseInput(lines: List<String>): Generator {
    val seed = lines[0].split(':')[1].trim()
    val start = lines[1].split(':')[1].trim().toInt()
    val length = lines[2].split(':')[1].trim().toInt()
    return Generator(seed, start, length)
}

private class Generator(val seed: String, val start: Int, val length: Int) {
    private var current: String = seed
    private var step = 0

    fun getPassword(): String {
        expand()
        return current.substring(start - 1, start + length - 1)
    }

    private fun expand() {
        val min = start + length
        while (current.length < min) {
            performStep()
        }
    }

    private fun performStep() {
        val start = step
        step += 1
        val copy = current.substring(start..<start + step)
        current += copy.reversed()
//        println(current)
    }

    fun reset() {
        current = seed
        step = 0
    }
}