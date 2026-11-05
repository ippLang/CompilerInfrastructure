// &f with several functions named f needs a target type, and the target type must be the type of one of them
// (spec 13.3): an argument of an overloaded function, an argument for a parameter whose type contains a type
// parameter and an operand of == next to null or next to another such &f give no target type.
// stage: M9

fn i32 twice(i32 x) { return x * 2; }
fn i64 twice(i64 x) { return x * 2; }
fn run(@fn i32 (i32) g) { }
fn run(@fn i64 (i64) g) { }
fn <T> keep(T value) { }

fn noTarget() {
// expect-error
  @fn f64 (f64) a = &twice;
// expect-error
  run(&twice);
// expect-error
  keep(&twice);
// expect-error
  bool b = &twice == &twice;
// expect-error
  bool c = null == &twice;
}
