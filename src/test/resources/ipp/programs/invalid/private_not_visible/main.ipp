// A declaration without export is only visible in its own module.
// stage: M7
import util;

fn i64 main() {
  i32 ok = util.visible();
// expect-error
  i32 notOk = util.secret();
  return 0;
}
