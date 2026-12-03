// Module util – coexists with package util/ (spec 12.1, 12.2)
// stage: M7
export class Box {
  export i32 std = 1;
}

export fn i32 fromModule() {
  Box b = new Box();
  return b.std;
}
