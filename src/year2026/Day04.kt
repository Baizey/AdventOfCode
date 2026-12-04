package year2026

import utils.*
import kotlin.collections.map
import kotlin.math.max

fun main() {
    val input = Input.get(2026, 4).asLines()
    val joker = '?'

    fun part1(): Any {
        return input.map { line ->
            val min = max(1, line.replace("?", "").chars().distinct().count()).toInt()
            val max = line.length
            for (size in min..max) {
                var isInvalid = false
                val chunks = line.chunked(size)
                for (i in 0..size) {
                    val hasIssue = chunks
                        .filter { it.length > i && it[i] != joker }
                        .map { it[i] }
                        .distinct()
                        .count() > 1
                    if (hasIssue) {
                        isInvalid = true
                        break
                    }
                }
                if (isInvalid) continue
                return@map size
            }
            line.length
        }.sum()
    }

    fun part2(): Any {
        val line = input.joinToString(separator = "")
        val min = max(1, line.replace("?", "").chars().distinct().count()).toInt()
        val max = line.length
        for (size in min..max) {
            var isInvalid = false
            val chunks = line.chunked(size)
            for (i in 0..size) {
                val hasIssue = chunks
                    .filter { it.length > i && it[i] != joker }
                    .map { it[i] }
                    .distinct()
                    .count() > 1
                if (hasIssue) {
                    isInvalid = true
                    break
                }
            }
            if (isInvalid) continue
            return size
        }
        return line.length
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}