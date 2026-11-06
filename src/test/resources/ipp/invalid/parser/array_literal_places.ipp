// An array literal {…} stands only as a starting-value literal or after new (spec 8), not as an argument and not on
// the right side of an assignment.
// stage: M5

fn i64 sum(i32[] values) {
  return values.length;
}

fn asArgument() {
// expect-error
  i64 n = sum({1, 2});
}

fn inAssignment() {
  i32[] r;
// expect-error
  r = {1, 2};
}
