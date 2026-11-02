// Syntax of synchronized blocks (spec 14).
// stage: M11
fn f() {
  i32 a = 0;
// expect-error
  synchronized () { }
// expect-error
  synchronized (a) ;
// expect-error
  synchronized (a,) { }
// expect-error
  synchronized (a { }
}
