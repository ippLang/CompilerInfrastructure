// Feature: diagnostic kind info and dead-code info for unused top-level declarations (spec 20, F74, F217).
// stage: M12

// expect-info
const i32 UNUSED_LIMIT = 10;

fn i32 used(i32 x) {
  return x + 1;
}

// expect-info
fn unusedHelper() { }

fn i64 main() {
  i32 v = used(1);
  return 0;
}
