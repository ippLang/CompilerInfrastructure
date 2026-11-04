// Feature: the token ? and the types of the conditional operator c ? a : b (spec 2.9, 4.4)
// stage: M4

fn pick(bool ok, i32 a, i32 b, i64 big, i64 other, f64 x, f64 y, bool p, bool q) {
  i32 m = ok ? a : b;                  // both branches have the type i32
  i64 n = ok ? big : other;
  f64 r = ok ? x : y;
  bool s = ok ? p : q;
  i32 t = (a < b) ? a : b;             // the condition is a comparison, so it has the type bool
  i64 u = ok ? (big + other) : big;
}

fn i32 larger(i32 a, i32 b) {
  return (a > b) ? a : b;              // the conditional operator has the type i32
}
