// Feature: inside a type argument list, the tokens > never form >> or >>>; each > closes a list (spec 7.5, 19.2)
// stage: M8

class Box<T> {
  fn T keep(T x) { return x; }
}

fn nested() {
  Box<Box<i32>> two = new Box<Box<i32>>();
  Box<Box<Box<i32>>> three = new Box<Box<Box<i32>>>();
}
