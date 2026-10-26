// Syntax errors in control-flow statements.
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
