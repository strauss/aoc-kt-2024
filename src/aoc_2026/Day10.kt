package aoc_2026

import aoc_util.Primitive2DCharArray
import aoc_util.readInput2026
import java.util.*

fun main() {
    val testLines = readInput2026("Day10_test")
    val testArrays = parseInput(testLines)
    val testResult = evaluate(testArrays)
    println("Test result: $testResult")

    val lines = readInput2026("Day10")
    val arrays = parseInput(lines)
    val result = evaluate(arrays)
    println("Result: $result")
}

private fun evaluate(mazes: List<Primitive2DCharArray>): Long {
    var result = 1L
    mazes.forEach { maze ->
        result *= evaluateSingleFirst(maze)
    }
    return result
}

private const val path = '.'
private const val wall = '#'
private const val rob = '@'
private const val sh = 'S'

private fun evaluateSingleSecond(maze: Primitive2DCharArray): Long {
    // Idea:
    // - Determine the cost function for each robot
    // - Determine each step eagerly -> "Minimum total cost reduction for all robots"
    // - Maybe we need tie breakers (minimum single cost, minimum average/medium cost ... whatever)
    // - Maybe we need a little bit of backtracking
    // - Search-State: Position of all bots | How did we get there (list of moves ... the length is also the cost so far)
    // - state transition function: next possible moves
    // -> A star is rising :-D (heuristic: highest single cost)
    TODO()
}

private fun evaluateSingleFirst(maze: Primitive2DCharArray): Long {
    val (shelters, robots) = extractSheltersAndRobots(maze)

    val sheltersToCostFunction: Map<MPos, Map<MPos, Int>> = searchFromAllShelters(shelters, maze)

    val robotResults = HashMap<MPos, List<Int?>>()
    for (robot in robots) {
        val currentList = ArrayList<Int?>()
        for (shelter in shelters) {
            currentList.add(sheltersToCostFunction[shelter]!![robot])
        }
        robotResults[robot] = currentList
    }

    // simplification for part 1
    var result = 0L
    for (robot in robots) {
        result += robotResults[robot]!!.filterNotNull().min().toLong()
    }

    return result
}

private fun extractSheltersAndRobots(maze: Primitive2DCharArray): Pair<List<MPos>, List<MPos>> {
    val shelters = ArrayList<MPos>()
    val robots = ArrayList<MPos>()
    for (row in 0..<maze.height) {
        for (col in 0..<maze.width) {
            val c = maze[row, col]
            if (c == rob) {
                robots.add(MPos(row, col))
            } else if (c == sh) {
                shelters.add(MPos(row, col))
            }
        }
    }
    return Pair(shelters, robots)
}

private fun searchFromAllShelters(
    shelters: List<MPos>,
    maze: Primitive2DCharArray
): Map<MPos, Map<MPos, Int>> {
    val results = HashMap<MPos, Map<MPos, Int>>()
    for (shelter in shelters) {
        val q: Queue<MPos> = ArrayDeque()
//        val p: MutableMap<MPos, MPos> = HashMap()
        val c: MutableMap<MPos, Int> = HashMap()

        q.offer(shelter)
        c[shelter] = 0
        while (q.isNotEmpty()) {
            val current = q.poll()
            sequenceOf(current.north, current.east, current.south, current.west)
                .filter { maze.inBounds(it.row, it.col) }
                .filter { maze[it.row, it.col] != wall }
                .filter { !c.contains(it) }
                .forEach {
                    q.offer(it)
//                    p[it] = current
                    c[it] = (c[current] ?: 0) + 1
                }
        }
        results[shelter] = c
    }
    return results
}

private data class MPos(val row: Int, val col: Int) {
    val north
        get() = MPos(row - 1, col)
    val east
        get() = MPos(row, col + 1)
    val south
        get() = MPos(row + 1, col)
    val west
        get() = MPos(row, col - 1)
}

private fun parseInput(lines: List<String>): List<Primitive2DCharArray> {
    return buildList {
        val currentList = ArrayList<String>()
        for (line in lines) {
            if (line.isEmpty()) {
                add(Primitive2DCharArray.parseFromLines(currentList))
                currentList.clear()
            } else {
                currentList.add(line)
            }
        }
        if (currentList.isNotEmpty()) {
            add(Primitive2DCharArray.parseFromLines(currentList))
        }
    }
}
