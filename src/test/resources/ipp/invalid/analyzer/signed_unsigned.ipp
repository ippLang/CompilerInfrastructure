// Signed and unsigned types are never mixed (spec 4.1).
// stage: M4
fn compare() {
  i32 x = -1;
  u32 y = 1;
// expect-error
  bool less = x < y;
}

fn add() {
  i32 x = 1;
  u32 y = 1;
// expect-error
  i64 sum = cast<i64>(x + y);
}

fn assign() {
  u8 small = 1;
// expect-error
  i8 other = small;
}
