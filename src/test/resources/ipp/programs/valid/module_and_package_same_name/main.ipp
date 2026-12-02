// Module main – uses both module util and package util (spec 12.1, 12.2, 12.3)
// stage: M7
import "util.ipp";
import "util/helper.ipp";
import "util/extra.ipp";

fn i64 main() {
  i32 a = util.fromModule();
  i32 b = helper.pubVal();
  i32 c = extra.combined();
  return 0;
}
