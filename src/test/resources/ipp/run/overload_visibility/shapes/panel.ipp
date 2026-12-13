// Module shapes.panel – package shapes (spec 5.4, 10.2: only visible constructors and methods are candidates)
// stage: M7
export class P {
  export i64 kind = 0;

  export P(i64 n) { kind = 3; }              // visible in every module
  P(i32 n) { kind = 4; }                     // no modifier: visible only in the module shapes.panel
}

export class Box {
  export fn i64 m(i64 n) { return 5; }       // visible in every module
  fn i64 m(i32 n) { return 6; }              // no modifier: visible only in the module shapes.panel
}

export fn i64 localKind() {
  P p = new P(5);                            // both constructors are visible here: P(i32 n) by step 4 of spec 5.4
  return p.kind;
}

export fn i64 localM() {
  Box b = new Box();
  return b.m(5);                             // both methods are visible here: m(i32 n) by step 4 of spec 5.4
}
