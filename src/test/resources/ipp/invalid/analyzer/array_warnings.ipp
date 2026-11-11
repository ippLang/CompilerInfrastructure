// Warnings for arrays: a for loop whose variable takes a value outside a known length (spec 8.4), an object reference
// copied from a local owned array and returned (spec 8.1), and a copy of a reference that is used after delete: a
// warning when one path has the copy, the delete and the use in this order, without y = … between copy and use and
// without x = … between copy and delete, in the cases spec 8.6 fixes. None of these is an error.
// stage: M5

fn loopOutside() {
  i32[] a = {1, 2, 3};
  for (i32 i = 0; i <= 3; i++) {
// expect-warning
    a[i] = 0;
  }
  for (i32 i = 0; i < 3; i++) {
    a[i] = 1;
  }
  for (i32 i = 3; i > 0; i--) {
// expect-warning
    a[i] = 2;
  }
}

fn i32[] returnCopy() {
  i32[] s = {1, 2, 3};
  i32[] r = s;
// expect-warning
  return r;
}

fn useAfterDelete() {
  i32[] q = new i32[2];
  i32[] y = q;
  delete q;
// expect-warning
  i32 v = y[0];
}

fn deleteOnSomePaths(i32[] q, bool c) {
  i32[] y = q;
  if (c) {
    delete q;
  }
// expect-warning
  i32 v = y[0];
}

fn reassignedOnSomePaths(i32[] q, i32[] r, bool c) {
  i32[] y = q;
  delete q;
  if (c) {
    y = r;
  }
// expect-warning
  i32 v = y[0];
}

fn copyAndDeleteOnOneBranch(i32[] q, i32[] r, bool c) {
  i32[] y;
  if (c) {
    y = q;
    delete q;
    y = r;
  } else {
    y = q;
    delete q;
  }
// expect-warning
  i32 v = y[0];
}

fn secondPairCounts(i32[] q, i32[] r) {
  i32[] y = q;
  delete q;
  q = r;
  delete q;
// expect-warning
  i32 v = y[0];
}

fn noWarningAfterReassignment(i32[] q, i32[] r) {
  i32[] y = q;
  y = r;
  delete q;
  i32 v = y[0];
}

fn noWarningWithoutOrder(i32[] q, bool c) {
  i32[] y;
  if (c) {
    y = q;
  } else {
    delete q;
  }
  i32 v = y[0];
}

fn noWarningAfterAssignmentToX(i32[] q) {
  i32[] y = q;
  q = new i32[2];
  delete q;
  i32 v = y[0];
}
