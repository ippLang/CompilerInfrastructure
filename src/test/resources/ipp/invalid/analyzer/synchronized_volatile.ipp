// Rules for synchronized and volatile (spec 14).
// stage: M11
class Account {
  i64 balance = 0;
// expect-error
  synchronized fn deposit(i64 amount) { }        // only variables and blocks – no synchronized methods
// expect-error
  volatile fn i64 read() { return balance; }
// expect-error
  volatile const i32 LIMIT = 10;                 // a constant never changes
// expect-error
  volatile synchronized i64 wrongOrder = 0;      // the order is synchronized volatile
// expect-error
  synchronized synchronized i64 twice = 0;
}

fn f(i32 x) {
// expect-error
  synchronized (x + 1) { }                       // only variables and fields can be locked
// expect-error
  synchronized (42) { }
// expect-error
  synchronized (f) { }                           // a function is not a variable
}
