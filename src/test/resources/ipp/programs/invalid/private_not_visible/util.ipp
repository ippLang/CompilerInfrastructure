// Module util
// stage: M7
export fn i32 visible() {
  return secret();
}

fn i32 secret() {                // no modifier: only visible in this module
  return 42;
}
