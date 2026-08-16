package mylibrary.string

/**
 * 文字列の二重ローリングハッシュ。
 * 構築 O(n)、半開区間 [left, right) のハッシュ取得 O(1)。
 */
class RollingHash(private val text: String) {
    data class HashValue(val first: Long, val second: Long)

    private val first = PrefixHash(text, BASE1, MOD1)
    private val second = PrefixHash(text, BASE2, MOD2)

    val length: Int get() = text.length

    fun hash(left: Int, right: Int): HashValue {
        require(left in 0..right && right <= length) { "Invalid range: [$left, $right)" }
        return HashValue(first.hash(left, right), second.hash(left, right))
    }

    fun equals(left1: Int, right1: Int, other: RollingHash, left2: Int, right2: Int): Boolean {
        if (right1 - left1 != right2 - left2) return false
        return hash(left1, right1) == other.hash(left2, right2)
    }

    /** 二つの位置から始まる部分文字列の最長共通接頭辞長。 */
    fun lcp(index1: Int, other: RollingHash, index2: Int): Int {
        require(index1 in 0..length && index2 in 0..other.length)
        var low = 0
        var high = minOf(length - index1, other.length - index2) + 1
        while (high - low > 1) {
            val mid = (low + high) ushr 1
            if (hash(index1, index1 + mid) == other.hash(index2, index2 + mid)) low = mid
            else high = mid
        }
        return low
    }

    private class PrefixHash(text: String, private val base: Long, private val mod: Long) {
        private val prefix = LongArray(text.length + 1)
        private val power = LongArray(text.length + 1).also { it[0] = 1L }

        init {
            text.forEachIndexed { index, char ->
                prefix[index + 1] = (prefix[index] * base + char.code + 1L) % mod
                power[index + 1] = power[index] * base % mod
            }
        }

        fun hash(left: Int, right: Int): Long =
            (prefix[right] - prefix[left] * power[right - left] % mod + mod) % mod
    }

    companion object {
        private const val BASE1 = 37L
        private const val MOD1 = 1_000_000_009L
        private const val BASE2 = 157L
        private const val MOD2 = 1_000_000_007L
    }
}
