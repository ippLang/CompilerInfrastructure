// Syntax errors in control-flow statements: the condition of if and while and the head of for stand between (
// and ), and every body is a block (spec 6).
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

fn whileWithoutBraces(i32 x) {
// expect-error
  while (x > 0) x--;
}

fn forWithoutBraces() {
// expect-error
  for (i32 i = 0; i < 3; i++) print("i");
}

fn elseWithoutBraces(i32 x) {
  if (x > 0) {
    print("positive");
// expect-error
  } else print("not positive");
}

fn whileWithoutParentheses(i32 x) {
// expect-error
  while x > 0 { }
}

fn forHeadWithStatement(i32 x) {
// expect-error
  for (break; x < 3; x++) { }
}
