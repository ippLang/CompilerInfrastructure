// Feature: the defer statement (spec 6.3): one deferred statement or a deferred block, several defer statements in
// reverse order, defer in the body of a loop and in the block of if, leaving blocks with return, break and continue,
// a defer statement that is not reached, defer inside a deferred block, break and continue for a loop inside a
// deferred block, names declared before the defer statement; defer delete with a later assignment (spec 8.6)
// stage: M5

fn order() {
  defer print("1");
  defer print("2");
  print("3");
}

fn eachIteration() {
  for (i32 i = 0; i < 3; i++) {
    defer print("b");
    print("a");
  }
}

fn nested(bool early) {
  defer print("c");
  if (early) {
    defer print("b");
    print("a");
    return;
  }
  print("d");
}

fn leaveLoops() {
  for (i32 i = 0; i < 5; i++) {
    defer print("x");
    if (i == 1) {
      continue;
    }
    if (i == 3) {
      break;
    }
  }
}

fn notReached(bool early) {
  if (early) {
    return;
  }
  defer print("x");
}

fn deferredBlock() {
  defer {
    print("first");
    print("second");
  }
  print("body");
}

fn innerDefer() {
  defer {
    defer print("y");
    print("x");
  }
  print("w");
}

fn loopInsideDeferredBlock() {
  defer {
    for (i32 i = 0; i < 3; i++) {
      if (i == 1) {
        continue;
      }
      if (i == 2) {
        break;
      }
    }
  }
}

fn freeLater() {
  i32[] p = new i32[4];
  defer delete p;
  p = new i32[8];
  p[0] = 1;
}

fn namesDeclaredBefore() {
  i32[] data = new i32[2];
  i64 n = 0;
  defer {
    n = data.length;
    delete data;
  }
  data[0] = 5;
}

fn i32 returnWithValue() {
  i32 result = 7;
  defer print("done");
  return result;
}
