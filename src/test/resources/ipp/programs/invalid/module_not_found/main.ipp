// Importing a module that does not exist (spec 12.3).
// stage: M7
// expect-error
import "does/not/exist.ipp";

fn i64 main() {
  return 0;
}
