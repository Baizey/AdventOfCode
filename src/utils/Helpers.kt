package utils

import utils.Input.submit
import utils.grid.Bounds
import utils.grid.Nav
import utils.grid.NavBound

object Helpers {
    fun Any.println(level: Int? = null) = if (level != null) submit(level) else println(this)

    fun <T> Iterable<T>.countItems(): Map<T, Long> {
        val map = mutableMapOf<T, Long>()
        this.forEach { map.compute(it) { _, v -> (v ?: 0) + 1 } }
        return map
    }

    fun <T> List<MutableList<T>>.eachPoint(lambda: (it: NavBound<T>) -> Unit) {
        val maxX = this[0].lastIndex
        val maxY = this.lastIndex
        for (y in 0..maxY) {
            for (x in 0..maxX) {
                lambda(NavBound(x, y, this))
            }
        }
    }

    fun Bounds.eachPoint(lambda: (it: Nav) -> Unit) {
        for (y in minY..maxY) {
            for (x in minX..maxX) {
                lambda(Nav(x, y))
            }
        }
    }

    fun <T> List<List<T>>.splitBy(splitBy: (List<T>) -> Boolean): List<List<List<T>>> {
        val result = mutableListOf<List<List<T>>>()
        var tmp = mutableListOf<List<T>>()
        this.forEach {
            if (splitBy(it)) {
                result.add(tmp)
                tmp = mutableListOf()
            } else tmp.add(it)
        }
        if (tmp.isNotEmpty()) result.add(tmp)
        return result
    }

    fun <T> List<List<T>>.clone() = map { line -> line.map { it }.toMutableList() }
    fun <T> List<List<T>>.display() = joinToString(separator = "\n") { it.joinToString(separator = "") }.println()

    fun <T> List<List<T>>.surround(symbol: T): List<MutableList<T>> {
        val top = listOf(List(this[0].size + 2) { symbol })
        val middle = map { line -> listOf(symbol) + line + listOf(symbol) }
        val bottom = listOf(List(this[0].size + 2) { symbol })
        return (top + middle + bottom).map { it.toMutableList() }
    }

    fun <T> List<List<T>>.findExact(filter: (T) -> Boolean): Nav? {
        val maxY = this.lastIndex
        val maxX = this[0].lastIndex
        for (y in 0..maxY)
            for (x in 0..maxX)
                if (filter(this[y][x])) return Nav(x, y)
        return null
    }

    fun <T> List<List<T>>.findMatches(filter: (T) -> Boolean): List<Nav> {
        val result = mutableListOf<Nav>()
        val maxY = this.lastIndex
        val maxX = this[0].lastIndex
        for (y in 0..maxY)
            for (x in 0..maxX)
                if (filter(this[y][x]))
                    result.add(Nav(x, y))
        return result
    }

    fun <T> List<List<T>>.groupMatches(filter: (T) -> Boolean = { false }): Map<T, List<Nav>> {
        val result = mutableMapOf<T, MutableList<Nav>>()
        val maxY = this.lastIndex
        val maxX = this[0].lastIndex
        for (y in 0..maxY)
            for (x in 0..maxX)
                if (filter(this[y][x]))
                    result.computeIfAbsent(this[y][x]) { mutableListOf() }.add(Nav(x, y))
        return result
    }
}