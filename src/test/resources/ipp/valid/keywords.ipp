// Feature: the keywords `delete`, `ref`, `cast`, `primitive_type` and `primitive_num`, each used in its place
// (spec 2.3)
// stage: M9

class Box {
  i32 value = 0;
}

fn swap(&i32 a, &i32 b) {
  i32 tmp = a;
  a = b;
  b = tmp;
}

fn <primitive_num D> D twice(D x) {
  return x + x;
}

fn <primitive_type C> bool same(C a, C b) {
  return a == b;
}

fn useKeywords() {
  Box box = new Box();
  delete box;
  i32 x = 1;
  i32 y = 2;
  swap(ref x, ref y);
  i64 wide = cast<i64>(x);
  i32 doubled = twice(x);
  bool equal = same(x, y);
}
