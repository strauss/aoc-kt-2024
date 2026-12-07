package aoc_2026

import aoc_util.readInput2026
import java.util.*

fun main() {
    val testInput = readInput2026("Day07_test")
    val testData = parseInput(testInput)
    val testResult = find(testData)
    println("Test result: $testResult")


    val input = readInput2026("Day07")
    val data = parseInput(input)
    val result = find(data)
    println("Result: $result")

    analyze(data)

//    val result2 = find(data, "X")
//    println("Result 2: $result2")

}

private fun analyze(data: InputData) {

}

private fun findX(data: InputData): Location? {
    /*
      Ideen:
      - Alle Instruktionen zusammensuchen, die für X relevant sind
      - Für alle unbekannten Variablen auf der dependsOn-Seite eine Umkehr-Operation entwickeln und die ursprüngliche dadurch ersetzen
        - Bei Delta ist es einfach (Vorzeichen umdrehen und aufpassen, dass man es richtig herum macht)
        - Bei Between ist es etwas kniffliger, da wir hier Ganzzahldivision haben. Vermutlich läuft es auf eine DeltaOp heraus ... am Besten "Delta zum anderen" bestimmen und umdrehen
      - Eventuell die find-Methode in ein Objekt packen. Sobald eine Location gefunden wurde können alle Instruktionen dahin gelöscht werden
      -
    */
    val (knownLocations, importedInstructions) = data

    TODO()
}

private fun find(data: InputData, what: String = "SHOVEL"): Location? {
    val (knownLocations, importedInstructions) = data

    // copy the locations for not ruining the original data
    val locations: MutableMap<String, Location> = knownLocations.toMutableMap()
    val instructions: Map<String, AbstractOp> = importedInstructions.associateBy { it.variable }
    // TODO: for part two we have to consider duplicate instructions and unknown depends on variables

    val stack: Deque<String> = ArrayDeque()
    stack.push(what)

    // resolve loop
    while (stack.isNotEmpty()) {
        val searchFor = stack.peek()
        val found = locations[searchFor]
        if (found != null) {
            stack.pop()
        } else {
            val instruction: AbstractOp = instructions[searchFor] ?: error("Instructions not found")
            val dependsOn = instruction.dependsOn()
            var compute = true
            for (other in dependsOn) {
                if (other !in locations) {
                    compute = false
                    stack.push(other)
                }
            }
            if (compute) {
                when (instruction) {
                    is DeltaOp -> {
                        val deltaLocation = locations[dependsOn[0]] ?: error("Location not found")
                        val searchForLocation = deltaLocation + instruction.delta
                        locations[searchFor] = searchForLocation
                        stack.pop()
                    }

                    is BetweenOp -> {
                        val firstLocation = locations[dependsOn[0]] ?: error("Location not found")
                        val secondLocation = locations[dependsOn[1]] ?: error("Location not found")
                        val searchForLocation = firstLocation.between(secondLocation)
                        locations[searchFor] = searchForLocation
                        stack.pop()
                    }

                    else -> {
                        error("Instruction not found")
                    }
                }
            }
        }
    }

    return locations[what]
}

private data class InputData(
    val knownLocations: Map<String, Location>,
    val instructions: List<AbstractOp>
)

private fun parseInput(input: List<String>): InputData {
    val absoluteLocationRegex = "([A-Z]+) is at ([0-9]+),([0-9]+)".toRegex()
    val deltaLocationRegex = "([A-Z]+) is ([+-][-0-9]+),([+-][-0-9]+) from ([A-Z]+)".toRegex()
    val betweenLocationsRegex = "([A-Z]+) is between ([A-Z]+) and ([A-Z]+)".toRegex()

    val absoluteLocations: MutableMap<String, Location> = LinkedHashMap()
    val operations: MutableList<AbstractOp> = ArrayList()

    for (line in input) {
        absoluteLocationRegex.matchEntire(line)?.let { matchResult ->
            val variable = matchResult.groups[1]?.value ?: error("Parsing error")
            val row = matchResult.groups[2]?.value?.toInt() ?: error("Parsing error")
            val col = matchResult.groups[3]?.value?.toInt() ?: error("Parsing error")
            absoluteLocations[variable] = Location(row, col)
        }
        deltaLocationRegex.matchEntire(line)?.let { matchResult ->
            val variable = matchResult.groups[1]?.value ?: error("Parsing error")
            val dr = matchResult.groups[2]?.value?.toInt() ?: error("Parsing error")
            val dc = matchResult.groups[3]?.value?.toInt() ?: error("Parsing error")
            val other = matchResult.groups[4]?.value ?: error("Parsing error")
            operations.add(DeltaOp(variable, other, Location(dr, dc)))
        }
        betweenLocationsRegex.matchEntire(line)?.let { matchResult ->
            val variable = matchResult.groups[1]?.value ?: error("Parsing error")
            val first = matchResult.groups[2]?.value ?: error("Parsing error")
            val second = matchResult.groups[3]?.value ?: error("Parsing error")
            operations.add(BetweenOp(variable, first, second))
        }
    }

    return InputData(absoluteLocations, operations)
}

private abstract class AbstractOp(val variable: String) {
    abstract fun dependsOn(): List<String>
}

private class DeltaOp(variable: String, val other: String, val delta: Location) : AbstractOp(variable) {
    override fun dependsOn(): List<String> {
        return listOf(other)
    }

    override fun toString(): String {
        return "delta  : $other->($delta)->$variable"
    }
}

private class BetweenOp(variable: String, val alpha: String, val omega: String) : AbstractOp(variable) {
    override fun dependsOn(): List<String> {
        return listOf(alpha, omega)
    }

    override fun toString(): String {
        return "between: $alpha--|$variable|--$omega"
    }
}

private data class Location(val row: Int, val col: Int) {
    operator fun plus(other: Location) = Location(row + other.row, col + other.col)
    fun between(other: Location) = Location((row + other.row) / 2, (col + other.col) / 2)
    override fun toString(): String {
        return "$row,$col"
    }
}
