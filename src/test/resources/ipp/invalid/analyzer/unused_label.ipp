// A label that is never used is a warning, not an error (spec 6.x).
// stage: M5
fn f() {
// expect-warning
unused:
  print("label is never used");
}
