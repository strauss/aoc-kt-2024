package aoc_2026

import aoc_util.readInput2026

fun main() {
    val testInput: List<Int> = readInput2026("Day01_test").map { Integer.parseInt(it) }
    println(result1(testInput))

    val input: List<Int> = readInput2026("Day01").map { Integer.parseInt(it) }
    println(result1(input))

    println("Gotcha!")
}

fun result1(input: List<Int>): Pair<Long, Long> {
    val counter: MutableMap<Int, Int> = LinkedHashMap()
    input.forEach {
        val count: Int = counter[it] ?: 0
        counter[it] = count + 1
    }
    val sorted = counter.entries.sortedByDescending { it.value }
    return sorted[0].key.toLong() * sorted[1].key.toLong() * sorted[2].key.toLong() to
            sorted[sorted.size - 1].key.toLong() * sorted[sorted.size - 2].key.toLong() * sorted[sorted.size - 3].key.toLong()

}