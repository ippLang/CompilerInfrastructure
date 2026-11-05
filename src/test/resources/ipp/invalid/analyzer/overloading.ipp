// Overloading errors (spec 5.4): two functions with the same name and the same parameter types, also with different
// return types or parameter names (reported on the line of the second declaration); a call without a candidate; a
// call for which neither step 4 nor step 5 selects a candidate.
// stage: M4

fn i32 twice(i32 x) { return x * 2; }
// expect-error
fn i64 twice(i32 x) { return 2; }

fn same(i32 a, i64 b) { }
// expect-error
fn same(i32 c, i64 d) { }

fn pick(i8 x) { }
fn pick(i16 x) { }
fn show(i32 x) { }
fn show(i64 x) { }

fn calls(u64 big, u8 small) {
// expect-error
  pick(5);
// expect-error
  pick(40_000);
// expect-error
  show(big);
// expect-error
  show(small);
}
