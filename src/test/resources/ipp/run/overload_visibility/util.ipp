// Module util (spec 5.4, 12.2: only visible functions are candidates)
// stage: M7
export fn i64 f(i64 n) { return 1; }         // visible in every module
fn i64 f(i32 n) { return 2; }                // no modifier: visible only in the module util

export fn i64 inside() {
  return f(5);                               // both f are visible here: f(i32 n) by step 4 of spec 5.4
}
