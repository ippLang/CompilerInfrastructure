// Array rules: the elements of an array literal have the element type (spec 8), the index has an integer type, the
// length is never the left side of an assignment, an index needs an array (spec 8.4), and the value of an owned
// array is an object reference of its own element type (spec 8.1).
// stage: M5
fn mixedElementTypes() {
// expect-error
  i32[] a = { 1, true };
}

fn wrongElementType() {
// expect-error
  str[] names = { 1, 2 };
}

fn indexNotInteger() {
  i32[] a = { 1, 2 };
// expect-error
  i32 x = a[true];
}

fn arrayOfOtherType() {
  i32[] a = { 1, 2 };
// expect-error
  i64[] b = a;
}

fn lengthIsReadOnly() {
  i32[] a = { 1, 2 };
// expect-error
  a.length = 5;
}

fn indexOnNonArray() {
  i32 x = 1;
// expect-error
  i32 y = x[0];
}
