// Feature: everything together – the example from the language guide
// stage: M5

const i32 LIMIT = 5;

fn i64 factorial(i32 n) {
  i64 result = 1;
  for (i32 i = 2; i <= n; i++) {
    result = result * (i64) i;
  }
  return result;
}

fn i64 main() {
  i64 f = factorial(LIMIT);       // 120
  if (f > 100) {
    print("That is a big number");
  }
  return 0;
}
