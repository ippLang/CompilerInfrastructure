// Feature: modifiers before the declarations that give them a meaning, and allowed combinations (spec 10.2, 10.8): a
// visibility before a constructor, the empty constructor of an exported class, a visibility with static and const,
// final with override, const before a local constant. Another order of the modifiers, final before a method without
// override and the place of unsynced are not fixed yet (spec 10.4, 10.8; F123 parts 1, 3 and 4): this file writes the
// modifiers in the order of spec 10.8 and unsynced only alone.
// stage: M7

export const i32 LIMIT = 100;
protected const i32 HALF = LIMIT / 2;

export abstract class Shape {
  export Shape() { }                           // a visibility before a constructor
  protected Shape(f64 start) { }
  export abstract fn f64 area();
}

export final class Square extends Shape {
  protected static const i32 SIDES = 4;        // a visibility, static and const before a field
  export static i32 created = 0;
  f64 side = 1.0;

  Square(f64 s) {                              // no modifier: visible in this module
    super(s);
    side = s;
    created++;
  }

  export final override fn f64 area() {
    return side * side;
  }

  protected static fn i32 sides() {
    return SIDES;
  }
}

unsynced class Settings { }

export class Empty { }                         // no constructor: its empty constructor is export, as Empty is

protected fn f64 build() {
  const f64 SIDE = 2.0;                        // const before a local constant
  Square s = new Square(SIDE);
  Empty e = new Empty();
  return s.area();
}
