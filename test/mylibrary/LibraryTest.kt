package mylibrary

import mylibrary.diff.MyersDiff
import mylibrary.graph.DependencyResolver
import mylibrary.grid.Imos1D
import mylibrary.grid.Imos2D
import mylibrary.interval.LongIntervalSet
import mylibrary.string.RollingHash
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class LibraryTest {
    @Test fun rollingHash() {
        val hash = RollingHash("abracadabra")
        assertEquals(hash.hash(0, 4), hash.hash(7, 11))
        assertEquals(4, hash.lcp(0, hash, 7))
    }

    @Test fun imos() {
        val one = Imos1D(5).apply { add(1, 4, 2) }
        assertTrue(one.build().contentEquals(longArrayOf(0, 2, 2, 2, 0)))
        val two = Imos2D(2, 3).apply { add(0, 1, 2, 3) }.build()
        assertTrue(two[0].contentEquals(longArrayOf(0, 1, 1)))
        assertTrue(two[1].contentEquals(longArrayOf(0, 1, 1)))
    }

    @Test fun intervalSet() {
        val set = LongIntervalSet()
        assertEquals(5, set.add(1, 6))
        assertEquals(2, set.add(5, 8))
        assertEquals(3, set.remove(3, 6))
        assertEquals(listOf(LongIntervalSet.Interval(1, 3), LongIntervalSet.Interval(6, 8)), set.toList())
    }

    @Test fun myersDiff() {
        assertEquals("AC", MyersDiff("ABC", "ADC").longestCommonSubsequence().joinToString(""))
    }

    @Test fun dependencies() {
        val resolver = DependencyResolver<String>()
            .dependsOn("report", "load")
            .dependsOn("mail", "report")
        assertEquals(listOf("load", "report", "mail"), resolver.resolve())
        assertFailsWith<DependencyResolver.CyclicDependencyException> {
            DependencyResolver<String>().dependsOn("a", "b").dependsOn("b", "a").resolve()
        }
    }
}
