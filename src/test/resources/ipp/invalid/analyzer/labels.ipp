// Label rules (spec 6.1, 6.2).
// stage: M5
fn undefinedLabel() {
// expect-error
  goto nowhere;
}

fn duplicateLabel() {
again:
  print("a");
// expect-error
again:
  print("b");
}

fn breakLabelOnNonLoop(bool flag) {
check:
  if (flag) {
// expect-error
    break check;
  }
}

fn continueLabelNotEnclosing() {
first:
  for (i32 i = 0; i < 3; i++) {
  }
  for (i32 j = 0; j < 3; j++) {
// expect-error
    continue first;
  }
}

fn breakUndefinedLabel() {
  for (i32 i = 0; i < 3; i++) {
// expect-error
    break missing;
  }
}

fn labelInOtherFunction() {
// expect-error
  goto elsewhere;
}

fn other() {
elsewhere:
  print("other");
}
