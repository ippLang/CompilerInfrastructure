// Module lib.util – package lib (spec 5.4, 10.2, 12.2: only visible functions, constructors and methods are
// candidates)
// stage: M7
export fn i64 f(i64 n) { return n; }         // visible in every module
fn i32 f(i32 n) { return n; }                // no modifier: visible only in the module lib.util

export fn i64 g(i64 n) { return n; }         // visible in every module
protected fn i32 g(i32 n) { return n; }      // protected: visible only in the modules of the package lib

export class Q {
  export Q(i64 n) { }                        // visible in every module
  Q(i32 n) { }                               // no modifier: visible only in the module lib.util

  export fn i64 m(i64 n) { return n; }       // visible in every module
  fn i32 m(i32 n) { return n; }              // no modifier: visible only in the module lib.util
}

export fn i32 inside() {
// expect-warning
  return f(5);                               // both f are visible here: f(i32 n) by step 4, with the warning
}
