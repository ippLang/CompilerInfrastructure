// A field of a function pointer type needs a starting value; an instance field and a static field without one are
// an error on the line of the field (spec 10.1, Fields without a starting value; F118 part 1 C).
// stage: M9

class K {
// expect-error
  @fn i32 () f;
// expect-error
  static @fn i32 (i32) g;
  @fn i32 () ok = null;
}
