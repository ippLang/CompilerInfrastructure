// Module util (spec 13.3, 12.2): in this module both functions f and both functions apply are visible and count
// stage: M9
export fn i64 f(i64 n) { return n; }                   // visible in every module
fn i32 f(i32 n) { return n; }                          // no modifier: visible only in the module util

export fn i64 apply(@fn i64 (i64) g) { return g(1); }  // visible in every module
fn i64 apply(@fn i32 (i32) g) { return 2; }            // no modifier: visible only in the module util

export fn i64 inside() {
  @fn i32 (i32) p = &f;                                // both f count here: the declared type selects f(i32 n)
// expect-error
  i64 a = apply(&f);                       // both apply count here: apply is overloaded, &f has no target type
  return 0;
}
