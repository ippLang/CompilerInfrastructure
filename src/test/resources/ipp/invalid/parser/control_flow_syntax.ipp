// Syntax errors in control-flow statements.
// stage: M5
fn missingParentheses(i32 x) {
// expect-error
  if x > 0 { }
}

fn elseWithoutIf() {
// expect-error
  else { }
}

fn gotoWithoutLabel() {
// expect-error
  goto ;
}

fn missingBraces(i32 x) {
// expect-error
  if (x > 0) print("positive");
}
