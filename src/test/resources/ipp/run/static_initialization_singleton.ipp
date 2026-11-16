// End-to-end test: while the static fields of S are being computed, a method of S creates an object of S with new in
// the body of S. This is allowed: the initialization of S does not begin again, and S.inst points to the new object
// afterwards (spec 10.6, Objects of the class during initialization; F124 part 5 B). The constructor reads count
// before its line and gets the zero value 0 (spec 10.6, Reading before the line). id is 2, mark is 0 and count is 5,
// so main returns 2 * 10 + 0 * 100 + 5.
// stage: M6
// expect-exit: 25

class S {
  static S inst = make();
  static i32 count = 5;
  i32 id = 2;
  i32 mark = 0;

  S() {
    mark = count;                  // count is before its line here: 0
  }

  static fn S make() {
    return new S();                // in the body of S: allowed while S is being initialized
  }
}

fn i64 main() {
  return cast<i64>(S.inst.id * 10 + S.inst.mark * 100 + S.count);
}
