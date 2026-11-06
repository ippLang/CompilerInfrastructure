// A return, break or continue in a deferred statement must not continue the program outside it, and a name in a
// deferred statement must be valid at the place of the defer statement (spec 6.3, 5.1).
// stage: M5

fn i32 returnInDeferredBlock() {
// expect-error
  defer { return 1; }
  return 0;
}

fn returnWithoutValue(bool flag) {
  defer {
    if (flag) {
// expect-error
      return;
    }
  }
}

fn breakInDefer() {
  for (i32 i = 0; i < 3; i++) {
// expect-error
    defer break;
  }
}

fn continueInDeferredBlock() {
  for (i32 i = 0; i < 3; i++) {
// expect-error
    defer { continue; }
  }
}

fn labeledBreakOut() {
outer:
  for (i32 i = 0; i < 3; i++) {
    defer {
      for (i32 j = 0; j < 3; j++) {
// expect-error
        break outer;
      }
    }
  }
}

fn nameDeclaredLater() {
// expect-error
  defer print(later);
  str later = "x";
}
