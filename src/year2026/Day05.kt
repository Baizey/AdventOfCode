package year2026

import utils.*

fun main() {
    val input = Input.get(2026, 5).asString().trim()

    abstract class Button {
        abstract fun apply(state: Long): Long
    }

    class Append(val value: Long) : Button() {
        override fun apply(state: Long) = state * 10 + value
    }

    class Mul(val value: Long) : Button() {
        override fun apply(state: Long) = state * value
    }

    class Div(val value: Long) : Button() {
        override fun apply(state: Long) = state / value
    }

    class Oct : Button() {
        override fun apply(state: Long) = state.toString(8).toLong()
    }

    class Bksp : Button() {
        override fun apply(state: Long) = state / 10
    }

    class Replace(val from: String, val to: String) : Button() {
        override fun apply(state: Long) = state.toString().replace(from, to).toLong()
    }

    val buttons: List<Button> = input
        .split(Regex("\\s+")).map { it.trim() }
        .map { it.substring(1, it.length - 1) }
        .map {
            if (it[0] == '*') Mul(it.substring(1).toLong())
            else if (it[0] == '/') Div(it.substring(1).toLong())
            else if (it == "bksp") Bksp()
            else if (it == "oct") Oct()
            else if (it.contains("->")) Replace(it.substring(0, it.indexOf("-")), it.substring(it.indexOf(">") + 1))
            else Append(it.toLong())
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
        return bfs(0L, buttons.map { button -> { button.apply(it) } }) { it.step > 3 }.sum()
    }

    fun part2(): Any {
        return bfs(0L, buttons.map { button -> { button.apply(it) } }) { it.value > 9999 }.sum()
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}