// Subfolder is a separate package, so protected declarations are not visible (spec 12.1, 12.2).
// stage: M7
import "geometry/shapes/sub.ipp";

export fn i32 runCheck() {
  i32 ok = sub.pub();
// expect-error
  i32 bad = sub.subOnly();
  return ok;
}
