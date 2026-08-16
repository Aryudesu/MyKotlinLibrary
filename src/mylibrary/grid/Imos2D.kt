package mylibrary.grid

/** 長方形 [top, bottom) x [left, right) への一括加算を行う二次元いもす法。 */
class Imos2D(val height: Int, val width: Int) {
    private val diff = Array(height + 1) { LongArray(width + 1) }

    init { require(height >= 0 && width >= 0) }

    fun add(top: Int, left: Int, bottom: Int, right: Int, value: Long = 1L) {
        require(top in 0..bottom && bottom <= height)
        require(left in 0..right && right <= width)
        diff[top][left] += value
        diff[top][right] -= value
        diff[bottom][left] -= value
        diff[bottom][right] += value
    }

    fun build(): Array<LongArray> {
        val result = Array(height) { row -> diff[row].copyOf(width) }
        for (row in 0 until height) {
            for (column in 1 until width) result[row][column] += result[row][column - 1]
        }
        for (column in 0 until width) {
            for (row in 1 until height) result[row][column] += result[row - 1][column]
        }
        return result
    }
}
