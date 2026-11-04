// Feature: expressions and operator precedence (spec 4.1, 4.3, 7)
// stage: M5

fn arithmetic(i32 a, i32 b) {
  i32 r1 = a + b * 3;             // a + (b * 3)
  i32 r2 = (a + b) * 3;           // the parentheses come first
  i32 r3 = a - b - 1;             // (a - b) - 1
  i32 r4 = -a + b % 3;
  i32 r5 = a / b * 2;
  f64 r6 = cast<f64>(a) / 2.0;
}

fn comparisons(i32 a, i32 b) {
  bool lt = a < b;
  bool le = a <= b;
  bool gt = a > b;
  bool ge = a >= b;
  bool eq = a == b;
  bool ne = a != b;
}

fn logic(i32 a, i32 b, bool flag) {
  bool both = a < b && b <= 10;
  bool either = a > b || a >= 0;
  bool negated = !flag;
  bool mixed = !(a < b) || flag && a == 0;   // && binds stronger than ||
}

fn shortCircuit(i32 i) {
  i32[] numbers = { 1, 2, 3 };
  if (i < numbers.length && numbers[i] > 0) {
    print("positive");                       // numbers[i] is only read when i is valid
  }
}
