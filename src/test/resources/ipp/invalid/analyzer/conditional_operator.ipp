// Violations of the types of the conditional operator c ? a : b (spec 4.4)
// stage: M4

fn wrongCondition(i32 a, i32 b) {
// expect-error
  i32 m = a ? a : b;                   // the condition must have the type bool
}

fn differentBranchTypes(bool ok, i32 small, i64 big, u32 natural, f32 single, f64 double, bool flag) {
// expect-error
  i64 a = ok ? small : big;            // i32 and i64
// expect-error
  i32 b = ok ? small : natural;        // i32 and u32
// expect-error
  f64 c = ok ? single : double;        // f32 and f64
// expect-error
  bool d = ok ? flag : small;          // bool and i32
// expect-error
  i32 e = ok ? small : null;           // null and i32
}

fn typeOfTheWholeExpression(bool ok, i32 a, i32 b) {
// expect-error
  i64 wide = ok ? a : b;               // the expression has the type i32, not i64
}
