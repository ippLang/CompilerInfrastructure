// main has exactly two allowed forms (spec 5.3):
//   fn i64 main()
//   fn i64 main(i64 argc, @u8[] argv)
// Every definition below has a wrong signature.
// stage: M12

// expect-error
fn main() {
}

// expect-error
fn i32 main() {
  return 0;
}

// expect-error
fn i64 main(i64 argc) {
  return 0;
}

// expect-error
fn i64 main(i32 argc, @u8[] argv) {
  return 0;
}

// expect-error
fn i64 main(i64 argc, str[] argv) {
  return 0;
}

// expect-error
fn i64 main(i64 argc, @chr[] argv) {
  return 0;
}
