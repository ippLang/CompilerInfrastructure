// &f and the fourth item of spec 13.3 count only the functions that are visible at the place (spec 13.3, 12.2;
// F119 part 8 A). Of the two functions f of util only f(i64 n) is visible here, and of the two functions apply only
// apply(@fn i64 (i64) g).
// stage: M9
import "util.ipp";

fn i64 twice(i64 x) { return x * 2; }
fn i32 twice(i32 x) { return x * 2; }
fn i64 use(@fn i64 (i64) g) { return g(1); }
fn i64 use(i32 x) { return 0; }                        // use is overloaded here

fn i64 main() {
  i64 s = use(&(util.f));                  // &(util.f) has the type of f(i64 n), the only f visible here
  i64 r = util.apply(&twice);              // apply is not overloaded here: the target type selects twice(i64 x)
// expect-error
  @fn i32 (i32) q = &(util.f);             // f(i32 n) is not visible here: &(util.f) has the type @fn i64 (i64)
  return s + r;
}
