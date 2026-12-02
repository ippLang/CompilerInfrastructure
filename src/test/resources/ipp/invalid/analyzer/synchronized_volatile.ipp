// Rules for synchronized and volatile (spec 14.2, 14.3; 13.1 and 13.3 with synchronized and volatile reference
// parameters, F7 A; 6.1: goto into a synchronized block, in a function (F117 part 2); 10.8: a modifier written twice
// and either of them before a constructor, F123 part 2 A). Another order of the two is not tested (F123 part 1).
// stage: M11
class Account {
  i64 balance = 0;
  synchronized fn deposit(i64 amount) { }        // a synchronized method is allowed (spec 14.5)
  // synchronized before a function stays an error: see lockedFunction at the end of this file
// expect-error
  volatile fn i64 read() { return balance; }
// expect-error
  volatile const i32 LIMIT = 10;                 // a constant never changes
}

fn f(i32 x) {
// expect-error
  synchronized (x + 1) { }                       // only variables and fields can be locked
// expect-error
  synchronized (42) { }
// expect-error
  synchronized (f) { }                           // a function is not a variable
}

fn inc(&i32 v) { v++; }
fn incLocked(&synchronized i32 v) { v++; }

fn modifiers(i32[] values) {
  synchronized i32 locked = 0;
  i32 plain = 0;
// expect-error
  inc(ref locked);                               // the argument is synchronized, the parameter type &i32 is not
// expect-error
  incLocked(ref plain);                          // the parameter type is &synchronized i32, the argument is not
// expect-error
  synchronized (values[0]) { }                   // an array element cannot be locked
// expect-error
  @fn (synchronized i32) p = null;               // only the type of a reference parameter may be synchronized
}

// expect-error
fn copyOnly(volatile i32 n) { }                  // a parameter without & cannot be volatile

fn jumpIn(i32 x) {
// expect-error
  goto inside;                                   // a goto into a synchronized block
  synchronized (x) {
inside:
    x++;
  }
}

fn pointerModifiers() {
// expect-error
  @fn (&i32) q = &incLocked;                     // the function has &synchronized i32, the pointer type has &i32
}

// expect-error
synchronized fn lockedFunction() { }             // synchronized before a function outside a class

class Twice {
// expect-error
  synchronized synchronized i32 lockedTwice = 0;   // synchronized written twice
// expect-error
  volatile volatile i32 seenTwice = 0;           // volatile written twice
// expect-error
  synchronized Twice() { }                       // only protected or export may stand before a constructor
// expect-error
  volatile Twice(i32 n) { }
}
