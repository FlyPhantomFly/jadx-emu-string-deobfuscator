# Changes

## 0.0.5

- `forkCapture` no longer silently no-ops: it checked `vm.deadlineExceeded()` on a VM whose deadline was never started (the engine's `startDeadline()` is internal), so with a positive clock the worklist stopped at its first step and the strategy recovered nothing. It now tracks its own wall-clock budget (`WallClock`), mirroring the engine's `maxMillis <= 0 means unlimited`.
- Float/double array stores reinterpret raw bit patterns the way the engine does (`cf`/`cd`) instead of writing 0.
- Per-strategy recovery failures are logged (debug) instead of swallowed silently, which also makes the rewrite pass's failure warning reachable.
- `requiredEmuVersion` corrected to `0.2.0` (the compile pin and README already said 0.2.0).
- First test suite (JUnit 5) covering the wall-clock budget and the store coercion; runs against the pinned 0.2.0 engine.
- Real-target evidence: OnePay 5.102.5 `base.apk` (68k classes) — 94 decrypted-string rewrites, verified inlined in the decompiled Java (frida-server path strings, crypto config blob).

## 0.0.4

First release of the rewritten pass. Emulates decryptors and rewrites strings in decompiled code.
