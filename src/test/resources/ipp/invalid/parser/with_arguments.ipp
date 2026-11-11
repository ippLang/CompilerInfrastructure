// with arguments: a method call needs as, other expressions are not allowed, also with as (spec 11.2).
// stage: M6
class N {
  i32 size = 0;
}

class M {
  N n;
  i32 a = 1;

  fn i32 getStart(i32 offset) { return offset * 2; }

  fn callWithoutAs() {
// expect-error
    with n(getStart(5)) { }
  }

  fn expressionArgument() {
// expect-error
    with n(a + 1 as b) { }
  }

  fn literalArgument() {
// expect-error
    with n(5 as five) { }
  }
}
