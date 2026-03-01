import mylibrary.RunLength

fun main() {
    val data = RunLength<String>()
    val arr = listOf<String>("A", "A","B", "C", "D", "D", "E")
    for (a in arr) {
        data.push(a)
    }
    println(data)
}
