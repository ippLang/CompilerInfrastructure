// A defer statement stands only where a statement may stand: not at the top level and not as the body of if
// without a block; defer is followed by a statement or a block (spec 6.3, 5.1, 6).
// stage: M5

// expect-error
defer print("top");

fn ifWithoutBlock(bool c) {
// expect-error
  if (c) defer print("x");
}

fn deferWithoutStatement() {
// expect-error
  defer }
