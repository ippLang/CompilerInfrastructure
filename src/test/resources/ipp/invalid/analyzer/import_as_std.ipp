// Importing a module with "as std" is an error (spec 12.3).
// stage: M7
// expect-error
import <std.ipp> as std;

fn i32 ok() {
  return 0;
}
