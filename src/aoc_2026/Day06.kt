package aoc_2026

import aoc_util.cacheResult
import aoc_util.graph.BitSetAdjacencyBasedGraph
import aoc_util.graph.Floyd
import aoc_util.readInput2026
import aoc_util.readResultFromCache
import kotlin.time.measureTime

fun main() {
    val testInput = readInput2026("Day06_test")
    val testData = parseInput(testInput)
    val testResult = solve1(testData, "Day06_test")
    println("Test result 1: $testResult")

    val input = readInput2026("Day06")
    val data = parseInput(input)

    println()

    println(data.size)
    val result1 = solve1(data, "Day06")
    println("Result 1: $result1")
    // Result is 625 for my input, but running it takes too long ... Floyd is O(n³) after all.

    val (x, y) = doesDochWork(data, "Day06")
    println("Result 2: '$x,$y'")

}

private fun doesDochWork(
    graph: BitSetAdjacencyBasedGraph<Int>,
    name: String,
    one: Position = Position(47, 30),
    two: Position = Position(29, 59),
    three: Position = Position(56, 35),
    query: Int = 2026
): Position = graph.run {
    val positions: MutableMap<Int, Position> = LinkedHashMap()
    val corners = vertexIterator().asSequence().filter { it.getDegree() == 2 }.toList()
    val border = vertexIterator().asSequence().filter { it.getDegree() == 3 }.toList()
    val inner = vertexIterator().asSequence().filter { it.getDegree() == 4 }.toList()

    println("Total size: $size")
    println("Corners   : ${corners.size}")
    println("Border    : ${border.size}")
    println("Inner     : ${inner.size}")
    println("Sum       : ${corners.size + border.size + inner.size}")
    println()
    val floydResult = getFloydResult(this, name)
    val successors = floydResult.successors

    fun cornersOnSameLine(c1: Int, c2: Int): Boolean {
        var current = c1
        var i = 0
        while (current in border || current != c2) {
            current = this[successors[current.getId()][c2.getId()]]!!
            i += 1
        }
        return i == 40
    }

    val corner0 = corners[0]
    val corner1 = corners[1]
    val corner2 = corners[2]
    val corner3 = corners[3]
    println("Corner connection 0 to 1 $corner0 - $corner1: ${cornersOnSameLine(corner0, corner1)}")
    println("Corner connection 0 to 2 $corner0 - $corner2: ${cornersOnSameLine(corner0, corner2)}")
    println("Corner connection 0 to 3 $corner0 - $corner3: ${cornersOnSameLine(corner0, corner3)}")
    println("Corner connection 1 to 2 $corner1 - $corner2: ${cornersOnSameLine(corner1, corner2)}")
    println("Corner connection 1 to 3 $corner1 - $corner3: ${cornersOnSameLine(corner1, corner3)}")
    println("Corner connection 2 to 3 $corner2 - $corner3: ${cornersOnSameLine(corner2, corner3)}")

    println()

    fun borderLine(c1: Int, c2: Int): List<Int> {
        val out = ArrayList<Int>()
        var current = c1
        while (current in border || current != c2) {
            out.add(current)
            current = this[successors[current.getId()][c2.getId()]]!!
        }
        out.add(c2)
        return out
    }

    // we can go from 0 to 2 horizontally
    // we can go from 0 to 3 vertically
    // that implies we are going from 3 to 1 horizontally
    // and from 2 to 1 vertically
    // 0---2
    // |   |
    // 3---1
    // if this does not work, we have to rotate or flip the corners
    val start = corners[0]
    val eastmost = corners[2]
    val southmost = corners[3]
    val southeastmost = corners[1]

    // now we define the positions of the top border
    val startPosition = Position(0, 0)
    positions[start] = startPosition

    // top-left to east
    val eastmostId = eastmost.getId()
    var currentColAtTop = start
    while (true) {
        val prevPos = positions[currentColAtTop]!!
        if (currentColAtTop.getId() == eastmostId) {
            break
        }
        currentColAtTop = this[successors[currentColAtTop.getId()][eastmostId]]!!
        positions[currentColAtTop] = prevPos.getEast()
    }

    // second top-left to south (outer loop)
    val southmostId = southmost.getId()
    val southeastmostId = southeastmost.getId()
    var currentRow = start //this[successors[start.getId()][southmostId]]!!
    var currentTargetCol = eastmost //this[successors[eastmostId][southeastmostId]]!!
//    positions[currentRow] = positions[start]!!.getSouth()
//    positions[currentTargetCol] = positions[eastmost]!!.getSouth()
    while (true) {
        val prevRowPos = positions[currentRow]!!
        if (currentRow.getId() == southmostId) {
            break
        }
        currentRow = this[successors[currentRow.getId()][southmostId]]!!
        positions[currentRow] = prevRowPos.getSouth()
        // now we do the rest of the row column by column (inner loop)
        var currentCol = currentRow
        val prevTargetColPos = positions[currentTargetCol]!!
        currentTargetCol = this[successors[currentTargetCol.getId()][southeastmostId]]!!
        positions[currentTargetCol] = prevTargetColPos.getSouth()
        while (true) {
            val prevColPos = positions[currentCol]!!
            if (currentCol.getId() == currentTargetCol.getId()) {
                break
            }
            // the successors might not work here anymore ... but it's worth a try
            currentCol = this[successors[currentCol.getId()][currentTargetCol.getId()]]!!
            positions[currentCol] = prevColPos.getEast()
        }
    }

    println()

    println("center is at ${positions[625]}")
    println("one should be $one but it is ${positions[1]} (${one.minus(positions[1]!!)})")
    println("two should be $two but it is ${positions[2]} (${two.minus(positions[2]!!)})")
    println("three should be $three but it is ${positions[3]} (${three.minus(positions[3]!!)}")

    val relevantPosition = positions[query]

    val delta = one.minus(positions[1]!!)


    return Position(relevantPosition?.row ?: -1, relevantPosition?.col ?: -1) + delta
}

private data class Position(val row: Int, val col: Int) {
    fun getEast() = Position(row, col + 1)
    fun getSouth() = Position(row + 1, col)
    fun getWest() = Position(row, col - 1)
    fun getNorth() = Position(row - 1, col)
    operator fun minus(otherPos: Position) = Position(row - otherPos.row, col - otherPos.col)
    operator fun plus(otherPos: Position): Position = Position(row + otherPos.row, col + otherPos.col)

}


private fun solve1(graph: BitSetAdjacencyBasedGraph<Int>, name: String): Int {
    val result = getFloydResult(graph, name)
    val biggestDistances = result.biggestDistances(graph)
    val smallestBiggest: Map.Entry<Int, Long> = biggestDistances.asSequence()
        .minBy { it.value }
    return smallestBiggest.key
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
