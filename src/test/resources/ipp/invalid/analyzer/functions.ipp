// Function rules (spec 5.2).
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
