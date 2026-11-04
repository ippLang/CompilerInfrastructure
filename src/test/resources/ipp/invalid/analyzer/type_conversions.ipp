// No implicit conversions between types; the types of literals (spec 4.1, 4.2).
// stage: M12
fn widening() {
  i32 a = 5;
// expect-error
  i64 b = a;
}

fn intToFloat() {
  i32 a = 5;
// expect-error
  f64 d = a;
}

fn chrVariableToInteger() {
  chr letter = 'a';
// expect-error
  u8 b = letter;
}

fn literalOfWrongType() {
// expect-error
  str s = 5;
// expect-error
  bool b = 1;
// expect-error
  i32 i = "5";
// expect-error
  f32 f = 2.5;
// expect-error
  i32 fromFloat = 2.0;
// expect-error
  chr fromInteger = 65;
}
