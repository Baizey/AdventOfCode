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
        val light1 = Nav(47, 30)
        val light2 = Nav(29, 59)

        fun distancesFrom(start: Long): Map<Long, Long> {
            val distances = mutableMapOf(start to 0L)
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
        val fromCorner = distancesFrom(corners.first())
        val otherCorners = corners.drop(1)
        val side = otherCorners.minOf { fromCorner.getValue(it) }
        val adjacent = otherCorners.filter { fromCorner.getValue(it) == side }

        val targetShiftByAnchorShift = adjacent.associate { neighbor ->
            val fromNeighbor = distancesFrom(neighbor)
            fun offset(id: Long) = (fromCorner.getValue(id) + fromNeighbor.getValue(id) - side) / 2
            val origin = offset(1L)
            (offset(2L) - origin) to (offset(target) - origin)
        }

        fun coordinate(first: Long, second: Long): Long {
            val shift = second - first
            return first + (targetShiftByAnchorShift[shift] ?: -targetShiftByAnchorShift.getValue(-shift))
        }

        return "${coordinate(light1.x, light2.x)},${coordinate(light1.y, light2.y)}"
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}