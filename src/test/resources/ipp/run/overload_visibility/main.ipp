// End-to-end test: overloading only over functions, constructors and methods that are visible at the place of the
// call (spec 5.4, 10.2, 12.2; F119 part 7 A with its addition for functions). The modules util, shapes.panel and
// shapes.calc each have two overloads, one of which is not visible in main; 5 fits both, and step 4 of spec 5.4
// would select the one with the parameter i32.
// Each call gives one digit: main sees only the overload with the parameter i64 (digits 1, 3, 5, 7); inside the
// module (or, for the protected g, the package) both are visible and step 4 selects i32 (digits 2, 4, 6, 8).
// main returns 12345678.
// stage: M7
// expect-exit: 12345678
import "util.ipp";
import "shapes/panel.ipp";
import "shapes/calc.ipp";
import "shapes/frame.ipp";

fn i64 main() {
  panel.P p = new panel.P(5);                // P(i64 n): P(i32 n) is visible only in the module shapes.panel
  panel.Box box = new panel.Box();
  return util.f(5) * 10000000                // 1: f(i64 n); f(i32 n) is visible only in the module util
       + util.inside() * 1000000             // 2: in the module util, f(5) calls f(i32 n)
       + p.kind * 100000                     // 3: set by P(i64 n)
       + panel.localKind() * 10000           // 4: in the module shapes.panel, new P(5) calls P(i32 n)
       + box.m(5) * 1000                     // 5: m(i64 n); m(i32 n) is visible only in the module shapes.panel
       + panel.localM() * 100                // 6: in the module shapes.panel, b.m(5) calls m(i32 n)
       + calc.g(5) * 10                      // 7: g(i64 n); protected g(i32 n) is visible only in the package shapes
       + frame.viaPackage();                 // 8: in the package shapes, calc.g(5) calls g(i32 n)
}
