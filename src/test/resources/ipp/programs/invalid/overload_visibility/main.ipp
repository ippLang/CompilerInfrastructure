// Overloading only over functions, constructors and methods that are visible at the place of the call (spec 5.4,
// 10.2, 12.2; F119 part 7 A with its addition for functions). main is in another package than lib: of the two
// functions f of lib.util only f(i64 n) is visible here, of the two functions g only g(i64 n), and of the two
// constructors and the two methods m of Q only those with the parameter i64. The functions h are only here so that
// this file has a warning marker and its warnings are compared: the other calls with the literal 5 give no warning.
// stage: M7
import "lib/util.ipp";

fn i64 h(i64 n) { return n; }
fn i32 h(i32 n) { return n; }

fn i64 main() {
  i32 x = 5;
  i64 a = util.f(5);                         // f(i64 n), the only f visible here: no warning
  i64 b = util.g(5);                         // g(i64 n): g(i32 n) is protected, and main is not in the package lib
  util.Q q = new util.Q(5);                  // Q(i64 n), the only constructor of Q visible here: no warning
  i64 r = q.m(5);                            // m(i64 n), the only m visible here: no warning
// expect-error
  i64 c = util.f(x);                         // f(i32 n) is visible only in lib.util; x has the type i32, not i64
// expect-error
  i64 d = util.g(x);                         // g(i32 n) is visible only in the package lib; x has the type i32
// expect-error
  util.Q s = new util.Q(x);                  // Q(i32 n) is visible only in lib.util; x has the type i32
// expect-error
  i64 t = q.m(x);                            // m(i32 n) is visible only in lib.util; x has the type i32
// expect-warning
  i32 e = h(5);                              // both h are visible here: h(i32 n) by step 4, with the warning
  return a + b + r;
}
