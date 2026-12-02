// synchronized methods and named locks (spec 14.5, 14.2, 14.3): a synchronized method without a lock list and a
// static one, threadlocker with and without static, lock lists with named locks, with fields (also an inherited and a
// static one), with this, with this+ and mixed, blocks that lock a named lock, a synchronized method that calls
// itself. No lock list stands together with another modifier (F141 part 9).
// stage: M11

class Base {
  i64 total = 0;
}

class Account extends Base {
  threadlocker money, vault;
  static threadlocker registry;
  i64 balance = 0;
  i64 limit = 100;
  static i64 accounts = 0;

  synchronized fn deposit(i64 n) { balance += n; }
  synchronized<money> fn withdraw(i64 n) { balance -= n; }
  synchronized<balance, limit> fn reset() { balance = 0; limit = 100; }
  synchronized<total, accounts> fn count() { total++; accounts++; }
  synchronized<this> fn audit() { limit = balance; }
  synchronized<this+> fn auditAll() { total = balance; }
  synchronized<money, vault, this> fn mixed() { limit = balance; }
  static synchronized fn created() { accounts++; }

  synchronized fn i64 sum(i64 n) {
    if (n <= 0) {
      return 0;
    }
    return n + sum(n - 1);                        // takes its own method lock again
  }

  fn lockBlock() {
    synchronized (money) {
      balance++;
    }
  }

  static fn register() {
    synchronized (registry) {
      accounts++;
    }
  }
}
