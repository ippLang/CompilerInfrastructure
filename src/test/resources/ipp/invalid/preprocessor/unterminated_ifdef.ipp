// A block that is never closed: the error is on the line that opens it (spec 16).
#define A
fn f() { }
// expect-error
#ifdef A
fn g() { }
