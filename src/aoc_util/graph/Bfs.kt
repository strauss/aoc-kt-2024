package aoc_util.graph

import de.dreamcube.hornet_queen.map.HashTableBasedMapBuilder
import de.dreamcube.hornet_queen.set.PrimitiveIntSetB
import java.util.*

class Bfs<V>(val graph: BitSetAdjacencyBasedGraph<V>) {

    private val blankVisitor = object : BfsVisitor<V>(this) {}

    val parent: MutableMap<Int, Int> = HashTableBasedMapBuilder.useIntKey().useIntValue().create()
    val marker = PrimitiveIntSetB()

    var num: Int = 0

    fun execute(v: V, visitor: BfsVisitor<V> = blankVisitor) {
        graph.run {
            val queue: Queue<V> = ArrayDeque()
            queue.offer(v)
            while (queue.isNotEmpty()) {
                val c = queue.poll()
                val cId = c.getId()
                num += 1
                marker.add(cId)
                visitor.visitVertex(v)

                for (a in c.adjacencies()) {
                    val aId = a.getId()
                    visitor.visitEdge(c, a)
                    if (aId !in marker) {
                        parent[aId] = cId
                        visitor.visitTreeEdge(c, a)
                        queue.offer(a)
                    } else {
                        visitor.visitFrond(c, a)
                    }
                }

                visitor.leaveVertex(v)
            }

        }
    }

    abstract class BfsVisitor<V>(val bfs: Bfs<V>) {

        open fun visitVertex(vertex: V) {
            // Default empty implementation
        }

        open fun leaveVertex(vertex: V) {
            // Default empty implementation
        }

        open fun visitEdge(from: V, to: V) {
            // Default empty implementation
        }

        open fun visitTreeEdge(from: V, to: V) {
            // Default empty implementation
        }

        open fun visitFrond(from: V, to: V) {
            // Default empty implementation
        }

    }
}