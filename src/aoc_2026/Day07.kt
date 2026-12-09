package aoc_2026

import aoc_util.graph.BitSetAdjacencyBasedGraph
import aoc_util.readInput2026
import java.util.*

fun main() {
    val testInput = readInput2026("Day07_test")
    val testData = parseInput(testInput)
    val testResult = find(testData)
    println("Test result: $testResult")


    val input = readInput2026("Day07")
    val data = parseInput(input)
    val resolver = Resolver(data)
    val aResult = resolver["SHOVEL"]
    println("Result: $aResult")

//    resolver.analyze()
    val relevantInstructions = resolver.instructionsFor("X")
    val graph = resolver.createGraph(relevantInstructions)

    graph.run {
        vertexIterator().forEach { v ->
            if (v.variableOf.size > 1) {
                println(v)
            }
        }
    }

    val xResult = resolver["X"]
    println("X: $xResult")
}

private class Node(
    val aliases: Set<String>,
    val alphaOf: MutableSet<BetweenOp> = HashSet(),
    val omegaOf: MutableSet<BetweenOp> = HashSet(),
    val variableOf: MutableSet<BetweenOp> = HashSet(),
    var loc: Location? = null
) {
    override fun toString(): String {
        return "Node(aliases=$aliases, alphaOf=$alphaOf, omegaOf=$omegaOf, variableOf=$variableOf, loc=$loc)"
    }
}

private class Resolver(data: InputData) {

    private val locations: MutableMap<UUID, Location> = LinkedHashMap()
    private val aliases: Map<String, UUID>
    private val reverseAliases: Map<UUID, Set<String>>
    private val remainingInstructions: List<AbstractOp>

    init {
        val aliases: MutableMap<String, Set<String>> = preProcessAliases(data)
        this.aliases = buildMap {
            aliases.values.distinct().forEach { aliasSet ->
                val id = UUID.randomUUID()
                aliasSet.forEach { variable ->
                    put(variable, id)
                }
            }
        }

        reverseAliases = buildMap {
            this@Resolver.aliases.entries.forEach { (key, value) ->
                put(value, aliases[key]!!)
            }
        }

        for ((variable, location) in data.knownLocations) {
            setLocationFor(variable, location)
        }

        // classify instructions by "can be resolved" and "cannot be resolved
        var remainingInstructions: List<AbstractOp> = data.instructions

        remainingInstructions = eliminateEquivalent(remainingInstructions)


        remainingInstructions = applyResolvables(remainingInstructions)
        var sizeBefore = remainingInstructions.size
        while (true) {
            remainingInstructions = modifyInstructions(remainingInstructions)
            remainingInstructions = applyResolvables(remainingInstructions)
            if (sizeBefore == remainingInstructions.size) {
                break
            }
            sizeBefore = remainingInstructions.size
        }

        this.remainingInstructions = remainingInstructions

    }

    fun eliminateEquivalent(instructions: List<AbstractOp>): List<AbstractOp> {
        val deltas = ArrayList<DeltaOp>()
        val distinctBetweens = ArrayList<BetweenOp>()

        fun isEquivalent(o1: BetweenOp, o2: BetweenOp): Boolean {
            if (aliases[o1.variable] != aliases[o2.variable]) {
                return false
            }
            return (aliases[o1.alpha] == aliases[o2.alpha] && aliases[o1.omega] == aliases[o2.omega]) ||
                    (aliases[o1.alpha] == aliases[o2.omega] && aliases[o1.omega] == aliases[o2.alpha])
        }

        fun isDistinct(op: BetweenOp): Boolean {
            for (otherOp in distinctBetweens) {
                if (isEquivalent(op, otherOp)) {
                    return false
                }
            }
            return true
        }

        for (op in instructions) {
            if (op is DeltaOp) {
                deltas.add(op)
            } else if (op is BetweenOp && isDistinct(op)) {
                distinctBetweens.add(op)
            }
        }
        return deltas + distinctBetweens
    }

