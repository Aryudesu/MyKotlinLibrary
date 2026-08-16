package mylibrary.interval

import java.util.TreeMap

/**
 * 重複しない半開区間 [left, right) の集合。隣接区間も結合する。
 * add/remove は実際に増減した長さを返す。
 */
class LongIntervalSet {
    data class Interval(val left: Long, val right: Long) {
        init { require(left < right) }
        val length: Long get() = right - left
        operator fun contains(value: Long): Boolean = value in left until right
    }

    private val intervals = TreeMap<Long, Long>()
    var totalLength: Long = 0L
        private set

    fun add(left: Long, right: Long): Long {
        if (right <= left) return 0L
        var newLeft = left
        var newRight = right
        var removedLength = 0L

        intervals.floorEntry(left)?.takeIf { it.value >= left }?.let {
            newLeft = it.key
        }
        var entry = intervals.ceilingEntry(newLeft)
        while (entry != null && entry.key <= newRight) {
            newRight = maxOf(newRight, entry.value)
            removedLength += entry.value - entry.key
            intervals.remove(entry.key)
            entry = intervals.ceilingEntry(newLeft)
        }
        intervals[newLeft] = newRight
        val added = newRight - newLeft - removedLength
        totalLength += added
        return added
    }

    fun remove(left: Long, right: Long): Long {
        if (right <= left) return 0L
        val affected = mutableListOf<Interval>()
        var entry = intervals.floorEntry(left)
        if (entry == null || entry.value <= left) entry = intervals.ceilingEntry(left)
        while (entry != null && entry.key < right) {
            affected += Interval(entry.key, entry.value)
            entry = intervals.higherEntry(entry.key)
        }

        var removed = 0L
        for (interval in affected) {
            intervals.remove(interval.left)
            val overlapLeft = maxOf(left, interval.left)
            val overlapRight = minOf(right, interval.right)
            removed += maxOf(0L, overlapRight - overlapLeft)
            if (interval.left < left) intervals[interval.left] = left
            if (right < interval.right) intervals[right] = interval.right
        }
        totalLength -= removed
        return removed
    }

    operator fun contains(value: Long): Boolean =
        intervals.floorEntry(value)?.value?.let { value < it } ?: false

    fun toList(): List<Interval> = intervals.map { Interval(it.key, it.value) }
}
