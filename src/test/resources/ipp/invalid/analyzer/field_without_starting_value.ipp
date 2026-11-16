// A field of an integer type, a floating-point type, chr, bool or a function pointer type needs a starting value; an
// instance field, a static field and an unsafe_static field without one are an error on the line of the field
// (spec 10.1, Fields without a starting value; F118 part 1 C). Fields of a class type, of a pointer type and owned
// arrays need none. chr is left out because files with chr have the stage M12 until F72 is answered; the function
// pointer type is in field_without_starting_value_function_pointer.ipp (stage M9).
// stage: M6

class K {
// expect-error
  i32 n;
// expect-error
  f64 x;
// expect-error
  bool b;
// expect-error
  static i32 count;
// expect-error
  unsafe_static u8 level;
  i32 ok = 0;
  K next;                                // a class type: null until a value is assigned
  @i32 p;                                // a pointer type: null until a value is assigned
  i32[4] buf;                            // an owned array: each element has the zero value
  static str name;                       // str: null until a value is assigned
}
