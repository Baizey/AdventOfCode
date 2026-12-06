package year2026

import utils.*
import utils.grid.Nav
import kotlin.collections.mutableSetOf

fun main() {
    data class Node(val id: Long, val edges: MutableSet<Long>)

    val lines = Input.get(2026, 6).asLines()
        .map { line ->
            val parts = line.split("-")
            val id = parts[0].toLong()
            val edges = parts[1].split(",").map { it.toLong() }.toMutableSet()
            Node(id, edges)
        }
    val sharedGraph = lines.associateBy { it.id }.toMutableMap()
    sharedGraph.values.toList().forEach { node ->
        node.edges.forEach { edge ->
            sharedGraph.computeIfAbsent(edge) { Node(edge, mutableSetOf()) }
            sharedGraph[edge]!!.edges.add(node.id)
        }
    }
    fun part1(): Any {
        val graph = sharedGraph.mapValues { (_, node) ->
            node.copy(edges = node.edges.toMutableSet())
        }.toMutableMap()
        while (graph.size > 1) {
            val max = graph.values.maxOfOrNull { it.edges.size }
            val removing = graph.values.filter { node -> node.edges.size != max }.toList()
            removing.forEach { (id, edges) ->
                edges.forEach { edge -> graph[edge]?.edges?.remove(id) }
                graph.remove(id)
            }
        }
        return graph.map { it.key }.first()
    }

    fun part2(): Any {
        val target = 2026L
        val anchors = mapOf(1L to (47 to 30), 2L to (29 to 59), 3L to (56 to 35))
        fun distancesFrom(start: Long): Map<Long, Int> {
            val distances = mutableMapOf(start to 0)
            val frontier = ArrayDeque<Long>()
            frontier.addLast(start)
            while (frontier.isNotEmpty()) {
                val id = frontier.removeFirst()
                val nextDistance = distances.getValue(id) + 1
                for (neighbor in sharedGraph.getValue(id).edges) {
                    if (distances.putIfAbsent(neighbor, nextDistance) == null) {
                        frontier.addLast(neighbor)
                    }
                }
            }
            return distances
        }

        val corners = sharedGraph.values.filter { it.edges.size == 2 }.map { it.id }

        val fromA = distancesFrom(corners.first())
        val cornerB = corners.drop(1).minBy { fromA.getValue(it) }
        val side = fromA.getValue(cornerB)
        val fromB = distancesFrom(cornerB)

        fun localPosition(id: Long): Pair<Int, Int> {
            val a = fromA.getValue(id)
            val b = fromB.getValue(id)
            // From adjacent corners: a = x + y, b = (side - x) + y.
            return (a - b + side) / 2 to (a + b - side) / 2
        }

        val positions = (anchors.keys + target).associateWith(::localPosition)
        val (localOriginX, localOriginY) = positions.getValue(1L)
        val (originX, originY) = anchors.getValue(1L)
        val signs = listOf(-1, 1)
        val matches = buildList {
            for (swapAxes in listOf(false, true)) {
                for (xSign in signs) for (ySign in signs) {
                    fun place(id: Long): Pair<Int, Int> {
                        val (x, y) = positions.getValue(id)
                        val dx = x - localOriginX
                        val dy = y - localOriginY
                        return (originX + xSign * (if (swapAxes) dy else dx)) to
                                (originY + ySign * (if (swapAxes) dx else dy))
                    }

                    if (anchors.all { (id, coordinates) -> place(id) == coordinates }) {
                        add(place(target))
                    }
                }
            }
        }
        val (x, y) = matches.single()
        return "$x,$y"
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}