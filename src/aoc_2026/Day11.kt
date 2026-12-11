package aoc_2026

import aoc_util.readInput2026

fun main() {
    val testLines = readInput2026("Day11_test")
    val testProgram = parseInput(testLines)
    val testResult = process(testProgram)
    println("Test result: $testResult")
    val testResult2 = backwards(testProgram)
    println("Test result 2: $testResult2")

    val lines = readInput2026("Day11")
    val program = parseInput(lines)
    val result = process(program)
    println("Result: $result")
    val result2 = backwards(program)
    println("Result 2: $result2")
}

private fun backwards(program: List<AccOp>, goal: Long = 2026): Int {
    // This approach actually works, but it takes too much memory
    // probably we have to work with ranges instead.
    var currentSet: Set<Long> = setOf(goal)

    for (index in program.indices) {
        val actualIndex = program.lastIndex - index
        println("Current index: $actualIndex | Current size: ${currentSet.size}")
        val nextSet: MutableSet<Long> = HashSet()
        val currentOp = program[actualIndex]
        for (acc in currentSet) {
            val elements = currentOp.takeItBack(acc)
            nextSet.addAll(elements)
        }
        currentSet = nextSet
    }

    return currentSet.size
}

private fun process(program: List<AccOp>, init: Long = 2026, startAt: Int = 0): Long {
    var acc = init
    for (i in startAt..program.lastIndex) {
        val op = program[i]
        acc = op.makeItSo(acc)
    }
    return acc
}

private fun parseInput(lines: List<String>): List<AccOp> {
    val addition = "acc = acc \\+ ([-0-9][0-9]*)".toRegex()
    val condAddition = "acc = acc \\+ ([-0-9][0-9]*) if acc ([<>]) ([-0-9][0-9]*)".toRegex()
    val subtraction = "acc = ([-0-9][0-9]*) - acc".toRegex()
    val condSubtraction = "acc = ([-0-9][0-9]*) - acc if acc ([<>]) ([-0-9][0-9]*)".toRegex()

    return buildList {
        for (line in lines) {
            addition.matchEntire(line)?.let { matchResult ->
                val operand = matchResult.groups[1]?.value?.toLong() ?: error("Parsing error")
                add(AccAdd(operand))
            }
            condAddition.matchEntire(line)?.let { matchResult ->
                val operand = matchResult.groups[1]?.value?.toLong() ?: error("Parsing error")
                val condChar = matchResult.groups[2]?.value ?: error("Parsing error")
                val condition: Condition = when (condChar) {
                    "<" -> Condition.LT
                    ">" -> Condition.GT
                    else -> error("Parsing error")
                }
                val condOperand = matchResult.groups[3]?.value?.toLong() ?: error("Parsing error")
                add(AccAdd(operand, condition, condOperand))
            }
            subtraction.matchEntire(line)?.let { matchResult ->
                val operand = matchResult.groups[1]?.value?.toLong() ?: error("Parsing error")
                add(AccSub(operand))
            }
            condSubtraction.matchEntire(line)?.let { matchResult ->
                val operand = matchResult.groups[1]?.value?.toLong() ?: error("Parsing error")
                val condChar = matchResult.groups[2]?.value ?: error("Parsing error")
                val condition: Condition = when (condChar) {
                    "<" -> Condition.LT
                    ">" -> Condition.GT
                    else -> error("Parsing error")
                }
                val condOperand = matchResult.groups[3]?.value?.toLong() ?: error("Parsing error")
                add(AccSub(operand, condition, condOperand))
            }
        }
    }
}

private enum class Condition {
    NONE, LT, GT
}

private abstract class AccOp(val operand: Long, val condition: Condition, val conditionalOperand: Long) {
    fun makeItSo(acc: Long): Long {
        val result = operate(acc)
        return when (condition) {
            Condition.NONE -> result
            Condition.LT -> if (acc < conditionalOperand) result else acc
            Condition.GT -> if (acc > conditionalOperand) result else acc
        }
    }

    fun takeItBack(acc: Long): List<Long> {
        val result = backflip(acc)
        return when (condition) {
            Condition.NONE -> listOf(result)
            Condition.GT -> buildList {
                if (acc <= conditionalOperand) {
                    // if condition was not met before
                    add(acc)
                }
                if (result > conditionalOperand) {
                    // if condition was met before
                    add(result)
                }
            }

            Condition.LT -> buildList {
                if (acc >= conditionalOperand) {
                    // if condition was not met before
                    add(acc)
                }
                if (result < conditionalOperand) {
                    // if condition was met before
                    add(result)
                }
            }
        }
    }

    abstract fun operate(acc: Long): Long
    abstract fun backflip(acc: Long): Long
}

private class AccAdd(operand: Long, condition: Condition = Condition.NONE, conditionalOperand: Long = 0L) :
    AccOp(operand, condition, conditionalOperand) {
    override fun operate(acc: Long): Long = acc + operand
    override fun backflip(acc: Long): Long = acc - operand

    override fun toString(): String {
        val suffix = when (condition) {
            Condition.NONE -> ""
            Condition.LT -> " if acc < $conditionalOperand"
            Condition.GT -> " if acc > $conditionalOperand"
        }
        return "acc = acc + $operand$suffix"
    }
}

private class AccSub(operand: Long, condition: Condition = Condition.NONE, conditionalOperand: Long = 0L) :
    AccOp(operand, condition, conditionalOperand) {
    override fun operate(acc: Long): Long = operand - acc
    override fun backflip(acc: Long): Long = operand - acc

    override fun toString(): String {
        val suffix = when (condition) {
            Condition.NONE -> ""
            Condition.LT -> " if acc < $conditionalOperand"
            Condition.GT -> " if acc > $conditionalOperand"
        }
        return "acc = $operand - acc $suffix "
    }
}