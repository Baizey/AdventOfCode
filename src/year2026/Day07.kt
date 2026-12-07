package year2026

import utils.Input
import utils.grid.Nav

fun main() {
    fun String.toNav(): Nav {
        val (x, y) = split(',')
        return Nav(x.toLong(), y.toLong())
    }

    val locations = mutableMapOf<String, Lazy<Nav>>()
    for (line in Input.get(2026, 7).asLines()) {
        val words = line.split(' ')
        val id = words.first()
        locations[id] = when {
            words[2] == "at" -> {
                val coords = words.last().toNav()
                lazy { coords }
            }
            words[2] == "between" -> {
                val first = words[3]
                val second = words.last()
                lazy {
                    val a = locations.getValue(first).value
                    val b = locations.getValue(second).value
                    Nav((a.x + b.x) / 2, (a.y + b.y) / 2)
                }
            }
            words[3] == "from" -> {
                val offset = words[2].toNav()
                val reference = words.last()
                lazy { locations.getValue(reference).value + offset }
            }
            else -> error("Unexpected line: $line")
        }
    }

    fun part1(): Any {
        val coords = locations.getValue("SHOVEL").value
        return "${coords.x},${coords.y}"
    }

    fun part2(): Any {
        return 0
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}
