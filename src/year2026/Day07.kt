package year2026

import utils.Input
import utils.grid.Nav

fun main() {
    fun String.toNav(): Nav {
        val (x, y) = split(',')
        return Nav(x.toLong(), y.toLong())
    }

    val lines = Input.get(2026, 7).asLines()

    fun part1(): Any {
        val locations = mutableMapOf<String, Lazy<Nav>>()
        for (line in lines) {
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
        val coords = locations.getValue("SHOVEL").value
        return "${coords.x},${coords.y}"
    }

    fun part2(): Any {

        fun Long.gcd(b: Long): Long {
            var x = this
            var y = b

            while (y != 0L) {
                val remainder = x % y
                x = y
                y = remainder
            }

            return Math.absExact(x)
        }

        data class Equation(
            val terms: Map<String, Long>,
            val rhsX: Long,
            val rhsY: Long,
        ) {
            fun cancel(id: String, saved: Equation): Equation {
                val a = terms.getValue(id)
                val b = saved.terms.getValue(id)

                // b * this - a * saved. The coefficient for id becomes zero.
                val next = (terms.keys + saved.terms.keys).associateWith { key ->
                    b * (terms[key] ?: 0L) - a * (saved.terms[key] ?: 0L)
                }.filterValues { it != 0L }

                val x = b * rhsX - a * saved.rhsX
                val y = b * rhsY - a * saved.rhsY

                // Keep the numbers small without rounding.
                val gcd = next.values.fold(x.gcd(y)) { g, n -> g.gcd(n) }
                return if (gcd > 1L) {
                    Equation(next.mapValues { (_, n) -> n / gcd }, x / gcd, y / gcd)
                } else {
                    Equation(next, x, y)
                }
            }
        }

        fun parseEquation(line: String): Equation {
            val words = line.split(' ')
            val id = words[0]

            fun coords(token: String): Pair<Long, Long> {
                val (x, y) = token.split(',')
                return x.toLong() to y.toLong()
            }

            fun equation(x: Long, y: Long, vararg terms: Pair<String, Long>): Equation {
                val coefficients = terms
                    .groupingBy { it.first }
                    .fold(0L) { sum, (_, coefficient) -> sum + coefficient }
                    .filterValues { it != 0L }

                return Equation(coefficients, x, y)
            }

            return when (words[2]) {
                "at" -> {
                    val (x, y) = coords(words[3])
                    equation(x, y, id to 1L)
                }
                "between" ->
                    equation(0L, 0L, id to 2L, words[3] to -1L, words[5] to -1L)
                else -> {
                    require(words[3] == "from") { "Unexpected clue: $line" }
                    val (dx, dy) = coords(words[2])
                    equation(dx, dy, id to 1L, words[4] to -1L)
                }
            }
        }

        val equations = lines.map(::parseEquation)

        fun solveX(equations: List<Equation>): String {
            val saved = mutableMapOf<String, Equation>()

            for (equation in equations) {
                var row = equation
                while (row.terms.isNotEmpty()) {
                    // Use a consistent order, with X always last.
                    val id = row.terms.keys.filter { it != "X" }.minOrNull()
                    if (id == null) {
                        val c = row.terms.getValue("X")
                        check(row.rhsX % c == 0L && row.rhsY % c == 0L)
                        return "${row.rhsX / c},${row.rhsY / c}"
                    }

                    val previous = saved[id]
                    if (previous == null) {
                        saved[id] = row
                        break
                    }
                    row = row.cancel(id, previous)
                }
            }

            error("The clues don't determine X")
        }

        return solveX(equations)
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}
