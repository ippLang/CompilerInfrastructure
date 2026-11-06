// Feature: a defer statement directly in a with block runs when the with block is left; the names in its deferred
// statement are resolved as at the place of the defer statement (spec 6.3, 11.1)
// stage: M6

class Log {
  i32 count = 0;

  fn add() {
    count++;
  }
}

fn useWith(Log log) {
  with log {
    defer add();
    count = 1;
  }
}
