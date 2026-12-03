// Feature: variables and constants (spec 4.1, 5.1)
// stage: M4

const i32 MAX = 100;
const i32 DOUBLE_MAX = MAX * 2;
const f64 PI = 3.14159;
const f64 TAU = PI * 2.0;
const i64 BIG = cast<i64>(MAX) * 1000;
const bool ENABLED = true;
const bool DISABLED = false;
const bool BOTH = ENABLED && !DISABLED;

fn usesConstantDeclaredLater() {
  i32 limit = LATER;                 // global constants are visible before their declaration
}

const i32 LATER = 5;

fn i32 square(i32 x) {
  return x * x;
}

fn variables(i32 param) {
  i32 counter = 0;
  f64 value;                         // without a starting value
  value = 1.5;
  const i32 LOCAL = param * 2;       // local constants may use parameters
  const i32 FROM_CALL = square(3);   // and function calls
  i32 sum = counter + LOCAL + FROM_CALL + MAX;
}

fn scopes(bool flag) {
  i32 a = 1;
  if (flag) {
    i32 b = 2;                       // b only exists inside this block
    a = a + b;
  }
  if (flag) {
    i32 b = 3;                       // a new b in a different block
    a = a + b;
  }
  for (i32 i = 0; i < 3; i++) {
    a = a + i;
  }
  for (i32 i = 0; i < 3; i++) {      // i can be declared again, the first loop's i is gone
    a = a - i;
  }
}
