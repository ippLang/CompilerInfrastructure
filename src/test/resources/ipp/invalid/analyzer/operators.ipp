// Operators only work on the types the spec allows (spec 4.1, 4.3).
// stage: M12
fn unaryMinusOnUnsigned() {
  u32 y = 1;
// expect-error
  u32 z = -y;
}

fn remainderOnFloat() {
// expect-error
  f64 r = 5.0 % 2.0;
}

fn arithmeticOnChr() {
  chr c = 'a';
// expect-error
  chr d = c + c;
}

fn arithmeticOnBool() {
// expect-error
  bool b = true + false;
}

fn arithmeticOnStr() {
// expect-error
  str s = "a" - "b";
}

fn conditionNotBool(i32 count) {
// expect-error
  if (count) { }
// expect-error
  while (1) { }
// expect-error
  for (i32 i = 0; i; i++) { }
}

fn logicalOnNumbers(i32 a) {
// expect-error
  bool b = a && true;
// expect-error
  bool c = !a;
}

fn compareDifferentTypes(i32 a, str s) {
// expect-error
  bool b = a == s;
}

fn orderOnlyForNumbers(str s, str t) {
// expect-error
  bool before = s < t;
}
