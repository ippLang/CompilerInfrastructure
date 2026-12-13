// Module shapes.frame – package shapes, the package of shapes.calc (spec 5.4, 12.2)
// stage: M7
import "shapes/calc.ipp";

export fn i64 viaPackage() {
  return calc.g(5);                          // both g are visible in the package shapes: g(i32 n) by step 4
}
