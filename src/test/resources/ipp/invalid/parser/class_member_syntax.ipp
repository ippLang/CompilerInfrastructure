// Syntax of members (spec 10.1, 10.5): a destructor has no parameters, no fn and no return type and is never
// called directly; an interface has no destructor and no field; a field declared with const needs a starting value.
// Each wrong declaration stands on one line, so that every error that follows from it is on the marked line.
// stage: M6

class Ok { }
// expect-error
class D1 { ~D1(i32 x) { } }
class Ok1 { }
// expect-error
class D2 { fn ~D2() { } }
class Ok2 { }
// expect-error
class D3 { i32 ~D3() { } }
class Ok3 { }
// expect-error
fn callDestructor(Ok o) { o.~Ok(); }
class Ok4 { }
// expect-error
interface WithDestructor { ~WithDestructor() { } }
class Ok5 { }
// expect-error
interface WithField { i32 x = 0; }
class Ok6 { }
// expect-error
class ConstField { const i32 LIMIT; }
class Ok7 { }
