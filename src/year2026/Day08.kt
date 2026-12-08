package year2026

import utils.*
import kotlin.math.sqrt

fun main() {
    val input = Input.get(2026, 8).asLines().map { it.split(":")[1].trim() }
    val seed = input[0]
    val rawStart = input[1].toInt() - 1
    val length = input[2].toInt()

    fun part1(): Any {
        var l = 1
        var at = 0
        var result = seed
        while (result.length < rawStart + length) {
            result += result.substring(at, at + l).reversed()
            at++
            l++
        }
        return result.substring(rawStart, rawStart + length)
    }

    fun part2(): Any {
        val start = rawStart + 100_000_000_000_000L
        fun triangular(n: Long) = n * (n + 1) / 2

        fun charAt(needle: Long): Char {
            var at = needle
            while (at >= seed.length) {
                val q = at - seed.length
                // k*(k + 1)/2 <= q
                // isolated for k.
                // k <= (sqrt(8 * q + 1) + 1) / 2
                var step = (sqrt(8.0 * q + 1).toLong() + 1) / 2

                // Rounding is a cruel mistress
                if (q < triangular(step - 1)) step--
                else if (q >= triangular(step)) step++

                val offset = q - triangular(step - 1)
                at = 2 * step - 2 - offset
            }
            return seed[at.toInt()]
        }

        return buildString(length) { repeat(length) { append(charAt(start + it)) } }
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}