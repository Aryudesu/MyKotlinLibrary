package mylibrary.diff

/** Myers O(ND) アルゴリズムによる最短編集スクリプト。 */
class MyersDiff<T>(private val before: List<T>, private val after: List<T>) {
    sealed interface Edit<out T> {
        data class Keep<T>(val value: T) : Edit<T>
        data class Insert<T>(val value: T) : Edit<T>
        data class Delete<T>(val value: T) : Edit<T>
    }

    fun edits(): List<Edit<T>> {
        val n = before.size
        val m = after.size
        val max = n + m
        if (max == 0) return emptyList()
        val offset = max
        val v = IntArray(2 * max + 1)
        val trace = mutableListOf<IntArray>()
        var distance = 0

        outer@ for (d in 0..max) {
            trace += v.copyOf()
            for (k in -d..d step 2) {
                val index = k + offset
                var x = when {
                    k == -d -> v[index + 1]
                    k == d -> v[index - 1] + 1
                    v[index - 1] < v[index + 1] -> v[index + 1]
                    else -> v[index - 1] + 1
                }
                var y = x - k
                while (x < n && y < m && before[x] == after[y]) { x++; y++ }
                v[index] = x
                if (x >= n && y >= m) { distance = d; break@outer }
            }
        }

        var x = n
        var y = m
        val result = mutableListOf<Edit<T>>()
        for (d in distance downTo 1) {
            val previous = trace[d]
            val k = x - y
            val index = k + offset
            val previousK = when {
                k == -d -> k + 1
                k == d -> k - 1
                previous[index - 1] < previous[index + 1] -> k + 1
                else -> k - 1
            }
            val previousX = previous[previousK + offset]
            val previousY = previousX - previousK
            while (x > previousX && y > previousY) {
                result += Edit.Keep(before[x - 1]); x--; y--
            }
            if (x == previousX) { result += Edit.Insert(after[y - 1]); y-- }
            else { result += Edit.Delete(before[x - 1]); x-- }
        }
        while (x > 0 && y > 0) { result += Edit.Keep(before[x - 1]); x--; y-- }
        while (x > 0) { result += Edit.Delete(before[--x]) }
        while (y > 0) { result += Edit.Insert(after[--y]) }
        return result.asReversed()
    }

    fun longestCommonSubsequence(): List<T> = edits().mapNotNull {
        when (it) { is Edit.Keep -> it.value; else -> null }
    }
}

fun MyersDiff(before: String, after: String): MyersDiff<Char> =
    MyersDiff(before.toList(), after.toList())
