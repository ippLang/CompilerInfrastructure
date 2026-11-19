// Syntax errors of named locks and lock lists (spec 14.5): threadlocker at the top level, in an interface and in a
// body, and an empty lock list.
// stage: M11

// expect-error
threadlocker outside;

interface Lockable {
// expect-error
  threadlocker inside;
}

class Account {
  i64 balance = 0;
// expect-error
  synchronized<> fn f() { }

  fn g() {
// expect-error
    threadlocker local;
  }
}
