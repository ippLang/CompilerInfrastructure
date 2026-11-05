// Feature: overloaded functions (spec 5.4): their parameters differ in number or in type; a call with one candidate
// calls it (calls in this file give no warning)
// stage: M4

fn i32 show(i32 x) { return 1; }
fn i32 show(i64 x) { return 2; }
fn i32 show(i32 x, i32 y) { return 3; }
fn i32 show(f64 x) { return 4; }
fn i32 show(bool x) { return 5; }

fn i32 twice(i32 x) { return x * 2; }
fn i64 twice(i64 x) { return x * 2; }

fn i32 count() { return 0; }
fn i32 count(i32 a) { return a; }

fn calls(i32 a, i64 b, f64 c, bool d) {
  i32 r1 = show(a);                // show(i32 x): the only candidate, a does not fit i64
  i32 r2 = show(b);                // show(i64 x): the only candidate
  i32 r3 = show(a, a);             // show(i32 x, i32 y): the only candidate with two parameters
  i32 r4 = show(c);                // show(f64 x)
  i32 r5 = show(d);                // show(bool x)
  i32 r6 = show(2.5);              // the floating-point literal has the type f64: the only candidate
  i32 r7 = show(5_000_000_000);    // the value fits i64 but not i32: the only candidate is show(i64 x)
  i32 r8 = twice(a);
  i64 r9 = twice(b);
  i32 r10 = count();
  i32 r11 = count(a);
}
