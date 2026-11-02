// Importing a module that does not exist.
// stage: M7
// expect-error
import does.not.exist;

fn i64 main() {
  return 0;
}
