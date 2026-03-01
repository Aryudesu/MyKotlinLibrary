package mylibrary

data class RLEElem<T> (
    val value: T,
    val count: Int
)

class RunLength<T>(
    private val equals: (T, T) -> Boolean = { a, b -> a == b }
) {
    val arrayData: ArrayDeque<RLEElem<T>> = ArrayDeque()

    /** データをプッシュします */
    fun push(value: T) {
        if (arrayData.isEmpty()) {
            arrayData.add(RLEElem(value, 1))
            return
        }
        val dat = arrayData.removeLast()
        if (dat.value == value) {
            arrayData.add(RLEElem(dat.value, dat.count + 1))
        } else {
            arrayData.add(dat)
            arrayData.add(RLEElem(value, 1))
        }
    }

    /** 左側に要素を1つ追加します */
    fun pushLeft(value: T) {
        if (arrayData.isEmpty()) {
            arrayData.addFirst(RLEElem(value, 1))
            return
        }
        val dat = arrayData.removeFirst()
        if (dat.value == value) {
            arrayData.addFirst(RLEElem(dat.value, dat.count + 1))
        } else {
            arrayData.addFirst(dat)
            arrayData.addFirst(RLEElem(value, 1))
        }
    }

    /** 右側の要素を取得します */
    fun pop(): RLEElem<T> = arrayData.removeLast()

    /** 左側の要素を取得します */
    fun popLeft(): RLEElem<T> = arrayData.removeFirst()

    /** データが空か判定します */
    fun isEmpty(): Boolean = arrayData.isEmpty()

    /** リストに変換します */
    fun toList(): List<RLEElem<T>> = arrayData.toList()

    /** デバッグ用 */
    override fun toString(): String {
        return arrayData.joinToString(prefix = "[", postfix = "]") { "${it.value}(${it.count})" }
    }
}
