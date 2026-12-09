@file:Suppress("LocalVariableName", "UnnecessaryVariable")

package year2026

import utils.Helpers.display
import utils.Helpers.eachPoint
import utils.Input
import utils.grid.Direction.east
import utils.grid.Direction.north
import utils.grid.Direction.south
import utils.grid.NavBound

fun main() {
    val input = Input.get(2026, 9)
    val grid = input.asCharGrid()

    val broken = '#'
    val unknown = '.'

    val up_down = '|'
    val down_up = up_down

    val up_right = 'L'
    val right_up = up_right

    val up_left = 'J'
    val left_up = up_left

    val left_right = '-'
    val right_left = left_right

    val left_down = '7'
    val down_left = left_down

    val down_right = 'F'
    val right_down = down_right

    fun NavBound<Char>.isConnectingToMe(other: NavBound<Char>): Boolean {
        if (other.isNotInBound()) return false
        return if (other.x == x + 1L) {
            when (other.value()) {
                left_up, left_right, left_down -> true
                else -> false
            }
        } else if (other.x == x - 1L) {
            when (other.value()) {
                right_up, right_left, right_down -> true
                else -> false
            }
        } else if (other.y == y + 1L) {
            when (other.value()) {
                up_left, up_right, up_down -> true
                else -> false
            }
        } else if (other.y == y - 1L) {
            when (other.value()) {
                down_right, down_up, down_left -> true
                else -> false
            }
        } else throw RuntimeException()
    }

    fun NavBound<Char>.setValue(north: Boolean, south: Boolean, east: Boolean) {
        if (north)
            if (south) setValue(up_down)
            else if (east) setValue(up_right)
            else setValue(up_left)
        else if (south)
            if (east) setValue(down_right)
            else setValue(left_down)
        else setValue(left_right)
    }

    fun NavBound<Char>.trySet(): Boolean {
        if (isNotInBound() || value() != unknown) return false
        val neighbors = xyDirs()
            .filter { it.isInBound() && it.value() != broken }
            .filter { it.value() == unknown || isConnectingToMe(it) }
        val connected = neighbors.count { isConnectingToMe(it) }
        if (neighbors.size != 2 && neighbors.count { isConnectingToMe(it) } != 2) {
            return false
        }

        if (connected == 2) {
            val north = isConnectingToMe(clone(north, 1))
            val south = isConnectingToMe(clone(south, 1))
            val east = isConnectingToMe(clone(east, 1))
            setValue(north, south, east)
        } else {
            val n = clone(north, 1)
            val s = clone(south, 1)
            val e = clone(east, 1)
            val north = isConnectingToMe(n) || n.valueOrNull() == unknown
            val south = isConnectingToMe(s) || s.valueOrNull() == unknown
            val east = isConnectingToMe(e) || e.valueOrNull() == unknown
            setValue(north, south, east)
        }


        return true
    }

    fun sum(): Long {
        var sum = 0L
        grid.eachPoint {
            val variant = when (it.value()) {
                up_down -> 2
                left_right -> 3
                down_right -> 5
                left_down -> 7
                up_right -> 11
                up_left -> 13
                else -> 0
            }
            sum += variant * (1L + it.y + 1000L * it.x)
        }
        return sum
    }

    fun part1(): Any {
        val frontier = ArrayDeque<NavBound<Char>>()
        grid.eachPoint { at ->
            if (at.value() != unknown) return@eachPoint
            if (at.trySet()) {
                at.xyDirs()
                    .filter { it.isInBound() && it.value() != broken }
                    .forEach { frontier.addLast(it) }
                return@eachPoint
            }
        }
        while (frontier.isNotEmpty()) {
            val at = frontier.removeLast()
            if (at.trySet()) at.xyDirs().forEach { frontier.add(it) }
        }
        return sum()
    }




    fun part2(): Any {



        return sum()
    }

    println("Part 1: " + part1())
    println("Part 2: " + part2())
}