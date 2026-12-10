package aoc_2026

import aoc_util.Primitive2DCharArray
import aoc_util.readInput2026
import java.util.*
import kotlin.io.path.Path
import kotlin.io.path.writeLines

fun mainB() {
    val mLines = readInput2026("Day09_manual")
    val mArray = Primitive2DCharArray.parseFromLines(mLines)
    val mBoard = Mainboard(mArray)
    mBoard.attemptRepair()
    println(mBoard.broken)
    println(mBoard.getFollowUps().size)
    Path("aoc/2026/Day09_manual.txt").writeLines(mBoard.data.rows())
}

fun main() {
    val testLines = readInput2026("Day09_test")
    val testArray = Primitive2DCharArray.parseFromLines(testLines)
    val testBoard = Mainboard(testArray)
    testBoard.attemptRepair()
    println("Test result: ${testBoard.currentPrice}")
    println("Test broken: ${testBoard.broken}")
    val tfu = testBoard.getFollowUps()
    println("Test following: ${tfu.size}")
    val repairedTestBoard = fullRepair(testBoard)
    println("Repaired test cost: ${repairedTestBoard?.currentPrice}")

    println()

    val lines = readInput2026("Day09")
    val array = Primitive2DCharArray.parseFromLines(lines)
    val board = Mainboard(array)
    board.attemptRepair()
    println("Result: ${board.currentPrice}")
    println("Broken: ${board.broken}")
    val fu = board.getFollowUps()
    println("Following: ${fu.size}")

    println("Repairing ... this will take some time, please get a coffee in the meantime")
    val repairedBoard = fullRepair(board)
    println("Repaired cost: ${repairedBoard?.currentPrice}")

}

private fun fullRepair(brokenBoard: Mainboard): Mainboard? {
    fun prepareFollowUps(board: Mainboard): Queue<FollowUp> {
        val followUps = board.getFollowUps()
        val queue = ArrayDeque<FollowUp>()

        // here we could add some optimization ... e.g.: Sort by number of surrounding empty spaces at each coordinate
        // (3x3)

        queue.addAll(followUps)
        return queue
    }

    val processed: MutableSet<String> = HashSet()
    val initialState = SearchState(brokenBoard, prepareFollowUps(brokenBoard))
    val stack: Deque<SearchState> = ArrayDeque()
    stack.push(initialState)

    while (stack.isNotEmpty()) {
        val (currentBoard, currentFollowUps) = stack.peekFirst() // don't remove it ... yet
        val nextBoard = currentBoard.createCopy()
        val followUp = currentFollowUps.poll()
        if (currentFollowUps.isEmpty()) {
            // No more follow ups left? Then we do not need this state anymore
            stack.pop()
        }

        nextBoard.applyFollowUp(followUp)

        if (nextBoard.isRepaired()) {
            // yeah, we made it!
            return nextBoard
        }
        val navigator = nextBoard.getNavigator()
        if (navigator.detectCircle()) {
            continue
        }

        val nCheck = nextBoard.checksum
        if (nCheck in processed) {
            continue
        }
        processed.add(nCheck)

        val nextFollowUps = prepareFollowUps(nextBoard)
        if (nextFollowUps.isNotEmpty()) {
            val nextState = SearchState(nextBoard, nextFollowUps)
            stack.push(nextState)
        }
    }

    return null
}

private data class SearchState(val board: Mainboard, val remainingFollowUps: Queue<FollowUp>)

data class FollowUp(val row: Int, val col: Int, val c: Char)

private class Mainboard(rawData: Primitive2DCharArray) {
    companion object {
        private const val WLL = "#"
        private const val BRK = "."
        private const val FRE = ".#"
        private const val EOP = "-FL"
        private const val ECL = "|7J"
        private const val WOP = "-7J"
        private const val WCL = "|FL"
        private const val NOP = "|LJ"
        private const val NCL = "-F7"
        private const val SOP = "|F7"
        private const val SCL = "-LJ"
        private const val COL_FACTOR = 1000L
    }

    val data: Primitive2DCharArray = rawData.copy()

    fun createCopy(): Mainboard = Mainboard(data)

    val currentPrice: Long
        get() {
            var price = 0L
            for (row in 0..<data.height) {
                for (col in 0..<data.width) {
                    price += priceAt(row, col)
                }
            }
            return price
        }

    val broken: Int
        get() {
            var counter = 0
            for (row in 0..<data.height) {
                for (col in 0..<data.width) {
                    if (data[row, col] == '.') {
                        counter += 1
                    }
                }
            }
            return counter
        }

    val terminators: Int
        get() {
            var counter = 0
            for (row in 0..<data.height) {
                for (col in 0..<data.width) {
                    if (data[row, col] == '#') {
                        counter += 1
                    }
                }
            }
            return counter
        }

    val checksum: String
        get() = data.getMd5()


    private fun priceAt(row: Int, col: Int): Long {
        val basePrice: Long = when (data[row, col]) {
            '|' -> 2L
            '-' -> 3L
            'F' -> 5L
            '7' -> 7L
            'L' -> 11L
            'J' -> 13L
            else -> 0L
        }
        return basePrice * (1 + row + col * COL_FACTOR)
    }

