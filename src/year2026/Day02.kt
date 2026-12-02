package year2026

import utils.*
import kotlin.math.abs

fun main() {
    val input = Input.get(2026, 2).asString()

    val order = "roygbv"

    val map = mutableMapOf<Char, MutableMap<Char, Long>>()
    order.chars().forEach {
        val fromChar = it.toChar()
        val fromIndex = order.indexOf(fromChar)
        for (toIndex in order.indices) {
            val toChar = order[toIndex]
            var dist = toIndex - fromIndex
            if (dist <= 0) dist += order.length
            map.computeIfAbsent(fromChar) { mutableMapOf() }[toChar] = dist.toLong()
        }
    }

    fun part1(): Any {
        var at = order[0]
        var sum = 0L
        input.chars().forEach {
            val next = it.toChar()
            sum += map[at]?.get(next) ?: 0L
            at = next
        }
        return sum
    }

    fun part2(): Any {
        val count = mutableMapOf<Char, Long>()
        input.chars().forEach { count.compute(it.toChar()) { _, v -> (v ?: 0) + 1 } }

        var at = 0
        var prev = 0
        var sum = 0L
        do {
            var c = count[order[at]]
            if (c != null) {
                if (at != prev) {
                    sum += map[order[prev]]?.get(order[at]) ?: 0L
                    c--
                }
                sum += order.length * c
                prev = at
            }
            if (at == 0) at = order.lastIndex else at--
        } while (at != 0)

        return sum
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}