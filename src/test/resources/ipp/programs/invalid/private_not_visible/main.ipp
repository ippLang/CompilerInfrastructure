// A declaration without export is only visible in its own module (spec 12.2).
// stage: M7
import "util.ipp";

fn i64 main() {
  i32 ok = util.visible();
// expect-error
  i32 notOk = util.secret();
  return 0;
}
