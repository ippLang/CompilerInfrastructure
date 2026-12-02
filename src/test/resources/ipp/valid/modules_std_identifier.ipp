// The identifier std is not a keyword and may be used as a declaration name (spec 12.1).
// stage: M4
fn i32 std() {
  return 1;
}

fn i32 useStd() {
  return std();
}
