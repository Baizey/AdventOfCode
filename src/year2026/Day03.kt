package year2026

import utils.*
import utils.grid.Direction
import utils.grid.Nav
import kotlin.math.min

fun main() {
    val wall = '#'
    val grid = Input.get(2026, 3).asCharGrid()

    val maxX = grid[0].lastIndex
    val maxY = grid.lastIndex

    fun part1(): Any {
        var count = 0L

        for (y in 0..maxY) {
            val maxYBox = maxY - y
            if (maxYBox < 1) continue
            for (x in 0..<maxX) {
                if (grid[y][x] != wall) continue
                val maxBox = min(maxX - x, maxYBox)
                if (maxBox < 1) continue
                val at = Nav(x, y)
                for (i in 1L..maxBox) {
                    val tmp = at.clone(Direction.east, i)
                    if (tmp.value(grid) != wall) continue
                    if (tmp.move(Direction.south, i).value(grid) != wall) continue
                    if (tmp.move(Direction.west, i).value(grid) != wall) continue
                    count++
                }
            }
        }

        return count
    }

    fun part2(): Any {
        var count = 0L
        for (y in 0..<maxY) {
            val maxYBox = maxY - y
            for (x in 0..<maxX) {
                if (grid[y][x] != wall) continue
                val maxXBox = maxX - x
                val at = Nav(x, y)
                for (deltaX in 1L..maxXBox) {
                    for (deltaY in 0L..maxYBox) {
                        val tmp = at.clone()

                        tmp.move(Direction.east, deltaX)
                        tmp.move(Direction.south, deltaY)
                        if (tmp.valueOrNull(grid) != wall) continue

                        tmp.move(Direction.south, deltaX)
                        tmp.move(Direction.west, deltaY)
                        if (tmp.valueOrNull(grid) != wall) continue

                        tmp.move(Direction.west, deltaX)
                        tmp.move(Direction.north, deltaY)
                        if (tmp.valueOrNull(grid) != wall) continue

                        count++
                    }
                }
            }
        }

        return count
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}