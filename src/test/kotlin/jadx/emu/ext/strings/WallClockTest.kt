package jadx.emu.ext.strings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * The wall-clock budget `forkCapture` uses instead of the engine's internal deadline. The regression it guards
 * against: the previous code checked `vm.deadlineExceeded()` on a VM whose deadline was never started, which
 * read true immediately and stopped the abstract worklist at its first step, silently disabling the strategy.
 */
class WallClockTest {

    @Test
    fun aFreshClockHasNotExceeded() {
        var t = 1_000L
        val c = WallClock(10, now = { t })
        assertFalse(c.exceeded())
    }

    @Test
    fun itExceedsOnceTheBudgetIsSpent() {
        var t = 1_000L
        val c = WallClock(10, now = { t })   // 10 ms = 10_000_000 ns
        t = 1_000L + 9_999_999L
        assertFalse(c.exceeded())
        t = 1_000L + 10_000_000L
        assertTrue(c.exceeded())
    }

    @Test
    fun aZeroOrNegativeBudgetMeansUnlimited() {
        var t = 1_000L
        val c0 = WallClock(0, now = { t })
        val cNeg = WallClock(-5, now = { t })
        t += 500_000_000L                    // half a minute of virtual time later
        assertFalse(c0.exceeded())
        assertFalse(cNeg.exceeded())
    }

    @Test
    fun theBudgetIsMeasuredFromConstructionNotFromTheFirstCheck() {
        var t = 1_000L
        val c = WallClock(10, now = { t })
        t += 20_000_000L                     // over budget before the first check
        assertTrue(c.exceeded())
    }

    @Test
    fun floatAndDoubleArrayStoresReinterpretBitPatternsLikeTheEngine() {
        // dalvik CONST holds the raw bits; 0x42F70000 is 123.5f, 0x405EE00000000000 is 123.5
        assertEquals(123.5f, cf(0x42F70000), "int bits -> float")
        assertEquals(123.5, cd(0x405EE00000000000L), "long bits -> double")
        assertEquals(123.4375f, cf(0x42F6E000), "int bits -> float")
        assertEquals(123.0, cd(0x405EC00000000000L), "long bits -> double")
        assertEquals(-0.0f, cf(Int.MIN_VALUE), "negative zero keeps its sign bit (0x80000000)")
        assertEquals(7f, cf(7f), "an already-decoded float passes through")
        assertEquals(9.8E-45f, cf(7), "an int is raw bits, not the value 7.0 (engine contract)")
        assertEquals(0f, cf(null), "an unknown value still produces a value, not a crash")
        assertEquals(0.0, cd("x"), "an unknown value still produces a value, not a crash")
    }
}
