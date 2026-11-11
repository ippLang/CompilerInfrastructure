// with arguments: a method call needs as, other expressions are not allowed, also with as (spec 11.2).
// Each wrong with block stands with its whole class on one line, and a correct declaration follows, so that every
// error that follows from it is on the marked line.
// stage: M6
class N {
  i32 size = 0;
}

// expect-error
class C1 { N n; fn i32 getStart(i32 offset) { return offset * 2; } fn f() { with n(getStart(5)) { } } }
class Ok1 { }
// expect-error
class C2 { N n; i32 a = 1; fn f() { with n(a + 1 as b) { } } }
class Ok2 { }
// expect-error
class C3 { N n; fn f() { with n(5 as five) { } } }
class Ok3 { }