    fun createGraph(instructions: Set<AbstractOp>): BitSetAdjacencyBasedGraph<Node> {
        val graph = BitSetAdjacencyBasedGraph<Node>()

        graph.run {
            val idToNodeMap: MutableMap<UUID, Node> = LinkedHashMap()

            for (op in instructions) {
                if (op is BetweenOp) {
                    val variable = op.variable
                    val vId = aliases[variable]!!
                    val vNode = idToNodeMap.computeIfAbsent(vId) {
                        val vNode = Node(reverseAliases[vId]!!)
                        vNode.loc = getLocationFor(variable)
                        graph.introduceVertex(vNode)
                        vNode
                    }
                    vNode.variableOf.add(op)

                    val alpha = op.alpha
                    val aId = aliases[alpha]!!
                    val aNode = idToNodeMap.computeIfAbsent(aId) {
                        val aNode = Node(reverseAliases[aId]!!)
                        aNode.loc = getLocationFor(alpha)
                        graph.introduceVertex(aNode)
                        aNode
                    }
                    aNode.alphaOf.add(op)

                    val omega = op.omega
                    val oId = aliases[omega]!!
                    val oNode = idToNodeMap.computeIfAbsent(oId) {
                        val oNode = Node(reverseAliases[oId]!!)
                        oNode.loc = getLocationFor(omega)
                        graph.introduceVertex(oNode)
                        oNode
                    }
                    oNode.omegaOf.add(op)

                    vNode.connect(aNode)
                    vNode.connect(oNode)
                }
            }
            println()
        }
        return graph
    }

    fun instructionsFor(variable: String = "X"): Set<AbstractOp> {
        val idToInstructions: MutableMap<UUID, MutableSet<AbstractOp>> = LinkedHashMap()
        fun addToMap(variable: String, op: AbstractOp) {
            val id = aliases[variable]!!
            val set = idToInstructions.computeIfAbsent(id) { HashSet() }
            set.add(op)
        }
        for (op in remainingInstructions) {
            addToMap(op.variable, op)
            for (variable in op.dependsOn()) {
                addToMap(variable, op)
            }
        }

        // the search
        val result = LinkedHashSet<AbstractOp>()

        val buffer: Queue<String> = ArrayDeque()
        val idMarker = HashSet<UUID>()
        buffer.offer(variable)
        idMarker.add(aliases[variable]!!)

        fun handleVariable(variable: String) {
            val id = aliases[variable]!!
            if (id !in idMarker) {
                buffer.offer(variable)
                idMarker.add(id)
            }
        }

        while (buffer.isNotEmpty()) {
            val current = buffer.poll()
            val currentId = aliases[current]!!
            val ins = idToInstructions[currentId]
            if (ins.isNullOrEmpty()) {
                continue
            }
            for (op in ins) {
                result.add(op)
                handleVariable(op.variable)
                op.dependsOn().forEach { handleVariable(it) }
            }
        }

        return result
    }

    fun analyze() {
        val remainingVariables: MutableSet<String> = LinkedHashSet()
        remainingInstructions.forEach { op ->
            remainingVariables.add(op.variable)
            remainingVariables.addAll(op.dependsOn())
        }

        val setVariables = remainingVariables.filter { foundLocationFor(it) }

        val instructionsWithSetVariable: List<BetweenOp> =
            remainingInstructions.asSequence()
                .filter { it is BetweenOp && it.variable in setVariables || it.dependsOn().any { it in setVariables } }
                .map { it as BetweenOp }
                .toList()

        for (op in instructionsWithSetVariable) {
            val alphaLocation = getLocationFor(op.alpha)
            val omegaLocation = getLocationFor(op.omega)
            val variableLocation = getLocationFor(op.variable)
            println(
                "${alphaLocation ?: getAllAliasesOf(op.alpha)}--${variableLocation ?: getAllAliasesOf(op.variable)}--${
                    omegaLocation ?: getAllAliasesOf(
                        op.omega
                    )
                }"
            )
        }

        // Wahrscheinlich muss man die "between"-Dinger irgendwie zusammenkleben. Da ist mir aber nicht klar, wie das funktionieren soll :-(


