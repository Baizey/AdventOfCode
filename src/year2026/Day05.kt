package year2026

import utils.*

fun main() {
    val input = Input.get(2026, 5).asString().trim()

    val buttons: List<(Long) -> Long> = input
        .split(Regex("\\s+")).map { it.trim() }
        .map { it.substring(1, it.length - 1) }
        .map { line ->
            if (line[0] == '*') {
                val value = line.substring(1).toLong()
                return@map { it * value }
            } else if (line[0] == '/') {
                val value = line.substring(1).toLong()
                return@map { it / value }
            } else if (line == "bksp") {
                return@map { it / 10L }
            } else if (line == "oct") {
                return@map { it.toString(8).toLong() }
            } else if (line.contains("->")) {
                val a = line.substring(0, line.indexOf("-"))
                val b = line.substring(line.indexOf(">") + 1)
                return@map { it.toString().replace(a, b).toLong() }
            } else {
                val value = line.toLong()
                return@map { it * 10 + value }
            }
        }

    data class State<T>(val step: Long, val value: T)

    fun <T> bfs(
        start: T,
        actions: List<(T) -> T>,
        limiter: (State<T>) -> Boolean = { false },
    ): Set<T> {
        val seen = mutableSetOf<T>()
        val frontier = ArrayDeque<State<T>>()
        frontier.add(State(0, start))
        seen.add(start)
        while (frontier.isNotEmpty()) {
            val current = frontier.removeFirst()
            actions.forEach { action ->
                val next = action(current.value)
                if (!seen.contains(next)) {
                    val newState = State(current.step + 1, next)
                    if (limiter(newState)) return@forEach
                    seen.add(next)
                    frontier.addLast(newState)
                }
            }
        }
        return seen
    }

    fun part1(): Any {
        return bfs(0L, buttons) { it.step > 3 }.sum()
    }

    fun part2(): Any {
        return bfs(0L, buttons) { it.value > 9999 }.sum()
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}