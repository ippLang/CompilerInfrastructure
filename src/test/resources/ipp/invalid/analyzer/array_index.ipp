// An index that is fixed at compile time and lies outside a known length is an error (spec 8.4); without a known
// length, an index outside the array is neither an error nor a warning.
// stage: M5

const i32 N = 3;

fn knownLength() {
  i32[] a = {10, 20, 30};
// expect-error
  i32 x = a[3];
// expect-error
  a[-1] = 0;
// expect-error
  a[N] = 1;
  i32[] r = new i32[N];
// expect-error
  r[N + 1] = 1;
  i32[4] b;
// expect-error
  b[4] = 1;
}

fn notKnownAfterAnotherValue(bool c, i32[] other) {
  i32[] r = new i32[2];
  if (c) {
    r = other;
  }
  r[5] = 1;
}

fn parameterNotChecked(i32[] p) {
  p[10] = 1;
}
