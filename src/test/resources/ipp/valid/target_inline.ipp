// Inline `#target(…)` and `#arch(…)` (spec 2.10, 15, 16.1-16.3). The tests compile for Target = win, Arch = x86_64.
// stage: M10

DLL_PATH system = #target(win: "kernel32.dll", unix: "libc.so.6");
DLL_PATH fallback = #target(linux: "libc.so.6", default: "kernel32.dll");
DLL_PATH droppedNonStr = #target(win: "user32.dll", unix: u8"libc.so.6");

const i32 SYS = #arch(x86_64: 0, aarch64: 1) + #target(win: 0, unix: 2);
const i32 ORDER = #target(win: 1, unix: 2, linux: 3);

fn i32 combine(i32 a, i32 b) {
  return #arch(x86_64: #<a + b + 1>#, aarch64: UnknownArchType);
}

fn i32 scaled(i32 a) {
  return #arch(x86_64: #<a * 2 + 1>#, aarch64: 1);
}
