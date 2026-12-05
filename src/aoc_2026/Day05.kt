package aoc_2026

import aoc_util.asOctalString
import aoc_util.readInput2026
import java.util.*

fun main() {
    val testInput = readInput2026("Day05_test")
    val testOperations = convertInput(testInput[0])
    val testResult1 = solve1(testOperations)
    println("Test result 1: $testResult1")
    val testResult2 = solve2(testOperations)
    println("Test result 2: $testResult2")

    val input = readInput2026("Day05")
    val operations = convertInput(input[0])
    val result1 = solve1(operations)
    println("Result 1: $result1")
    val result2 = solve2(operations)
    println("Result 2: $result2")
}

private fun solve1(ops: List<Operation>): Long {
    val possibleOutcomes: MutableSet<Long> = HashSet()
    // dirty, but it works
    for (op1 in ops) {
        for (op2 in ops) {
            for (op3 in ops) {
                val res = op3.operate(op2.operate(op1.operate(0)))
                possibleOutcomes.add(res)
            }
        }
    }
    return possibleOutcomes.sum()
}

private fun solve2(ops: List<Operation>): Long {
    // You could use a BitSet here (save RAM ... it's expensive), but I committed to "Long" in part 1 (you never know
    // how big the solution for part 2 will become).
    val possibleOutcomes: MutableSet<Long> = HashSet()

    // BFS FTW
    val queue: Queue<Long> = ArrayDeque()
    queue.offer(0L)
    while (queue.isNotEmpty()) {
        val current = queue.poll()
        possibleOutcomes.add(current)
        for (op in ops) {
            val next = op.operate(current, maxFourDigits = true)
            if (next !in possibleOutcomes) {
                queue.offer(next)
            }
        }
    }

    // A BitSet would make this part a bit more complicated
    return possibleOutcomes.sum()
}

private fun convertInput(line: String): List<Operation> {
    val buttons: List<String> = line.split(' ')
    return buttons.map(::mapButton)
}

private fun mapButton(button: String): Operation {
    val buttonText = button.trim('[', ']')
    if (buttonText.contains('*')) {
        return Multiply(buttonText.substring(1..<buttonText.length).toLong())
    }
    if (buttonText.contains('/')) {
        return Divide(buttonText.substring(1..<buttonText.length).toLong())
    }
    if (buttonText.contains("->")) {
        val numbers = buttonText.split("->")
        return Convert(numbers[0].toLong(), numbers[1].toLong())
    }
    if (buttonText == "oct") {
        return Octal
    }
    if (buttonText == "bksp") {
        return Backspace
    }
    // regular input (just the number)
    return Input(buttonText.toLong())
}

// One of the "O"s in "OO" stands for "overkill"
private sealed interface Operation {
    fun operate(display: Long, maxFourDigits: Boolean = false): Long
    fun protect(display: Long, result: Long): Long {
        return if (result > 9999L) display else result
    }
}

private data class Input(val number: Long) : Operation {
    override fun operate(display: Long, maxFourDigits: Boolean): Long {
        val result = display * 10L + number
        return if (maxFourDigits) protect(display, result) else result
    }
}

private data class Multiply(val by: Long) : Operation {
    override fun operate(display: Long, maxFourDigits: Boolean): Long {
        val result = display * by
        return if (maxFourDigits) protect(display, result) else result
    }
}

private data class Divide(val by: Long) : Operation {
    override fun operate(display: Long, maxFourDigits: Boolean): Long {
        val result = display / by
        return if (maxFourDigits) protect(display, result) else result
    }
}

private data class Convert(val from: Long, val to: Long) : Operation {
    override fun operate(display: Long, maxFourDigits: Boolean): Long {
        val result = display.toString().replace(from.toString(), to.toString()).toLong()
        return if (maxFourDigits) protect(display, result) else result
    }
}

private object Octal : Operation {
    override fun operate(display: Long, maxFourDigits: Boolean): Long {
        val result = display.asOctalString().toLong()
        return if (maxFourDigits) protect(display, result) else result
    }
}

private object Backspace : Operation {
    override fun operate(display: Long, maxFourDigits: Boolean): Long {
        val result = display / 10L
        return if (maxFourDigits) protect(display, result) else result
    }
}