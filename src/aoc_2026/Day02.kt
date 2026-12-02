package aoc_2026

import aoc_util.readInput2026

fun main() {
    val testInput: String = readInput2026("Day02_test")[0]

    println(solve1(testInput))
    println(transform(testInput))
    println(solve1(transform(testInput)))

    val input = readInput2026("Day02")[0]

    println(solve1(input))
    println(solve1(transform(input)))
}

fun solve1(input: String): Int {
    val pattern = "roygbv"

    var pos = 0
    var result = 0

    for (c: Char in input) {
        do {
            pos = (pos + 1) % pattern.length
            result += 1
        } while (pattern[pos] != c)
    }

    return result
}

fun transform(input: String): String {
    var r = 0
    var v = 0
    var b = 0
    var g = 0
    var y = 0
    var o = 0
    for (c: Char in input) {
        r += if (c == 'r') 1 else 0
        v += if (c == 'v') 1 else 0
        b += if (c == 'b') 1 else 0
        g += if (c == 'g') 1 else 0
        y += if (c == 'y') 1 else 0
        o += if (c == 'o') 1 else 0
    }
    return "r".repeat(r) + "v".repeat(v) + "b".repeat(b) + "g".repeat(g) + "y".repeat(y) + "o".repeat(o)
}