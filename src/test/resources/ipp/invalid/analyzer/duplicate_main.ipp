// A program has exactly one main (spec 5.3).
// stage: M5
fn i64 main() {
  return 0;
}

// expect-error
fn i64 main(i64 argc, @u8[] argv) {
  return 0;
}
