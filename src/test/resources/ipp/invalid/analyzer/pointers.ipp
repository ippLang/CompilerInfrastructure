// Pointer rules (spec 9).
// stage: M6
fn dereferenceNonPointer() {
  i32 x = 1;
// expect-error
  i32 y = @x;
}

fn addressOfLiteral() {
// expect-error
  @i32 p = &5;
}

fn addressOfExpression(i32 a, i32 b) {
// expect-error
  @i32 p = &(a + b);
}

fn pointerTypeMismatch() {
  i64 big = 1;
// expect-error
  @i32 p = &big;
}

fn pointerIsNotItsValue() {
  i32 x = 1;
// expect-error
  i32 y = &x;
}

fn assignValueToPointerVariable() {
  i32 x = 1;
  @i32 p = &x;
// expect-error
  p = 5;
}

fn arrayOfPointersIsNotPointerToArray() {
  i32[] numbers = { 1, 2 };
// expect-error
  @i32[] wrong = &numbers;
}

fn nullForNonPointer() {
// expect-error
  i32 x = null;
}

fn addTwoPointers() {
  i32[] numbers = { 1, 2 };
  @i32 p = &(numbers[0]);
  @i32 q = &(numbers[1]);
// expect-error
  @i32 sum = p + q;
}

fn multiplyPointer() {
  i32[] numbers = { 1, 2 };
  @i32 p = &(numbers[0]);
// expect-error
  @i32 r = p * 2;
}

fn differenceOfDifferentPointerTypes() {
  i32 a = 1;
  i64 b = 2;
  @i32 p = &a;
  @i64 q = &b;
// expect-error
  i64 d = p - q;
}

fn floatOffset() {
  i32[] numbers = { 1, 2 };
  @i32 p = &(numbers[0]);
// expect-error
  @i32 r = p + 1.5;
}

fn compareDifferentPointerTypes() {
  i32 a = 1;
  i64 b = 2;
  @i32 p = &a;
  @i64 q = &b;
// expect-error
  bool same = p == q;
}

class Counter {
  i32 value = 0;
}

fn arrowOnObjectInsteadOfPointer() {
  Counter c = new Counter();
// expect-error
  c->value = 1;
}

fn dotOnPointerWithoutDereference() {
  Counter c = new Counter();
  @Counter p = &c;
// expect-error
  p.value = 1;
}

fn arrowOnPointerToNonObject() {
  i32 x = 1;
  @i32 p = &x;
// expect-error
  i32 y = p->value;
}

fn arrowToUnknownMember() {
  Counter c = new Counter();
  @Counter p = &c;
// expect-error
  p->missing = 1;
}

fn dereferenceTooOften() {
  i32 x = 1;
  @i32 p = &x;
// expect-error
  i32 y = @@p;
}