    fun getFollowUps(): List<FollowUp> {
        return buildList {
            for (row in 0..<data.height) {
                for (col in 0..<data.width) {
                    if (data[row, col] == '.') {
                        val (n, e, s, w) = getSourroundings(row, col)
                        if ((n in BRK || n in SOP) && (e in FRE || e in WCL) && (s in BRK || s in NOP) && (w in FRE || w in ECL)) {
                            add(FollowUp(row, col, '|'))
                        }
                        if ((n in FRE || n in SCL) && (e in BRK || e in WOP) && (s in FRE || s in NCL) && (w in BRK || w in EOP)) {
                            add(FollowUp(row, col, '-'))
                        }
                        if ((n in FRE || n in SCL) && (e in BRK || e in WOP) && (s in BRK || s in NOP) && (w in FRE || w in ECL)) {
                            add(FollowUp(row, col, 'F'))
                        }
                        if ((n in FRE || n in SCL) && (e in FRE || e in WCL) && (s in BRK || s in NOP) && (w in BRK || w in EOP)) {
                            add(FollowUp(row, col, '7'))
                        }
                        if ((n in BRK || n in SOP) && (e in BRK || e in WOP) && (s in FRE || s in NCL) && (w in FRE || w in ECL)) {
                            add(FollowUp(row, col, 'L'))
                        }
                        if ((n in BRK || n in SOP) && (e in FRE || e in WCL) && (s in FRE || s in NCL) && (w in BRK || w in EOP)) {
                            add(FollowUp(row, col, 'J'))
                        }
                    }
                }
            }
        }
    }

    fun applyFollowUp(followUp: FollowUp) {
        val (row, col, value) = followUp
        data[row, col] = value
        attemptRepair()
    }

    fun getNavigator() = Navigator()

    inner class Navigator(sRow: Int = 0, sCol: Int = 0) {
        private val marker = BitSet(data.width * data.height)
        private var cRow = -1
        private var cCol = -1
        private var dir: Direction = Direction.UP

        private fun mark(row: Int, col: Int) {
            marker[row * data.width + col] = true
        }

        private fun isMarked(row: Int, col: Int) = marker[row * data.width + col]

        init {
            reset()
        }

        private fun navigateFrom(row: Int, col: Int) {
            var r = row
            var c = col
            outer@ while (r in 0..<data.height) {
                while (c in 0..<data.width) {
                    if (!isMarked(r, c)) {
                        break@outer
                    }
                    c += 1
                }
                c = 0
                r += 1
            }
            cRow = r
            cCol = c
            val cChar = data[r, c]
            dir = when (cChar) {
                '|' -> Direction.UP
                '-' -> Direction.RIGHT
                'F' -> Direction.RIGHT
                '7' -> Direction.LEFT
                'L' -> Direction.RIGHT
                'J' -> Direction.LEFT
                else -> dir
            }
        }

        private fun step() {
            mark(cRow, cCol)
            when (dir) {
                Direction.UP -> cRow -= 1
                Direction.RIGHT -> cCol += 1
                Direction.DOWN -> cRow += 1
                Direction.LEFT -> cCol -= 1
            }
            // we risk out of bounds here
            val cChar = data[cRow, cCol]
            dir = when (cChar) {
                'F' -> if (dir == Direction.UP) Direction.RIGHT else Direction.DOWN
                '7' -> if (dir == Direction.UP) Direction.LEFT else Direction.DOWN
                'L' -> if (dir == Direction.DOWN) Direction.RIGHT else Direction.UP
                'J' -> if (dir == Direction.DOWN) Direction.LEFT else Direction.UP
                else -> dir
            }
        }

        private fun navigateSingle() {
            do {
                step()
            } while (!isMarked(cRow, cCol))
        }

        fun detectCircle(): Boolean {
            reset()
            while (marker.cardinality() < data.width * data.height) {
                navigateFrom(0, 0)
                val pRow = cRow
                val pCol = cCol
                navigateSingle()
                if (pRow == cRow && pCol == cCol) {
                    return true
                }
            }
            return false
        }

        fun reset() {
            marker.clear()
            for (row in 0..<data.height) {
                for (col in 0..<data.width) {
                    if (data[row, col] in FRE) {
                        mark(row, col)
                    }
                }
            }
            navigateFrom(0, 0)
        }

        fun repaired(): Boolean {
            reset()
            val circleDetected = detectCircle()
            return circleDetected && marker.cardinality() == data.width * data.height
        }

    }

    private enum class Direction {
        UP, RIGHT, DOWN, LEFT
    }

