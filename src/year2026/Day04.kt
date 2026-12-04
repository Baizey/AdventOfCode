package year2026

import utils.Input
import kotlin.math.max

fun main() {
    val lines = Input.get(2026, 4).asLines()
    val joker = '?'

    fun isInvalid(chunks: List<String>, size: Int): Boolean {
        for (i in 0..<size) {
            val hasIssue = chunks.asSequence()
                .mapNotNull { it.getOrNull(i) }
                .filter { it != joker }
                .distinct()
                .drop(1)
                .any()
            if (hasIssue) return true
        }
        return false
    }

    fun solveLine(line: String): Int {
        val min = max(1, line.replace("?", "").chars().distinct().count()).toInt()
        val max = line.length
        for (size in min..max) {
            if (isInvalid(line.chunked(size), size)) continue
            else return size
        }
        return line.length
    }

    fun part1(): Any {
        return lines.sumOf(::solveLine)
    }

    fun part2(): Any {
        return solveLine(lines.joinToString(separator = ""))
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}