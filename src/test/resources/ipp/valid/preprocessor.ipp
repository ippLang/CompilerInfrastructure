// Feature: preprocessor (spec 16). The tests compile for Target = win, Arch = x86_64.
// stage: M10

#define LOGGING
#define MAX_USERS 100
#define SQUARE(x) ((x) * (x))

#switch-start Target
#case(win)
DLL_PATH system = "kernel32.dll";
#case(unix)
DLL_PATH system = "libc.so.6";
#default
#error "unsupported target"
#switch-end

#switch-start Arch
#case(x86_64)
const i32 WORD_BITS = 64;
#case(aarch64)
const i32 WORD_BITS = 64;
#default
const i32 WORD_BITS = 32;
#switch-end

fn i32 area(i32 side) {
#ifdef LOGGING
  print("area");
#else
  print("no logging");
#endif
  return SQUARE(side + 1);               // becomes ((side + 1) * (side + 1))
}

fn i32 limit() {
  return MAX_USERS;                      // becomes 100
}

#undef LOGGING

#ifdef LOGGING
fn broken() {
  i32 x = "never compiled";              // inactive: only has to consist of valid tokens
}
#endif

#ifndef VERBOSE
const bool QUIET = true;
#endif

#switch-start Target
#case(win)
fn windowsOnly() {
  #ifdef MAX_USERS
  print("directives may be indented");
  #endif
}
#case(linux)
fn linuxOnly() {
  UnknownLinuxType w = 1;                // not checked: this branch is not selected on win
}
#switch-end
