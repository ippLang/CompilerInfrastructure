// Dangers the compiler warns about (spec 9.4). None of these is an error. An access through a pointer that is null
// on every path is an error instead (spec 8.7); invalid/analyzer/null_access.ipp tests it.
// stage: M5

fn uninitializedPointer() {
// expect-warning
  @i32 p;
}

fn mayBeNullOnSomePath(bool flag) {
  i32 x = 1;
  @i32 p = null;
  if (flag) {
    p = &x;
  }
// expect-warning
  @p = 5;
}

fn nullCheckRemovesTheWarning(bool flag) {
  i32 x = 1;
  @i32 p = null;
  if (flag) {
    p = &x;
  }
  if (p != null) {
    @p = 5;
  }
}

fn arithmeticOnSingleVariable() {
  i32 x = 1;
  @i32 p = &x;
// expect-warning
  i32 y = @(p + 1);
// expect-warning
  i32 z = p[1];
  i32 fine = p[0];
}

fn indexOutsideKnownArray() {
  i32[] numbers = { 1, 2, 3 };
  @i32 p = &(numbers[0]);
// expect-warning
  i32 a = p[5];
// expect-warning
  @i32 behind = p + 4;
  @i32 end = p + 3;
  i32 last = p[2];
}

fn @i32 addressOfLocal() {
  i32 local = 1;
// expect-warning
  return &local;
}

fn @i32 addressOfParameter(i32 value) {
// expect-warning
  return &value;
}
