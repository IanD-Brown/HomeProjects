package org.idb


class Day2Solver : DaySolver<Long, Long>(2) {
    var points: String? = null
    val range = "roygbv"

    override fun loadData(lines : Sequence<String>) {
        points = lines.first().trim()
    }

    override fun calcPart1() : Long {
        var current = 'r'
        return points!!.toCharArray().fold(0L) { acc, char ->
            val calc = current
            current = char
            acc + distance(char, calc)
        }
    }

    override fun calcPart2(): Long {
        val counts = mutableMapOf<Char, Int>()
        points!!.forEach { char -> counts[char] = counts.getOrDefault(char, 0) + 1 }
        var current = 'r'
        var result = 0L
        for (c in "rvbgyo".toCharArray()) {
            val count = counts[c]

            if (count != null) {
                val calc = current
                current = c
//                println("$char $calc ${distance(char, calc)}")
                result += distance(c, calc) + (count - 1) * range.length

            }
        }
        return result
    }

    override fun clear() {
        points = null
    }

    private fun distance(point: Char, current: Char) : Int {
        if (point == current) {
            return range.length
        }
        val currentPos = range.indexOf(current)
        val newPos = range.indexOf(point)

        if (currentPos < newPos) {
            return newPos - currentPos
        }
        return range.length + (newPos - currentPos)
    }
}