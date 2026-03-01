package mylibrary

/** 圧縮要素 */
data class RLEElem<T> (
    val value: T,
    val count: Int
)

/**
 * ランレングス圧縮によるデータ管理クラス
 * @param equals データが同一のものか判定する関数
 * */
class RunLength<T>(
    private val equals: (T, T) -> Boolean = { a, b -> a == b }
) {
    // データ管理配列
    private val arrayData: ArrayDeque<RLEElem<T>> = ArrayDeque()
    private var totalSize: Int = 0

    /** データをプッシュします */
    fun push(value: T, num: Int=1) {
        require(num > 0) { "0超過の値を入力してください" }
        totalSize += num
        if (arrayData.isEmpty()) {
            arrayData.add(RLEElem(value, num))
            return
        }
        val dat = arrayData.removeLast()
        if (equals(dat.value, value)) {
            arrayData.add(RLEElem(dat.value, dat.count + num))
        } else {
            arrayData.add(dat)
            arrayData.add(RLEElem(value, num))
        }
    }

    /** 左側に要素を1つ追加します */
    fun pushFirst(value: T, num: Int=1) {
        require(num > 0) { "0超過の値を入力してください" }
        totalSize += num
        if (arrayData.isEmpty()) {
            arrayData.addFirst(RLEElem(value, num))
            return
        }
        val dat = arrayData.removeFirst()
        if (equals(dat.value, value)) {
            arrayData.addFirst(RLEElem(dat.value, dat.count + num))
        } else {
            arrayData.addFirst(dat)
            arrayData.addFirst(RLEElem(value, num))
        }
    }

    /** データを追加します */
    fun push(value: RLEElem<T>) = push(value.value, value.count)

    /** データを追加します */
    fun append(arr: RunLength<T>) {
        while (!arr.isEmpty()) push(arr.popFirst())
    }

    /** 右側の要素を取得します */
    fun pop(): RLEElem<T> {
        require(arrayData.isNotEmpty()) {"配列の要素が空です"}
        val result = arrayData.removeLast()
        totalSize -= result.count
        return result
    }

    /** 左側の要素を取得します */
    fun popFirst(): RLEElem<T> {
        require(arrayData.isNotEmpty()) {"配列の要素が空です"}
        val result = arrayData.removeFirst()
        totalSize -= result.count
        return result
    }

    /** 右側から1つのみ取得します */
    fun popOne(): T {
        require(arrayData.isNotEmpty())
        val result = arrayData.removeLast()
        totalSize--
        if (result.count - 1 > 0)
            arrayData.addLast(RLEElem(result.value, result.count - 1))
        return result.value
    }

    /** 左側から1つのみ取得します */
    fun popFirstOne(): T {
        require(arrayData.isNotEmpty())
        val result = arrayData.removeFirst()
        totalSize--
        if (result.count - 1 > 0)
            arrayData.addFirst(RLEElem(result.value, result.count - 1))
        return result.value
    }

    /** データが空か判定します */
    fun isEmpty(): Boolean = arrayData.isEmpty()

    /** データが空ではないか判定します */
    fun isNotEmpty(): Boolean = !isEmpty()

    /** リストに変換します */
    fun toList(): List<RLEElem<T>> = arrayData.toList()

    /** 右側の圧縮要素を参照だけします（空なら null） */
    fun peek(): RLEElem<T>? = arrayData.lastOrNull()

    /** 左側の圧縮要素を参照だけします（空なら null） */
    fun peekLeft(): RLEElem<T>? = arrayData.firstOrNull()

    /** 展開後のサイズ */
    val size: Int
        get() = totalSize

    /** 圧縮後のサイズ */
    val zipSize: Int
        get() = arrayData.size

    /** ループを回します */
    operator fun iterator(): Iterator<T> {
        return object : Iterator<T> {
            private val runIterator = arrayData.iterator()
            private var currentRun: RLEElem<T>? = null
            private var remaining = 0

            override fun hasNext(): Boolean {
                return remaining > 0 || runIterator.hasNext()
            }

            override fun next(): T {
                if (remaining == 0) {
                    currentRun = runIterator.next()
                    remaining = currentRun!!.count
                }
                remaining--
                return currentRun!!.value
            }
        }
    }

    /** 圧縮要素に対してのループを回します */
    fun zips(): Iterable<RLEElem<T>> = arrayData

    /** デバッグ用 */
    override fun toString(): String {
        return arrayData.joinToString(prefix = "[", postfix = "]") { "${it.value}(${it.count})" }
    }
}
