// Malformed number literals.
// stage: M4
fn f() {
// expect-error
  i32 trailingSeparator = 100_;
// expect-error
  i32 separatorAfterPrefix = 0x_FF;
// expect-error
  i32 emptyHex = 0x;
// expect-error
  i32 emptyBinary = 0b;
// expect-error
  i32 binaryDigitTooBig = 0b2;
// expect-error
  i32 octalDigitTooBig = 0o8;
// expect-error
  f64 emptyExponent = 1e;
  i32 fine = 1_000;
}
