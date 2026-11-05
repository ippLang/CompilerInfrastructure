// A call with more than one candidate gives a warning when the selected function does not match every argument
// exactly; an argument matches exactly when it is not a literal and has the type of its parameter (spec 5.4).
// Calls with one candidate give no warning.
// stage: M4

fn show(i32 x) { }
fn show(i64 x) { }
fn put(i64 x, i32 y) { }
fn put(i64 x, i64 y) { }

fn calls(i32 a, i64 b) {
  show(a);                         // one candidate: a does not fit i64
  show(b);                         // one candidate
// expect-warning
  show(5);
// expect-warning
  put(b, 7);
  put(b, a);                       // one candidate: a does not fit i64
  put(b, b);                       // one candidate: b does not fit i32
}
