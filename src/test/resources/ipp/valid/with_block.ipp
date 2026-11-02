// Feature: with block (spec 10)
// stage: M6

const i32 GLOBAL_LIMIT = 3;

fn i32 globalHelper(i32 v) {
  return v + GLOBAL_LIMIT;
}

class N {
  i32 size = 1;

  fn k() { print("n"); }

  fn grow() { size++; }
}

class M {
  N n;
  i32 counter = 0;

  fn k() { print("m"); }

  fn i32 getStart(i32 offset) { return offset * 2; }

  M() {
    n = new N();

    with n(k) {                      // k of M passed in – hides N.k
      k();                           // "m"
      this.k();                      // "n"
    }

    with n(k as outerK, counter, getStart(5) as start) {
      k();                           // "n"
      outerK();                      // "m"
      counter += start;              // changes M.counter
    }

    with n {                         // no arguments: no parentheses
      grow();
      size = size + GLOBAL_LIMIT;    // globals are visible without passing
      i32 local = globalHelper(size);
    }
  }

  fn sharedVariable() {
    i32 x = 1;
    with n(x) {
      x = 5;                         // changes x outside – not a copy
    }
  }

  fn getterWithExpressionArgument(i32 i) {
    with n(getStart(i + 1) as start) {
      size = start;
    }
  }

  fn i32 returnFromWith() {
    with n {
      return size;                   // ends returnFromWith
    }
  }

  fn breakAndContinueInsideWith() {
    for (i32 i = 0; i < 10; i++) {
      with n(i) {
        if (i == 5) {
          break;                     // leaves the for loop around the with block
        }
        continue;
      }
    }
  }

  fn gotoOutOfWith() {
    with n {
      goto after;
    }
  after:
    print("after");
  }
}
