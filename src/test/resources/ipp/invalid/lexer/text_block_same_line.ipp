// After the opening """ only whitespace may follow up to the end of the line.
// stage: M5
fn f() {
// expect-error
  str s = """text""";
  i32 x = 1;
}
