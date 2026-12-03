// Invalid import paths, non-identifier file name without "as", "as std" and reserved "std/" (spec 12.1, 12.3).
// stage: M7
// expect-error
import "geometry/3D.ipp";
// expect-error
import "util.ipp" as std;
// expect-error
import "../other.ipp";
// expect-error
import "C:/libs/x.ipp";
// expect-error
import "/libs/y.ipp";
// expect-error
import "geometry\\3D.ipp" as back;
// expect-error
import "util";
// expect-error
import "std/helper.ipp";

fn i64 main() {
  return 0;
}
