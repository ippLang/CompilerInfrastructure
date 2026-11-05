// The bit operators &, |, ^ and ~ take only operands of an integer type, the two operands of &, |, ^ the same type
// (spec 7.4, 4.1); the shift and rotation operators take a left operand and a width of an integer type, and their
// result has the type of the left operand (spec 7.5); the same holds for the compound assignments (spec 6).
// stage: M4

fn operands(f64 x, bool t, i32 v, u8 a, i64 w) {
// expect-error
  f64 e1 = x & x;
// expect-error
  bool e2 = t | t;
// expect-error
  bool e3 = t ^ t;
// expect-error
  f64 e4 = ~x;
// expect-error
  bool e5 = ~t;
// expect-error
  i32 e6 = v & a;
// expect-error
  f64 e7 = x << 1;
// expect-error
  u8 e8 = a << 1.5;
// expect-error
  u8 e9 = a >> t;
// expect-error
  i64 e10 = a << 1;
// expect-error
  u8 e11 = w << a;
// expect-error
  u8 e12 = a <<< x;
// expect-error
  bool e13 = t >>> 1;
}

fn compound(f64 x, u8 a, bool t) {
  f64 y = x;
// expect-error
  y <<= 1;
// expect-error
  a &= 1.5;
// expect-error
  a >>= t;
}