    fun isRepaired(): Boolean {
        if (broken > 0) {
            return false
        }
        // check for full circle
        val fullSize = (data.width * data.height) - terminators
        var counter = 0

        val sRow = 0
        val sCol = 0

        var lRow = 0
        var lCol = 0

        var cRow = 0
        var cCol = 1

        while (true) {
            if (!data.inBounds(cRow, cCol)) {
                return false
            }
            val cC = data[cRow, cCol]
            when (cC) {
                '|' -> {
                    if (lRow + 1 == cRow) { // from above moving down
                        lRow = cRow
                        cRow += 1
                    } else { // from below moving up
                        lRow = cRow
                        cRow -= 1
                    }
                }

                '-' -> {
                    if (lCol + 1 == cCol) { // from left moving right
                        lCol = cCol
                        cCol += 1
                    } else { // from right moving left
                        lCol = cCol
                        cCol -= 1
                    }
                }

                'F' -> {
                    if (lCol - 1 == cCol) { // from right moving down
                        lCol = cCol
                        cRow += 1
                    } else { // from below moving right
                        lRow = cRow
                        cCol += 1
                    }
                }

                '7' -> { // from left moving down
                    if (lCol + 1 == cCol) {
                        lCol = cCol
                        cRow += 1
                    } else { // from below moving left
                        lRow = cRow
                        cCol -= 1
                    }
                }

                'L' -> {
                    if (lCol - 1 == cCol) { // from right moving up
                        lCol = cCol
                        cRow -= 1
                    } else { // from above moving right
                        lRow = cRow
                        cCol += 1
                    }
                }

                'J' -> {
                    if (lCol + 1 == cCol) { // from left moving up
                        lCol = cCol
                        cRow -= 1
                    } else { // from above moving left
                        lRow = cRow
                        cCol -= 1
                    }
                }

                else -> return false
            }
            counter += 1
            if (cCol == sCol && cRow == sRow) {
                break
            }
        }


        return counter + 1 == fullSize
    }

    fun attemptRepair() {
        fun deduce(srd: Sourroundings): Char {
            val (n: Char, e: Char, s: Char, w: Char) = srd
            return when {
                // direct connections on both sides
                (n in FRE || n in SCL) && e in WOP && (s in FRE || s in NCL) && w in EOP -> '-'
                n in SOP && (e in FRE || e in WCL) && s in NOP && (w in FRE || w in ECL) -> '|'
                (n in FRE || n in SCL) && e in WOP && s in NOP && (w in FRE || w in ECL) -> 'F'
                (n in FRE || n in SCL) && (e in FRE || e in WCL) && s in NOP && w in EOP -> '7'
                n in SOP && e in WOP && (s in FRE || s in NCL) && (w in FRE || w in ECL) -> 'L'
                n in SOP && (e in FRE || e in WCL) && (s in FRE || s in NCL) && w in EOP -> 'J'

                // corners with potential open ends
                (n in WLL || n in SCL) && (e in BRK || e in WOP) && (s in BRK || s in NOP) && (w in WLL || w in ECL) -> 'F'
                (n in WLL || n in SCL) && (e in WLL || e in WCL) && (s in BRK || s in NOP) && (w in BRK || w in EOP) -> '7'
                (n in BRK || n in SOP) && (e in WLL || e in WCL) && (s in WLL || s in NCL) && (w in BRK || w in EOP) -> 'J'
                (n in BRK || n in SOP) && (e in BRK || e in WOP) && (s in WLL || s in NCL) && (w in WLL || w in ECL) -> 'L'

                // remaining cases for straight lines
                n in SOP && (e in WLL || e in WCL) && s in BRK && (w in WLL || w in ECL) -> '|'
                n in BRK && (e in WLL || e in WCL) && s in NOP && (w in WLL || w in ECL) -> '|'
                n in BRK && (e in WLL || e in WCL) && s in BRK && (w in WLL || w in ECL) -> '|'
                (n in WLL || n in SCL) && e in WOP && (s in WLL || s in NCL) && w in BRK -> '-'
                (n in WLL || n in SCL) && e in BRK && (s in WLL || s in NCL) && w in EOP -> '-'
                (n in WLL || n in SCL) && e in BRK && (s in WLL || s in NCL) && w in BRK -> '-'

                // in all other cases we don't know
                else -> '.'
            }
        }

        while (true) {
            var repaired = 0

            for (row in 0..<data.height) {
                for (col in 0..<data.width) {
                    val c = data[row, col]
                    if (c != '.') {
                        continue
                    }
                    val srd = getSourroundings(row, col)
                    val d = deduce(srd)
                    if (d != '.') {
                        data[row, col] = d
                        repaired += 1
                    }
                }
            }

            if (repaired == 0) {
                break
            }
        }
    }

    private fun getSourroundings(row: Int, col: Int): Sourroundings {
        val n = if (data.inBounds(row - 1, col)) data[row - 1, col] else '#'
        val e = if (data.inBounds(row, col + 1)) data[row, col + 1] else '#'
        val s = if (data.inBounds(row + 1, col)) data[row + 1, col] else '#'
        val w = if (data.inBounds(row, col - 1)) data[row, col - 1] else '#'
        return Sourroundings(n, e, s, w)
    }

    private data class Sourroundings(val n: Char, val e: Char, val s: Char, val w: Char)

    override fun toString(): String {
        return data.toString()
    }
}