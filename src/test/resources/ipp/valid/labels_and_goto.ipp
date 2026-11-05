// Feature: labels, goto, labeled break and continue (spec 6.1, 6.2)
// stage: M5

fn backwardJump() {
  i32 attempts = 0;
retry:
  attempts++;
  if (attempts < 3) {
    goto retry;
  }
}

fn forwardOutOfLoop() {
  for (i32 i = 0; i < 10; i++) {
    if (i == 5) {
      goto done;
    }
  }
done:
  print("done");
}

fn jumpIntoWhileBody(i32 n) {
  goto inside;                     // allowed: no declaration between here and the label
  while (n > 0) {
  inside:
    n--;
  }
}

fn labelAtEndOfBlock(bool skip) {
  if (skip) {
    goto end;
  }
  print("not skipped");
end:
}

fn jumpBehindEndedScope(bool skip) {
  if (skip) {
    goto after;                    // allowed: x is no longer valid at the label
  }
  if (true) {
    i32 x = 1;
    x++;
  }
after:
  print("after");
}

fn labelWithSameNameAsVariable() {
  i32 loop = 0;
loop:
  loop++;
  if (loop < 3) {
    goto loop;
  }
}

fn labeledBreakAndContinue(i32[] a, i32[] b, i32 n) {
  bool found = false;
outer:
  for (i32 i = 0; i < n; i++) {
    for (i32 j = 0; j < n; j++) {
      if (b[j] < 0) {
        continue outer;
      }
      if (a[i] == b[j]) {
        found = true;
        break outer;
      }
    }
  }
}

fn labeledWhile() {
  i32 n = 0;
search:
  while (n < 10) {
    n++;
    for (i32 k = 0; k < 3; k++) {
      if (k == n) {
        break search;
      }
    }
  }
}
