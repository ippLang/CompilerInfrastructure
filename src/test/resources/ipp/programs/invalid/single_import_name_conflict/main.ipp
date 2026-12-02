// Top-level declarations with the name of a singly imported declaration are errors (spec 12.3).
// stage: M7
import helper from "util.ipp";
import Tag from "util.ipp";
import Printable from "util.ipp";
import LIMIT from "util.ipp";

// expect-error
fn i32 helper(i32 x) {
  return x;
}

// expect-error
class Tag {
  export i32 x = 0;
}

// expect-error
interface Printable {
  fn i32 other();
}

// expect-error
const i32 LIMIT = 20;

fn i64 main() {
  return 0;
}
