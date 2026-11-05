// Feature: &f with several functions named f selects one of them by its target type (spec 13.3): starting value
// of a variable, a constant or a field,
// assignment, return, argument of a function that is not overloaded, cast, operand of == and !=; &f with only one
// function named f has the type of that function; a reference parameter &T and a parameter of type T make two
// functions with otherwise equal parameters overloads (spec 5.4)
// stage: M9

fn i32 twice(i32 x) { return x * 2; }
fn i64 twice(i64 x) { return x * 2; }
fn i32 apply(@fn i32 (i32) g, i32 v) { return g(v); }

fn @fn i64 (i64) pick() {
  return &twice;                   // the return type selects twice(i64 x)
}

fn targets() {
  @fn i32 (i32) a = &twice;        // the declared type selects twice(i32 x)
  @fn i64 (i64) b = cast<@fn i64 (i64)>(&twice);
  a = &twice;                      // the type of a
  i32 c = apply(&twice, 3);        // apply is not overloaded: the type of its parameter
  bool d = a == &twice;            // the type of a
  bool e = &twice != b;            // the type of b
  const @fn i32 (i32) f = &twice;
}

class Holder {
  @fn i32 (i32) h = &twice;        // the starting value of a field: the declared type
}

fn i32 square(i32 x) { return x * x; }

fn single() {
  bool s = &square == &square;     // only one function square: &square has its type
}

fn bump(&i32 x) { x = x + 1; }
fn bump(i32 x) { }
