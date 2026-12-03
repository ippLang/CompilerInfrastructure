// Module util.extra – same package util as util.helper (spec 12.1, 12.2, 12.3)
// stage: M7
import "util/helper.ipp";

export fn i32 combined() {
  return helper.pubVal() + helper.pkgVal();
}
