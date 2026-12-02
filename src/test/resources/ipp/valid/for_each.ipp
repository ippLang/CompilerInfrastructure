// Feature: the for-each loop (spec 6.6, 6.2): the copy form and the & form over owned arrays and heap arrays, a
// loop over a parameter of type i32[] whose length is known only at runtime, the copy form over a constant owned
// array, the expression after : evaluated once, break, continue and labels.
// stage: M5

const i32[] PRIMES = {2, 3, 5, 7};

fn i32 sum(i32[] values) {
  i32 total = 0;
  for (i32 x : values) {
    total += x;
  }
  return total;
}

fn copies() {
  i32[] values = {1, 2, 3};
  for (i32 x : values) {
    x = 0;
  }
  for (&i32 x : values) {
    x = 0;
  }
  for (i32 p : PRIMES) {
    p = p + 1;
  }
}

fn heap() {
  i64[] h = new i64[4];
  for (&i64 v : h) {
    v = 7;
  }
  delete h;
}

fn evaluatedOnce() {
  i32[] a = new i32[3];
  i32[] b = new i32[5];
  i32[] current = a;
  for (i32 x : current) {
    current = b;
  }
  delete a;
  delete b;
}

fn loops(i32[] values) {
outer:
  for (i32 x : values) {
    for (i32 y : values) {
      if (y > x) {
        continue outer;
      }
      if (x * y > 100) {
        break outer;
      }
    }
    if (x < 0) {
      continue;
    }
    if (x > 50) {
      break;
    }
  }
}
