// Feature: synchronized and volatile variables, synchronized blocks (spec 14)
// stage: M11

class Account {
  synchronized i64 balance = 0;          // every single access is locked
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
    hits++;                              // allowed, as in Java – but not safe between threads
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
