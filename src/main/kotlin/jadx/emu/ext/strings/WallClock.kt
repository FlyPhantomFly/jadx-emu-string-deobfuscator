package jadx.emu.ext.strings

/**
 * A local wall-clock budget for a long-running loop that the engine's own deadline cannot guard:
 * `Vm.startDeadline` is internal to jadx-emu and stays 0 until a top-level run starts on that VM, so
 * `vm.deadlineExceeded()` reads true immediately for any VM that never invoked a method.
 *
 * @param maxMillis budget in milliseconds; 0 or less means unlimited, mirroring the engine's ExecLimits.
 * @param now monotonic nanosecond clock, overridable for tests.
 */
internal class WallClock(maxMillis: Long, private val now: () -> Long = System::nanoTime) {
    private val started = now()
    private val budget = if (maxMillis <= 0) Long.MAX_VALUE else maxMillis * 1_000_000L

    /** True once the budget is spent; never true for an unlimited budget. */
    fun exceeded(): Boolean = now() - started >= budget
}
