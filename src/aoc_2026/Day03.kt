package aoc_2026

import aoc_util.Primitive2DCharArray
import aoc_util.readInput2026
import kotlin.math.min

fun main() {
    val testLines = readInput2026("Day03_test")
    val testInput = Primitive2DCharArray.parseFromLines(testLines)

    println(countSquares(testInput))
    println(countSquares(testInput, true))

    println()

    val lines = readInput2026("Day03")
    val input = Primitive2DCharArray.parseFromLines(lines)

    println(countSquares(input))
    println(countSquares(input, true))
}

fun countSquares(input: Primitive2DCharArray, withRotations: Boolean = false): Int {
    val size = input.width
    assert(size == input.height)

    var squares = 0

    for (row in 0..<size) {
        val maxDistRow = size - row - 1
        for (col in 0..<size) {
            val maxDistCol = size - col - 1
            val maxDist = min(maxDistCol, maxDistRow)
            for (dist in 1..maxDist) {
                // normal squares
                if (input[row, col] == '#' &&
                    input[row, col + dist] == '#' &&
                    input[row + dist, col] == '#' &&
                    input[row + dist, col + dist] == '#'
                ) {
                    squares += 1
                }

                // rotated squares
                if (withRotations) {
                    for (rot in 1..<dist) {
                        val rem = dist - rot
                        if (input[row, col + rot] == '#' &&
                            input[row + rot, col + dist] == '#' &&
                            input[row + dist, col + rem] == '#' &&
                            input[row + rem, col] == '#'
                        ) {
                            squares += 1
                        }
                    }
                }
            }
        }
    }

    return squares
}