        println()
    }

    private fun foundLocationFor(variable: String) = aliases[variable]!! in locations

    fun getLocationFor(variable: String) = locations[aliases[variable]!!]

    fun setLocationFor(variable: String, loc: Location) {
        locations[aliases[variable]!!] = loc
    }

    private fun getAllAliasesOf(variable: String): Set<String>? = aliases[variable]?.let { reverseAliases[it] }

    private fun preProcessAliases(data: InputData): MutableMap<String, Set<String>> {
        val aliases: MutableMap<String, Set<String>> = LinkedHashMap()
        // Alias-Ermittlung
        // - alle Variablen und dependsOn sammeln und in die Alias-Map als Singleton-Set aufnehmen
        // - mehrfach durch die BetweenOps gehen und Matches ermitteln. Die Alias-Sets ergänzen.
        // - Wenn es keine neuen mehr gibt (zählen), abbrechen

        data.instructions.asSequence().forEach {
            val variable = it.variable
            if (variable !in aliases) {
                aliases[variable] = setOf(variable)
            }
            val dependsOn = it.dependsOn()
            dependsOn.forEach { d ->
                if (d !in aliases) {
                    aliases[d] = setOf(d)
                }
            }
        }

        val betweenOps: List<BetweenOp> = data.instructions.asSequence()
            .filter { it is BetweenOp }
            .map { it as BetweenOp }
            .toList()

        fun aliasesMatch(v1: String, v2: String) = aliases[v1]!! == aliases[v2]!!

        fun unite(v1: String, v2: String) {
            val newSet = aliases[v1]!!.union(aliases[v2]!!)
            aliases[v1] = newSet
            aliases[v2] = newSet
        }

        var runs = 0
        while (true) {
            var hits = 0
            for (op in betweenOps) {
                for (otherOp in betweenOps) {
                    if (aliasesMatch(op.variable, otherOp.variable)) {
                        if (aliasesMatch(op.alpha, otherOp.alpha) && !aliasesMatch(op.omega, otherOp.omega)) {
                            unite(op.omega, otherOp.omega)
                            hits += 1
                        } else if (aliasesMatch(op.alpha, otherOp.omega) && !aliasesMatch(op.omega, otherOp.alpha)) {
                            unite(op.omega, otherOp.alpha)
                            hits += 1
                        } else if (aliasesMatch(op.omega, otherOp.alpha) && !aliasesMatch(op.alpha, otherOp.omega)) {
                            unite(op.alpha, otherOp.omega)
                            hits += 1
                        } else if (aliasesMatch(op.omega, otherOp.omega) && !aliasesMatch(op.alpha, otherOp.alpha)) {
                            unite(op.alpha, otherOp.alpha)
                            hits += 1
                        }
                    }
                }
            }
            runs += 1
            if (hits == 0) {
                break
            }
        }
        return aliases
    }

    private fun modifyInstructions(instructions: List<AbstractOp>): List<AbstractOp> {
        val out = ArrayList<AbstractOp>()

        val actualInstructions = condenseBetweenOps(instructions)

        for (operation in actualInstructions) {
            if (operation is DeltaOp && foundLocationFor(operation.variable) && !foundLocationFor(operation.other)) {
                // invert delta operation
                val invertedOperation = DeltaOp(operation.other, operation.variable, operation.delta.invert())
                out.add(invertedOperation)
            } else if (operation is BetweenOp && foundLocationFor(operation.variable)) {
                val variableLocation: Location = getLocationFor(operation.variable)!!
                if (!foundLocationFor(operation.alpha) && foundLocationFor(operation.omega)) {
                    val omegaLocation: Location = getLocationFor(operation.omega)!!
                    // omega to variable is the same as variable to alpha because variable is in the middle of both
                    val delta =
                        Location(omegaLocation.row - variableLocation.row, omegaLocation.col - variableLocation.col)
                    val deltaOperation = DeltaOp(operation.alpha, operation.variable, delta)
                    out.add(deltaOperation)
                } else if (!foundLocationFor(operation.omega) && foundLocationFor(operation.alpha)) {
                    val alphaLocation: Location = getLocationFor(operation.alpha)!!
                    // alpha to variable is the same as variable to omega because variable is in the middle of both
                    val delta =
                        Location(alphaLocation.row - variableLocation.row, alphaLocation.col - variableLocation.col)
                    val deltaOperation = DeltaOp(operation.omega, operation.variable, delta)
                    out.add(deltaOperation)
                } else {
                    // if we cannot modify it (yet), we keep it as it is
                    out.add(operation)
                }
            } else {
                // if we cannot modify it (yet), we keep it as it is
                out.add(operation)
            }
        }

        return out
    }

    private fun condenseBetweenOps(instructions: List<AbstractOp>): List<AbstractOp> {
        val out = ArrayList<AbstractOp>()

        val completelyUnknownBetweenOps = ArrayList<BetweenOp>()
        val variableKnownBetweenOps = ArrayList<BetweenOp>()
        val betweenOps = ArrayList<BetweenOp>()

        // TODO: search for delta ops that cover one side of between ops, invert it and put it at the other side
        // TODO: define "equivalence" for delta op for avoiding logical duplicates
        val deltaOps = ArrayList<DeltaOp>()

        for (operation in instructions) {
            if (operation is BetweenOp) {
                if (!foundLocationFor(operation.alpha) && !foundLocationFor(operation.omega)) {
                    if (foundLocationFor(operation.variable)) {
                        variableKnownBetweenOps.add(operation)
                    } else {
                        completelyUnknownBetweenOps.add(operation)
                    }
                }
                betweenOps.add(operation)
            } else if (operation is DeltaOp) {
                deltaOps.add(operation)
            }
            out.add(operation)
        }

        for (vOp in variableKnownBetweenOps) {
            val vLocation = getLocationFor(vOp.variable)!!
            val vDependsOn = vOp.dependsOn().toSet()
            for (cOp in completelyUnknownBetweenOps) {
                if (vDependsOn.containsAll(cOp.dependsOn())) {
                    // we resolve the cOp's variable
                    setLocationFor(cOp.variable, vLocation)
                }
            }
        }

        return out
    }

    private fun applyResolvables(instructions: List<AbstractOp>): List<AbstractOp> {
        var remainingInstructions: List<AbstractOp> = instructions
        var remainingAmountBefore = remainingInstructions.size

        fun resolveSingle(operation: AbstractOp) {
            if (operation is DeltaOp) {
                val deltaLocation = getLocationFor(operation.other) ?: error("Location not found")
                val searchForLocation = deltaLocation + operation.delta
                setLocationFor(operation.variable, searchForLocation)
            } else if (operation is BetweenOp) {
                val firstLocation = getLocationFor(operation.alpha) ?: error("Location not found")
                val secondLocation = getLocationFor(operation.omega) ?: error("Location not found")
                val searchForLocation = firstLocation.between(secondLocation)
                setLocationFor(operation.variable, searchForLocation)
            }
        }

        while (true) {
            val (resolvable, unresovable) = separateInstructions(remainingInstructions)
            if (unresovable.size == remainingAmountBefore) {
                break
            }
            resolvable.forEach { operation -> resolveSingle(operation) }
            remainingInstructions = unresovable
            remainingAmountBefore = remainingInstructions.size
        }
        return remainingInstructions
    }

    private fun separateInstructions(instructions: List<AbstractOp>): Pair<List<AbstractOp>, List<AbstractOp>> {
        val resolvable = ArrayList<AbstractOp>()
        val unresolvable = ArrayList<AbstractOp>()

        for (instruction in instructions) {
            if (instruction.dependsOn().all { foundLocationFor(it) }) {
                resolvable.add(instruction)
            } else {
                unresolvable.add(instruction)
            }
        }

        return Pair(resolvable, unresolvable)
    }

    operator fun get(what: String) = locations[aliases[what]]

