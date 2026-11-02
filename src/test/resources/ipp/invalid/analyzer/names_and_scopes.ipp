// Names must be declared, unique per block and used inside their scope (spec 5.1).
// stage: M4
fn undeclared() {
// expect-error
  i32 y = notDeclared;
}

fn duplicateInSameBlock() {
  i32 x = 1;
// expect-error
  i32 x = 2;
}

fn usedOutsideItsBlock(bool flag) {
  if (flag) {
    i32 inner = 1;
  }
// expect-error
  inner = 2;
}

fn loopVariableAfterLoop() {
  for (i32 i = 0; i < 3; i++) {
  }
// expect-error
  i = 5;
}

fn usedBeforeDeclaration() {
// expect-error
  later = 1;
  i32 later = 0;
}
