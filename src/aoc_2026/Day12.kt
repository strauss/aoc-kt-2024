package aoc_2026

import aoc_util.Primitive2DCharArray
import aoc_util.readInput2026
import java.util.*

fun main() {
    val lines = readInput2026("Day12")
    val rooms = parseInput(lines)
    rooms['c']!!.cost

}

private class Room(val id: Char, val mundane: Primitive2DCharArray, val recursive: Primitive2DCharArray) {
    private var _cost: Long? = null
    val cost: Long
        get() {
            synchronized(this) {
                if (_cost == null) {
                    // they should be the same and for the full data '10'
                    val startRow = mundane.getColumn(0).indexOf('.')
                    val start = MPos(startRow, 0)
                    val targetRow = mundane.getColumn(mundane.width - 1).indexOf('.')
                    val target = MPos(targetRow, mundane.width - 1)
                    val q: Queue<MPos> = ArrayDeque()
                    val c: MutableMap<MPos, Int> = HashMap()

                    q.offer(start)
                    c[start] = 0
                    while (q.isNotEmpty()) {
                        val current = q.poll()
                        sequenceOf(current.north, current.east, current.south, current.west)
                            .filter { mundane.inBounds(it.row, it.col) }
                            .filter { mundane[it.row, it.col] != '#' }
                            .filter { !c.contains(it) }
                            .forEach {
                                q.offer(it)
                                c[it] = (c[current] ?: 0) + 1
                            }
                    }
                    _cost = c[target]?.toLong() ?: 0L
                }
            }
            return _cost!!
        }
}

enum class ReadMode {
    DONE, ROOM, REC, MUN
}

private fun parseInput(lines: List<String>): Map<Char, Room> {
    val roomRegex = "Room \"([a-zA-Z0-9])\":".toRegex()
    var currentRoom = ' '
    val currentRecursive: MutableList<String> = ArrayList()
    val currentMundane: MutableList<String> = ArrayList()
    var readMode: ReadMode = ReadMode.ROOM
    val result = LinkedHashMap<Char, Room>()

    fun done() {
        val room =
            Room(
                currentRoom,
                Primitive2DCharArray.parseFromLines(currentMundane),
                Primitive2DCharArray.parseFromLines(currentRecursive)
            )
        result[currentRoom] = room
        currentRecursive.clear()
        currentMundane.clear()
        readMode = ReadMode.ROOM
    }

    for (line in lines) {
        when (readMode) {
            ReadMode.ROOM -> {
                if (line.trim().isEmpty()) {
                    readMode = ReadMode.REC
                    continue
                }
                roomRegex.matchEntire(line)?.let { matchResult ->
                    currentRoom = matchResult.groups[1]!!.value[0]
                }
            }

            ReadMode.REC -> {
                if (line.trim().isEmpty()) {
                    readMode = ReadMode.MUN
                    continue
                }
                currentRecursive.add(line)
            }

            ReadMode.MUN -> {
                if (line.trim().isEmpty()) {
                    readMode = ReadMode.DONE
                    continue
                }
                currentMundane.add(line)
            }

            ReadMode.DONE -> {
                done()
            }
        }
    }
    if (readMode == ReadMode.MUN && currentRecursive.isNotEmpty() && currentMundane.isNotEmpty()) {
        done()
    }

    return result
}
