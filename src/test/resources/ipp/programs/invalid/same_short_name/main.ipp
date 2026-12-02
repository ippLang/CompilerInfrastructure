// Two imports must not end with the same short name – one of them needs "as" (spec 12.3).
// stage: M7
import "first/text.ipp";
// expect-error
import "second/text.ipp";

fn i64 main() {
  return 0;
}
