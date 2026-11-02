// Assignments, ++ and -- are statements, not expressions.
// stage: M4
fn f(i32 b, i32 c) {
  i32 a = 0;
  i32 x = 0;
// expect-error
  a = b++ + c;
// expect-error
  if (x = 5) { }
// expect-error
  i32 y = (x += 1);
}
