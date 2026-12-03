// End-to-end test: &f and the fourth item of spec 13.3 count only the functions that are visible at the place
// (spec 13.3, 12.2; F119 part 8 A). The module util has two functions f and two functions apply; f(i32 n) and
// apply(@fn i64 (i32) g) are visible only in util.
// Each line gives one digit: in main only f(i64 n) counts for &(util.f) (digit 1), and apply is not overloaded there,
// so &digit gets the target type @fn i64 (i64) (digit 3); inside util both f count, and the declared type
// @fn i64 (i32) selects f(i32 n) (digit 2). main returns 123.
// stage: M9
// expect-exit: 123
import "util.ipp";

fn i64 digit(i64 x) { return 3; }
fn i64 digit(i32 x) { return 9; }
fn i64 use(@fn i64 (i64) g) { return g(5); }
fn i64 use(i32 x) { return 0; }                        // use is overloaded here

fn i64 main() {
  return use(&(util.f)) * 100                          // 1: f(i64 n), the only f visible here
       + util.inside() * 10                            // 2: in the module util, f(i32 n)
       + util.apply(&digit);                           // 3: apply is not overloaded here: digit(i64 x)
}
