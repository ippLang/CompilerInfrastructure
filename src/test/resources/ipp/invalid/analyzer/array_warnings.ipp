// Warnings for arrays: a for loop whose variable takes a value outside a known length (spec 8.4), an object reference
// copied from a local owned array and returned (spec 8.1), and a copy of a reference that is used after delete
// (spec 8.6). None of these is an error.
// stage: M5

fn loopOutside() {
  i32[] a = {1, 2, 3};
  for (i32 i = 0; i <= 3; i++) {
// expect-warning
    a[i] = 0;
  }
  for (i32 i = 0; i < 3; i++) {
    a[i] = 1;
  }
  for (i32 i = 3; i > 0; i--) {
// expect-warning
    a[i] = 2;
  }
}

fn i32[] returnCopy() {
  i32[] s = {1, 2, 3};
  i32[] r = s;
// expect-warning
  return r;
}

fn useAfterDelete() {
  i32[] q = new i32[2];
  i32[] y = q;
  delete q;
// expect-warning
  i32 v = y[0];
}
