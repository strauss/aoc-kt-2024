package aoc_2026

import aoc_util.cacheResult
import aoc_util.graph.BitSetAdjacencyBasedGraph
import aoc_util.graph.Floyd
import aoc_util.readInput2026
import aoc_util.readResultFromCache
import java.util.*
import kotlin.time.measureTime

fun main() {
    val testInput = readInput2026("Day06_test")
    val testData = parseInput(testInput)
    val testResult = solve1(testData, "Day06_test")
    println("Test result 1: $testResult")

    val input = readInput2026("Day06")
    val data = parseInput(input)

    println()

//    println(data.size)
    val result1 = solve1(data, "Day06")
    println("Result 1: $result1")
    // Result is 625 for my input, but running it takes too long ... Floyd is O(n³) after all.

    val (x, y) = solve2ForReal(data)
    println("Result 2: '$x,$y'")

}

fun solve2ForReal(
    graph: BitSetAdjacencyBasedGraph<Int>,
    one: Pair<Int, Int> = 47 to 30,
    two: Pair<Int, Int> = 29 to 59,
    three: Pair<Int, Int> = 56 to 35,
    query: Int = 2026
): Pair<Int, Int> {
    graph.run {
        val positions: MutableMap<Int, Position> = HashMap()
        val corners = vertexIterator().asSequence().filter { it.getDegree() == 2 }.toList()

        val start = corners[0]
        val startPosition = Position(0, 0)
        positions[start] = startPosition

        val queue: Queue<State> = ArrayDeque()
        val iter = start.adjacencies()

        val east = iter.next()
        val south = iter.next()

        positions[east] = startPosition.getEast()
        positions[south] = startPosition.getSouth()
        queue.offer(State(start, east, south))

        while (queue.isNotEmpty()) {
            val (prev, east, south) = queue.poll()
            val eastPosition = positions[east]!!
            val southPosition = positions[south]!!

            val ea = east.adjacencies().asSequence().toList()
            val sa = south.adjacencies().asSequence().toList()
            var common: Int? = null
            var nextEast: Int? = null
            for (v in ea) {
                if (v in sa) {
                    common = v
                } else if (v !in positions) {
                    nextEast = v
                }
            }
            val actualCommon = common ?: error("No common position found!")
            if (nextEast != null) {
                positions[nextEast] = eastPosition.getEast()
                queue.offer(State(east, nextEast, actualCommon))
            }
            var nextSouth: Int? = null
            for (v in sa) {
                if (v !in ea && v !in positions) {
                    nextSouth = v
                }
            }
            if (nextSouth != null) {
                positions[nextSouth] = southPosition.getSouth()
                queue.offer(State(south, actualCommon, nextSouth))
            }

            positions[actualCommon] = Position(southPosition.row, eastPosition.col)
        }
        println("center is at ${positions[625]}")
        println("one should be $one but it is ${positions[1]}")
        println("two should be $two but it is ${positions[2]}")
        println("three should be $three but it is ${positions[3]}")
        val relevantPosition = positions[2026]
        return Pair(relevantPosition?.row ?: -1, relevantPosition?.col ?: -1)
    }
}

private data class State(val pred: Int, val east: Int, val south: Int)

private data class Position(val row: Int, val col: Int) {
    fun getEast() = Position(row, col + 1)
    fun getSouth() = Position(row + 1, col)
}


fun solve1(graph: BitSetAdjacencyBasedGraph<Int>, name: String): Int {
    val result = getFloydResult(graph, name)
    val biggestDistances = result.biggestDistances(graph)
    val smallestBiggest: Map.Entry<Int, Long> = biggestDistances.asSequence()
        .minBy { it.value }
    return smallestBiggest.key
}

fun solve2(
    graph: BitSetAdjacencyBasedGraph<Int>,
    name: String,
    one: Pair<Int, Int> = 47 to 30,
    two: Pair<Int, Int> = 29 to 59,
    three: Pair<Int, Int> = 56 to 35,
    query: Int = 2026
): Pair<Int, Int> {
    val result = getFloydResult(graph, name)

    val knownPositions: MutableMap<Int, Pair<Int, Int>> = HashMap()
    knownPositions[1] = one
    knownPositions[2] = two
    knownPositions[3] = three

    graph.run {
        val successors = result.successors

    }


    return knownPositions[query] ?: (-1 to -1)
}

private fun getFloydResult(graph: BitSetAdjacencyBasedGraph<Int>, name: String): Floyd.FloydResult {
    val nameToUse = "${name}_floyd-result"
    val result: Floyd.FloydResult = readResultFromCache(nameToUse, 2026)
        ?.let { it as Floyd.FloydResult } ?: run {
        val floyd = Floyd(graph)
        val duration = measureTime { floyd.execute() }
        println("Floyd took: $duration")
        cacheResult(nameToUse, 2026, floyd.result)
    }
    return result
}

private fun parseInput(lines: List<String>): BitSetAdjacencyBasedGraph<Int> {
    val out: BitSetAdjacencyBasedGraph<Int> = BitSetAdjacencyBasedGraph(directed = false)

    out.run {
        for (line in lines) {
            val idToAdjacencies = line.split('-', ',').map { it.toInt() }
            val alpha = idToAdjacencies[0]
            out.introduceVertex(alpha)
            for (i in 1..<idToAdjacencies.size) {
                val omega = idToAdjacencies[i]
                out.introduceVertex(omega)
                alpha.connect(omega)
            }
        }
    }

    return out
}
