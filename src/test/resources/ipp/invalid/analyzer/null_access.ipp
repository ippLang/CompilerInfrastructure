// An access through a local variable that is null on every path from its declaration to the access is an error,
// for object references and for pointers; null only on some paths is not an error (spec 8.7, 9.3).
// stage: M5

fn withoutStartingValue() {
  i32[] q;
// expect-error
  q[0] = 1;
}

fn startingValueNull() {
  i32[] a = null;
// expect-error
  i32 x = a[1];
}

fn assignedNull() {
  i32[] a = new i32[2];
  a = null;
// expect-error
  a[0] = 1;
}

fn afterDelete() {
  i32[] r = new i32[2];
  delete r;
// expect-error
  r[0] = 1;
}

fn pointerNull() {
  @i32 q = null;
// expect-error
  i32 v = @q;
}

fn nullOnlyOnSomePaths(bool c) {
  i32[] s;
  if (c) {
    s = new i32[2];
  }
  s[0] = 1;
}
