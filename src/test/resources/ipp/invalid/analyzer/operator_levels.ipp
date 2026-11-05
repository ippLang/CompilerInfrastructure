// The prefix operators (level 2) bind more strongly than the comparisons (level 5) (spec 7.1). The marked line would
// be correct with the other grouping; with the grouping of spec 7.1 an operand has a wrong type (spec 4.3).
// stage: M4

fn f(i32 a, i32 b) {
// expect-error
  bool e1 = !a < b;                // (!a) < b: ! needs an operand of type bool
  bool fine1 = !(a < b);
}
