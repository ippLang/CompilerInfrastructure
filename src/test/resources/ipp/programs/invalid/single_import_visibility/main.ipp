// Single-declaration imports require visibility in the importing module (spec 12.2, 12.3).
// stage: M7
// expect-error
import secret from "util.ipp";
// expect-error
import pkgHelper from "geometry/3D.ipp";
// expect-error
import missing from "util.ipp";

fn i64 main() {
  return 0;
}
