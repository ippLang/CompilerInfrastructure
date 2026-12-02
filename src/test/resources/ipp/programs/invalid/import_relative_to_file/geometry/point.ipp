// Paths in "..." are relative to the source folder, not the importing file (spec 12.3).
// stage: M7
// expect-error
import "line.ipp";

export fn i32 check() {
  return 0;
}
