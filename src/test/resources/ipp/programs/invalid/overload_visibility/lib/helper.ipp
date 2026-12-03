// Module lib.helper – package lib, the package of lib.util (spec 5.4, 12.2: a protected function is a candidate in
// every module of its package)
// stage: M7
import "lib/util.ipp";

export fn i32 near() {
// expect-warning
  return util.g(5);                          // both g are visible in the package lib: g(i32 n), with the warning
}
