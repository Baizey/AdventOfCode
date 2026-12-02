package year2026
import utils.*

fun main() {
    val input = Input.get(2026, 1)
    val ids = input.asLongLines().flatten()
    val count = mutableMapOf<Long, Long>()
    ids.forEach { id -> count.compute(id) { _, v -> if (v == null) 1 else v + 1 } }
    
    fun part1(): Any {
        val order = count.toList().sortedByDescending { it.second }
        return order[0].first * order[1].first * order[2].first
    }
    fun part2(): Any {
        val order = count.toList().sortedBy { it.second }
        return order[0].first * order[1].first * order[2].first
    }
    
    println("Part 1: " + part1())
    println("Part 2: " + part2())
}