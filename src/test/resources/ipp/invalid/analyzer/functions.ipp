// Function rules (spec 5.2): return with and without a value, the end of the body, calls without a value.
// stage: M5
// expect-error
fn i32 missingReturn(i32 x) {
  if (x > 0) {
    return 1;
  }
}

fn valueInVoidFunction() {
// expect-error
  return 1;
}

fn i32 returnsWrongType() {
// expect-error
  return "x";
}

fn i32 square(i32 x) {
  return x * x;
}

fn wrongArguments() {
// expect-error
  i32 a = square("x");
// expect-error
  i32 b = square(1, 2);
// expect-error
  i32 c = square();
// expect-error
  undefinedFunction();
}

fn voidUsedAsValue() {
// expect-error
  i32 x = valueInVoidFunction();
}

fn nothing() {
}

fn i32 returnWithoutValue(bool ok) {
  if (ok) {
// expect-error
    return;
  }
  return 1;
}

fn voidAsOperandArgumentOrBranch(bool ok) {
// expect-error
  i32 y = 1 + nothing();
// expect-error
  i32 z = square(nothing());
// expect-error
  bool b = ok ? nothing() : nothing();
}
