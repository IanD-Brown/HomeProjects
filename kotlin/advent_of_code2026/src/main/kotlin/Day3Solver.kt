package org.idb

import java.util.SortedSet

private data class Point(val row: Int, val col: Int)

private class Grid {
    var rows = listOf<SortedSet<Int>>()

    fun load(lines: Sequence<String>) {
        rows =
            lines.map { line -> line.indices.filter { line[it] == '#' }.toSortedSet() }
                .toList()
    }

    fun findPoint2s(point1: Point, row: Int): SortedSet<Int> {
        val tail = rows[row].tailSet(point1.col).toSortedSet()

        tail.remove(point1.col)

        return tail
    }

    /*
     Given a simple grid like:
     .#...
     ....#
     .....
     #....
     ...#.
     point1 = 0/1
     point2 = 1/4
     need 3/1
     and 4/3
     something like
     point3 = point2.row + colDelta / point2.col - rowDelta
     point4 = point1.row + colDelta / point1.col - rowDelta
     */
    fun isRect(point1: Point, point2: Point): Boolean {
        val rowDelta = point2.row - point1.row
        val colDelta = point2.col - point1.col
        val point3 = Point(point2.row + colDelta, point2.col - rowDelta)
        val point4 = Point(point1.row + colDelta, point1.col - rowDelta)

        return valid(point3) && valid(point4)
    }

    fun valid(point: Point): Boolean = rows.indices.contains(point.row) && rows[point.row].contains(point.col)
}

class Day3Solver : DaySolver<Long, Long>(3) {
    private val grid = Grid()

    override fun loadData(lines : Sequence<String>) {
        grid.load(lines)
    }

    override fun calcPart1() : Long {
        var result = 0L
        for (r in grid.rows.indices) {
            for (lt in grid.rows[r].indices) {
                val ltValue = grid.rows[r].elementAt(lt)
                for (rt in lt + 1..<grid.rows[r].size) {
                    val rtValue = grid.rows[r].elementAt(rt)
                    val b = r + rtValue - ltValue

                    if (b <= grid.rows.lastIndex && grid.rows[b].contains(ltValue) && grid.rows[b].contains(rtValue)) {
                        result++
                    }
                }
            }
        }
        return result
    }

    override fun calcPart2(): Long {
        var result = 0L
        for (r in grid.rows.indices) {
            grid.rows[r].forEach { c ->
                val point1 = Point(r, c)
                for (r2 in r..<grid.rows.size) {
                    for (second in grid.findPoint2s(point1, r2)) {
                        if (grid.isRect(point1, Point(r2, second))) {
                            result++
                        }
                    }
                }
            }
        }
        return result
    }

    override fun clear() {
    }
}
