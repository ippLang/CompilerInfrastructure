// Module util (spec 13.3, 12.2: &f and the fourth item of spec 13.3 count only the functions that are visible)
// stage: M9
export fn i64 f(i64 n) { return 1; }                   // visible in every module
fn i64 f(i32 n) { return 2; }                          // no modifier: visible only in the module util

export fn i64 apply(@fn i64 (i64) g) { return g(5); }  // visible in every module
fn i64 apply(@fn i64 (i32) g) { return 0; }            // no modifier: visible only in the module util

export fn i64 inside() {
  @fn i64 (i32) p = &f;                                // both f count here: the declared type selects f(i32 n)
  return p(5);
}
