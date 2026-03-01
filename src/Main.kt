import mylibrary.RunLength

fun main() {
    val data = RunLength<String>()
    val arr = listOf<String>("A", "A","B", "C", "D", "D", "E")
    for (a in arr) {
        data.push(a)
    }
    for (dat in data) {
        println(dat)
    }
    for (dat in data.zips()) {
        println(dat)
    }

    println(data)
    println(data.pop())
    println(data)
    println(data.popFirst())
    println(data)
    println(data.popOne())
    println(data)
    println(data.popFirstOne())
    println(data)
    data.pushFirst("AAA")
    println(data)
}
