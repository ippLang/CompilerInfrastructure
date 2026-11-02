// A statement without its semicolon.
// stage: M4
fn f() {
// expect-error
  i32 x = 1 i32 y = 2;
  i32 z = 3;
}
