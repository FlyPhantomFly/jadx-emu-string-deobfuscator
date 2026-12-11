# Changes

## 0.0.6

- The fork walk keeps the register reference marks from step to step. A boxed Integer 0 a call returned used to come back as the null encoding, so the decryptor saw null where the app passes an object. `requiredEmuVersion` is 0.4.4, the first engine with the marks; engine 0.4.18 also branches on them correctly.
- Forked paths no longer share mutable objects. Each path after a branch gets its own copy of the arrays, app objects and StringBuilders its registers reach, so a store on one path no longer shows on the other, and the visited key compares contents instead of a lossy hash.
- The static strategies claim a value only where the code fixes it. An array filled on more than one path is not reconstructed, a static field the method writes is not read from its initializer, and where the emulated runs give the site another value, or different values on different paths, the emulated answer wins.
- The rewrite pass keeps a store of the decryptor's argument. A use as the stored value of an `aput` was counted as write-only, so `holder[0] = key` vanished along with the folded call.
- Comments and logged values escape every control character, so a decrypted string with a tab or carriage return stays on one line.
- The caller-run capture passes the call's arguments as the call saw them (wide pairs joined, the null encoding applied), like the fork walk. Classes are recovered outside the class map's lock, and `recoverAll` logs a failed method instead of dropping it.
- The build takes `EMU_VERSION` and defaults to engine 0.4.18. The 0.0.5 entry says the compile pin was 0.2.0; it moved to 0.4.4 in commit 9e284b4 (2026-11-30). The README shows the before image again.
- New tests run the decryptor and the rewrite pass on assembled dex files inside a real jadx decompile: the fork marks, the branch-filled array, the rewritten static field, the surviving store and the escaped comment.

## 0.0.5

- `forkCapture` no longer silently no-ops: it checked `vm.deadlineExceeded()` on a VM whose deadline was never started (the engine's `startDeadline()` is internal), so with a positive clock the worklist stopped at its first step and the strategy recovered nothing. It now tracks its own wall-clock budget (`WallClock`), mirroring the engine's `maxMillis <= 0 means unlimited`.
- Float/double array stores reinterpret raw bit patterns the way the engine does (`cf`/`cd`) instead of writing 0.
- Per-strategy recovery failures are logged (debug) instead of swallowed silently, which also makes the rewrite pass's failure warning reachable.
- `requiredEmuVersion` corrected to `0.2.0` (the compile pin and README already said 0.2.0).
- First test suite (JUnit 5) covering the wall-clock budget and the store coercion; runs against the pinned 0.2.0 engine.
- Real-target evidence: OnePay 5.102.5 `base.apk` (68k classes) — 94 decrypted-string rewrites, verified inlined in the decompiled Java (frida-server path strings, crypto config blob).

## 0.0.4

First release of the rewritten pass. Emulates decryptors and rewrites strings in decompiled code.
