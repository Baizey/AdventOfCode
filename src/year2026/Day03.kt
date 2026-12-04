package year2026

import utils.Helpers.eachPoint
import utils.Input
import utils.grid.Bounds
import utils.grid.Direction
import kotlin.math.min

fun main() {
    val wall = '#'
    val grid = Input.get(2026, 3).asCharGrid()

    val maxX = grid[0].lastIndex
    val maxY = grid.lastIndex

    fun part1(): Any {
        var count = 0L

        grid.eachPoint { at ->
            if (at.value(grid) != wall) return@eachPoint
            Bounds(1, min(maxX - at.x, maxY - at.y), 0, 0).eachPoint {
                val tmp = at.clone(Direction.east, it.x)
                if (tmp.value(grid) != wall) return@eachPoint
                if (tmp.move(Direction.south, it.x).value(grid) != wall) return@eachPoint
                if (tmp.move(Direction.west, it.x).value(grid) != wall) return@eachPoint
                count++
            }
        }

        return count
    }

    fun part2(): Any {
        var count = 0L

        grid.eachPoint { at ->
            if (at.value(grid) != wall) return@eachPoint
            Bounds(1, maxX - at.x, 0, maxY - at.y).eachPoint {
                val tmp = at.clone()
                tmp.move(Direction.east, it.x).move(Direction.south, it.y)
                if (tmp.valueOrNull(grid) != wall) return@eachPoint
                tmp.move(Direction.south, it.x).move(Direction.west, it.y)
                if (tmp.valueOrNull(grid) != wall) return@eachPoint
                tmp.move(Direction.west, it.x).move(Direction.north, it.y)
                if (tmp.valueOrNull(grid) != wall) return@eachPoint
                count++
            }
        }

        return count
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}