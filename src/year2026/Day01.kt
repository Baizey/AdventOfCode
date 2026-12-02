package year2026
import utils.*
import utils.Helpers.countItems

fun main() {
    val input = Input.get(2026, 1)
    val ids = input.asLongLines().flatten()
    val count = ids.countItems()
    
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