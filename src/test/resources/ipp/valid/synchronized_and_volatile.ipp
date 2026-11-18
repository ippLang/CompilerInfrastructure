// Feature: synchronized and volatile variables, synchronized blocks (spec 14.2, 14.3; 13.1 and 13.3 with
// synchronized and volatile reference parameters, F7 A; 14.3 with a reference parameter, F39 A; 6.1: goto out of a
// synchronized block, in a function because of F117 part 2)
// stage: M11

class Account {
  synchronized i64 balance = 0;          // every single read and write is locked
  volatile bool closed = false;          // visible to all threads at once, never locked
  synchronized volatile i64 visits = 0;  // read without a lock, written under the lock

  fn deposit(i64 amount) {
    balance += amount;                   // one locked step
    visits++;
  }

  fn bool withdraw(i64 amount) {
    synchronized (balance) {             // check and change as one step
      if (balance < amount) {
        return false;                    // the lock is released on every way out of the block
      }
      balance -= amount;
    }
    return true;
  }

  fn i64 seen() {
    return visits;                       // reading needs no lock
  }
}

class Bank {
  static synchronized i64 transfers = 0; // one lock for the whole class

  static fn transfer(Account from, Account to, i64 amount) {
    synchronized (from.balance, to.balance) {   // several at once, always locked in the same order
      if (from.withdraw(amount)) {       // reentrant: withdraw locks from.balance again
        to.deposit(amount);
        transfers++;
      }
    }
  }
}

class Flags {
  volatile i32 hits = 0;

  fn hit() {
    hits++;                              // allowed, not one step; two threads without a fixed order: a data race
  }
}

fn locals() {
  synchronized i32 count = 0;            // local variables can be synchronized too
  i32 plain = 0;
  synchronized (plain) {                 // a block can lock any variable
    plain++;
  }
  count++;
}

fn add(&synchronized i32 total, i32 step) {
  total += step;                         // one step under the lock of the caller's variable
}

fn watch(&volatile bool done) {
  done = true;
}

fn lockCallers(&i32 a) {
  synchronized (a) {                     // locks the variable of the caller (F39 A)
    a++;
  }
}

fn leave(i32 n) {
  i32 plain = 0;
  synchronized (plain) {
    if (n > 0) {
      goto done;                         // out of the block: allowed, the lock is released
    }
    plain++;
  }
done:
}

fn references() {
  synchronized i32 sum = 0;
  volatile bool finished = false;
  i32 plain = 0;
  add(ref sum, 5);                       // the modifiers of the argument and of the parameter are the same
  watch(ref finished);
  lockCallers(ref plain);
  @fn (&synchronized i32, i32) adder = &add;   // the modifiers belong to the function pointer type too
  adder(ref sum, 1);
}
