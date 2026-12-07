package org.idb


class Day1Solver : DaySolver<Long, Long>(1) {
    val counts = mutableMapOf<Long, Long>()

    override fun loadData(lines : Sequence<String>) {
        lines.forEach { s ->
            val item = s.toLong()
            counts[item] = counts.getOrDefault(item, 0) + 1
        }
    }

    override fun calcPart1() : Long {
        var result = 1L
        counts.entries.sortedByDescending { it.value }.take(3).forEach { result *= it.key }
        return result
    }

    override fun calcPart2(): Long {
        var result = 1L
        counts.entries.sortedBy { it.value }.take(3).forEach { result *= it.key }
        return result
    }

    override fun clear() {
        counts.clear()
    }
}
