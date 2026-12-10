package year2026

import utils.*
import utils.Helpers.findMatches
import utils.grid.FixedNav
import utils.grid.NavBound

fun main() {
    val input = Input.get(2026, 10).asCharGrid()
    val grids: List<MutableList<MutableList<Char>>> = buildList {
        var rows = mutableListOf<MutableList<Char>>()
        for (row in input) {
            if (row.isNotEmpty()) {
                rows.add(row)
            } else {
                add(rows)
                rows = mutableListOf()
            }
        }
        if (rows.isNotEmpty()) add(rows)
    }

    val wall = '#'
    val free = '.'
    val robot = '@'
    val goal = 'S'

    fun part1(): Any {
        return grids.map { grid ->
            val robots = grid.findMatches { it == robot }.map { NavBound(it.x, it.y, grid) }
            val goals = grid.findMatches { it == goal }.map { it.fixed() }.toSet()
            data class State(val step: Long, val at: NavBound<Char>)
            fun bfs(start: NavBound<Char>, goals: Set<FixedNav>): Long {
                val frontier = ArrayDeque<State>()
                val visited = mutableSetOf<FixedNav>()
                frontier.add(State(0, start))
                while (frontier.isNotEmpty()) {
                    val current = frontier.removeFirst()
                    current.at.xyDirs()
                        .filter { it.isInBound() && it.value() != wall }
                        .filter { visited.add(it.fixed()) }
                        .forEach {
                            if (goals.contains(it.fixed())) return current.step + 1L
                            frontier.addLast(State(current.step + 1L, it))
                        }
                }
                throw IllegalStateException("Unreachable")
            }
            robots.sumOf { bfs(it, goals) }
        }.reduce { a, b -> if (a == 0L) b else a * b }
    }

    fun part2(): Any {
        return 0
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}