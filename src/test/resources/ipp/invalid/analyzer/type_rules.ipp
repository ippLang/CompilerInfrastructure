// Violations of the type rules: ranges of the integer types, expected types,
// operands of the same type, types of literals, arithmetic (spec 3, 4.1, 4.2, 4.3)
// stage: M4

fn ranges() {
// expect-error
  i16 a = 32_768;
// expect-error
  i16 b = -32_769;
// expect-error
  u16 c = 65_536;
// expect-error
  u32 d = 4_294_967_296;
// expect-error
  u64 e = 18_446_744_073_709_551_616;
// expect-error
  i64 f = -9_223_372_036_854_775_809;
// expect-error
  i32 g = 2_147_483_648;
// expect-error
  u8 h = -1;
}

fn takesI64(i64 value) {
}

fn i64 returnsI32(i32 x) {
// expect-error
  return x;
}

fn expectedTypes(i32 small, i64 big, f64 real) {
// expect-error
  big = small;
// expect-error
  big += small;
// expect-error
  takesI64(small);
// expect-error
  i32 fromReal = real;
// expect-error
  i32 narrowed = cast<i64>(small);
}

fn operandsOfTheSameType(i32 small, i64 big, f32 single, f64 double, u8 byte, u16 word) {
// expect-error
  i64 sum = big + small;
// expect-error
  f64 product = double * single;
// expect-error
  bool equal = small == big;
// expect-error
  bool less = big < byte;
// expect-error
  i64 rest = big % small;
// expect-error
  u16 masked = word & byte;
}

fn literals(i64 big) {
// expect-error
  f64 real = 1;
// expect-error
  f64 sum = big + 1.5;
}

fn arithmetic(f32 single, u8 byte) {
// expect-error
  f32 rest = single % 2.0f;
// expect-error
  u8 negated = -byte;
// expect-error
  bool product = true * false;
}

fn resultsAreBool(i32 a, i32 b, bool flag) {
// expect-error
  i32 compared = a < b;
// expect-error
  i32 both = flag && flag;
}
