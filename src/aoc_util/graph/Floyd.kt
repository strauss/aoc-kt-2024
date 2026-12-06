package aoc_util.graph

import java.io.Serializable

class Floyd<V>(val graph: BitSetAdjacencyBasedGraph<V>) {
    private val distances: Array<LongArray> =
        Array(graph.countVertices()) { LongArray(graph.countVertices()) { _ -> Integer.MAX_VALUE.toLong() } }
    private val successors: Array<IntArray> =
        Array(graph.countVertices()) { IntArray(graph.countVertices()) { _ -> -1 } }
    val result: FloydResult
        get() = FloydResult(distances, successors)

    fun execute() {
        graph.run {
            val vertexList = vertexIterator().asSequence().toList()

            for (v in vertexList) {
                val vId = v.getId()
                distances[vId][vId] = 0
            }

            getEdges().forEach { edge ->
                distances[edge.alpha.getId()][edge.omega.getId()] = 1
                successors[edge.alpha.getId()][edge.omega.getId()] = edge.omega.getId()
                if (!directed) { // TODO: this should not be required!!!
                    distances[edge.omega.getId()][edge.alpha.getId()] = 1
                    successors[edge.omega.getId()][edge.alpha.getId()] = edge.alpha.getId()
                }
            }

            for (v in vertexList) {
                val vId = v.getId()
                val rowV = distances[vId]

                for (u in vertexList) {
                    val uId = u.getId()
                    val rowU = distances[uId]

                    for (w in vertexList) {
                        val wId = w.getId()

                        val newDistanceFromUtoW: Long = rowU[vId] + rowV[wId]
                        if (rowU[wId] > newDistanceFromUtoW) {
                            rowU[wId] = newDistanceFromUtoW
                            successors[uId][wId] = successors[uId][vId]
                        }

                    }
                }
            }
        }
    }

    class FloydResult(val distances: Array<LongArray>, val successors: Array<IntArray>) : Serializable {
        fun <V> biggestDistances(graph: BitSetAdjacencyBasedGraph<V>): Map<V, Long> {
            val out = LinkedHashMap<V, Long>()
            graph.run {
                for (v in vertexIterator()) {
                    out[v] = distances[v.getId()].max()
                }
            }
            return out
        }
    }

}