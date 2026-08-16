package mylibrary.graph

import java.util.PriorityQueue

/** 依存関係をトポロジカルソートし、循環依存も検出する。 */
class DependencyResolver<T>(private val comparator: Comparator<T>? = null) {
    class CyclicDependencyException(val cyclicNodes: Set<*>) :
        IllegalStateException("Cyclic dependency detected: $cyclicNodes")

    private val nodes = linkedSetOf<T>()
    private val next = linkedMapOf<T, MutableSet<T>>()
    private val indegree = linkedMapOf<T, Int>()

    fun add(item: T): DependencyResolver<T> = apply {
        nodes += item
        next.getOrPut(item) { linkedSetOf() }
        indegree.putIfAbsent(item, 0)
    }

    /** item が dependency に依存することを登録する。 */
    fun dependsOn(item: T, dependency: T): DependencyResolver<T> = apply {
        add(item)
        add(dependency)
        if (next.getValue(dependency).add(item)) indegree[item] = indegree.getValue(item) + 1
    }

    fun resolve(): List<T> {
        val degrees = indegree.toMutableMap()
        val ready: MutableCollection<T> = comparator?.let { PriorityQueue(it) } ?: ArrayDeque<T>()
        nodes.filterTo(ready) { degrees.getValue(it) == 0 }
        val result = mutableListOf<T>()
        while (ready.isNotEmpty()) {
            val node = when (ready) {
                is PriorityQueue<T> -> ready.remove()
                is ArrayDeque<T> -> ready.removeFirst()
                else -> error("Unsupported queue")
            }
            result += node
            for (child in next.getValue(node)) {
                val degree = degrees.getValue(child) - 1
                degrees[child] = degree
                if (degree == 0) ready.add(child)
            }
        }
        if (result.size != nodes.size) {
            throw CyclicDependencyException(nodes.filterTo(linkedSetOf()) { degrees.getValue(it) > 0 })
        }
        return result
    }
}
