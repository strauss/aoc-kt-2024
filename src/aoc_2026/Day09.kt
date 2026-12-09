package aoc_2026

import aoc_util.Primitive2DCharArray
import aoc_util.readInput2026

fun main() {
    val testLines = readInput2026("Day09_test")
    val testArray = Primitive2DCharArray.parseFromLines(testLines)
    val testBoard = Mainboard(testArray)
    testBoard.attemptRepair()
    println("Test result: ${testBoard.currentPrice}")

    println()

    val lines = readInput2026("Day09")
    val array = Primitive2DCharArray.parseFromLines(lines)
    val board = Mainboard(array)
    board.attemptRepair()
    println("Result: ${board.currentPrice}")

    // Idea for part 2: Backtracking algorithm with explicit stack

}

private class Mainboard(rawData: Primitive2DCharArray) {
    private val colFactor = 1000L

    val data: Primitive2DCharArray = rawData.copy()
    val currentPrice: Long
        get() {
            var price: Long = 0L
            for (row in 0..<data.height) {
                for (col in 0..<data.width) {
                    price += priceAt(row, col)
                }
            }
            return price
        }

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
        return basePrice * (1 + row + col * colFactor)
    }

    fun attemptRepair() {
        val wll = "#"
        val brk = "."
        val fre = ".#"
        val eop = "-FL"
        val ecl = "|7J"
        val wop = "-7J"
        val wcl = "|FL"
        val nop = "|LJ"
        val ncl = "-F7"
        val sop = "|F7"
        val scl = "-LJ"
        fun deduce(n: Char, e: Char, s: Char, w: Char): Char {
            return when {
                // direct connections on both sides
                (n in fre || n in scl) && e in wop && (s in fre || s in ncl) && w in eop -> '-'
                n in sop && (e in fre || e in wcl) && s in nop && (w in fre || w in ecl) -> '|'
                (n in fre || n in scl) && e in wop && s in nop && (w in fre || w in ecl) -> 'F'
                (n in fre || n in scl) && (e in fre || e in wcl) && s in nop && w in eop -> '7'
                n in sop && e in wop && (s in fre || s in ncl) && (w in fre || w in ecl) -> 'L'
                n in sop && (e in fre || e in wcl) && (s in fre || s in ncl) && w in eop -> 'J'

                // corners with potential open ends
                (n in wll || n in scl) && (e in brk || e in wop) && (s in brk || s in nop) && (w in wll || w in ecl) -> 'F'
                (n in wll || n in scl) && (e in wll || e in wcl) && (s in brk || s in nop) && (w in brk || w in eop) -> '7'
                (n in brk || n in sop) && (e in wll || e in wcl) && (s in wll || s in ncl) && (w in brk || w in eop) -> 'J'
                (n in brk || n in sop) && (e in brk || e in wop) && (s in wll || s in ncl) && (w in wll || w in ecl) -> 'L'

                // remaining cases for straight lines
                n in sop && (e in wll || e in wcl) && s in brk && (w in wll || w in ecl) -> '|'
                n in brk && (e in wll || e in wcl) && s in nop && (w in wll || w in ecl) -> '|'
                n in brk && (e in wll || e in wcl) && s in brk && (w in wll || w in ecl) -> '|'
                (n in wll || n in scl) && e in wop && (s in wll || s in ncl) && w in brk -> '-'
                (n in wll || n in scl) && e in brk && (s in wll || s in ncl) && w in eop -> '-'
                (n in wll || n in scl) && e in brk && (s in wll || s in ncl) && w in brk -> '-'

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
                    val n = if (data.inBounds(row - 1, col)) data[row - 1, col] else '#'
                    val e = if (data.inBounds(row, col + 1)) data[row, col + 1] else '#'
                    val s = if (data.inBounds(row + 1, col)) data[row + 1, col] else '#'
                    val w = if (data.inBounds(row, col - 1)) data[row, col - 1] else '#'
                    val d = deduce(n, e, s, w)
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
}