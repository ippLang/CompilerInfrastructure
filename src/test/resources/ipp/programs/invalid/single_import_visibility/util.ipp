// Module util – declarations for single-declaration visibility tests (spec 12.2, 12.3)
// stage: M7
export fn i32 pubFn() {
  return 1;
}

fn i32 secret() {
  return 2;
}
