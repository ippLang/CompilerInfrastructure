// A literal only adapts to a type its value fits into (spec 3, 4.2).
// stage: M12
fn ranges() {
// expect-error
  u8 tooBig = 300;
// expect-error
  i8 alsoTooBig = 128;
// expect-error
  i8 tooSmall = -129;
// expect-error
  i32 belowMinimum = -2_147_483_649;
// expect-error
  u32 negative = -1;
// expect-error
  u8 euro = '€';
// expect-error
  i64 beyondI64 = 9_223_372_036_854_775_808;
  u8 fits = 255;
}
