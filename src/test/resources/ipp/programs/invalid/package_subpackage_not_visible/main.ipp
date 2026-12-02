// Entry point importing geometry/user.ipp (spec 12.1, 12.2).
// stage: M7
import "geometry/user.ipp";

fn i64 main() {
  i32 v = user.runCheck();
  return 0;
}
