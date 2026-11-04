// Feature: functions (spec 4.1, 4.2, 5.2)
// stage: M5

fn sayHello() {
  print("Hello");
}

fn i32 square(i32 x) {
  return x * x;
}

fn i64 add(i64 a, i64 b) {
  return a + b;
}

fn i32 sign(i32 x) {
  if (x > 0) {
    return 1;
  } else if (x < 0) {
    return -1;
  } else {
    return 0;
  }
}

fn earlyExit(bool stop) {
  if (stop) {
    return;
  }
  print("not stopped");
}

fn i64 factorial(i32 n) {
  if (n <= 1) {
    return 1;
  }
  return cast<i64>(n) * factorial(n - 1);
}

fn calls() {
  sayHello();
  i32 nine = square(3);
  i64 sum = add(1, 2);
  i64 hundredTwenty = factorial(5);
  i32 negative = sign(-5);
  earlyExit(true);
}
