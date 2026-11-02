// A regular string must not contain a line break without a backslash.
// stage: M5
fn f() {
// expect-error
  str s = "abc
  i32 x = 1;
}
