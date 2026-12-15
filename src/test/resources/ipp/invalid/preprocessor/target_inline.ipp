// Errors for inline `#target(…)` and `#arch(…)` (spec 16.3). Compiles for Target = win, Arch = x86_64.
// stage: M4

// expect-error
const i32 BAD_TARGET = #target(windoze: 1, default: 2);

// expect-error
const i32 BAD_ARCH = #arch(arm32: 1, default: 2);

// expect-error
const i32 DUP_KEY = #target(win: 1, win: 2);

// expect-error
const i32 DUP_DEFAULT = #target(linux: 1, default: 2, default: 3);

// expect-error
const i32 NO_MATCH = #target(linux: 1, macos: 2);

// expect-error
const i32 MULTI_WITHOUT_DELIM = #arch(x86_64: 1 + 2, aarch64: 1);
