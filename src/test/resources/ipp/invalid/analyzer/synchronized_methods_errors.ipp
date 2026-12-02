// Errors of synchronized methods and named locks (spec 14.5): this in the lock list of a static method, a name in a
// lock list that is neither a field nor a named lock nor a parameter, a named lock as a value, a named lock without
// static in a static method.
// stage: M11

class Account {
  threadlocker money;
  i64 balance = 0;
  static i64 accounts = 0;

// expect-error
  static synchronized<this> fn total() { accounts++; }    // this in a static method
// expect-error
  synchronized<nothing> fn f() { }                        // nothing is neither a field nor a named lock

  fn g() {
// expect-error
    i64 x = money;                                        // a named lock is not a value
  }

  static fn h() {
// expect-error
    synchronized (money) { }                              // a named lock without static in a static method
  }
}
