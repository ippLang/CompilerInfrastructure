// The conditional operator has the greatest level and groups from right to left (spec 7.1). Each marked line would
// be correct with another grouping; with the grouping of spec 7.1 its two branches have different types (spec 4.4).
// stage: M4

fn f(bool ok, bool p, bool q, i32 a, i32 b, i32 c) {
// expect-error
  bool e1 = ok ? a : b == c;       // ok ? a : (b == c): the branches have the types i32 and bool
  bool fine1 = (ok ? a : b) == c;
// expect-error
  i32 e2 = p ? q : ok ? a : b;     // p ? q : (ok ? a : b): the branches have the types bool and i32
  i32 fine2 = (p ? q : ok) ? a : b;
}
