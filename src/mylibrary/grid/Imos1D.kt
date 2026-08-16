package mylibrary.grid

/** 半開区間 [left, right) への一括加算を行う一次元いもす法。 */
class Imos1D(val size: Int) {
    private val diff = LongArray(size + 1)

    init { require(size >= 0) }

    fun add(left: Int, right: Int, value: Long = 1L) {
        require(left in 0..right && right <= size) { "Invalid range: [$left, $right)" }
        diff[left] += value
        diff[right] -= value
    }

    fun build(): LongArray {
        val result = LongArray(size)
        var current = 0L
        for (index in 0 until size) {
            current += diff[index]
            result[index] = current
        }
        return result
    }
}