//    fun resolve(what: String): Location? {
//
//        val stack: Deque<String> = ArrayDeque()
//        stack.push(what)
//
//        // resolve loop
//        while (stack.isNotEmpty()) {
//            val searchFor = stack.peek()
//            val found = locations[searchFor]
//            if (found != null) {
//                stack.pop()
//            } else {
//                val instruction: AbstractOp = instructions[searchFor] ?: error("Instructions not found")
//                val dependsOn = instruction.dependsOn()
//                var compute = true
//                for (other in dependsOn) {
//                    if (other !in locations) {
//                        compute = false
//                        stack.push(other)
//                    }
//                }
//                if (compute) {
//                    when (instruction) {
//                        is DeltaOp -> {
//                            val deltaLocation = locations[dependsOn[0]] ?: error("Location not found")
//                            val searchForLocation = deltaLocation + instruction.delta
//                            locations[searchFor] = searchForLocation
//                            instructions.remove(searchFor)
//                            stack.pop()
//                        }
//
//                        is BetweenOp -> {
//                            val firstLocation = locations[dependsOn[0]] ?: error("Location not found")
//                            val secondLocation = locations[dependsOn[1]] ?: error("Location not found")
//                            val searchForLocation = firstLocation.between(secondLocation)
//                            locations[searchFor] = searchForLocation
//                            instructions.remove(searchFor)
//                            stack.pop()
//                        }
//
//                        else -> {
//                            error("Instruction not found")
//                        }
//                    }
//                }
//            }
//        }
//        return locations[what]
//    }
}

private data class InputData(
    val knownLocations: Map<String, Location>,
    val instructions: List<AbstractOp>
)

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
        return "delta  : $other->($delta)->|$variable|"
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
    fun invert(): Location = Location(-row, -col)
    override fun toString(): String {
        return "($row,$col)"
    }
}
