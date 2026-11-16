// A starting value must not directly read a static field that stands below it, whatever starting value that field
// has: a constant one, one computed at runtime or none (spec 10.6, Reading before the line, Direct read; F124 part 2
// B). The error is reported on the line of the field whose starting value reads.
// stage: M6

class Forward {
// expect-error
  static i32 a = b + 1;                  // b has a constant starting value and stands below
// expect-error
  static i32 c = Forward.d * 2;          // through the name of the class: also a direct read
// expect-error
  static Forward first = owner;          // owner has no starting value and stands below
  static i32 b = 5;
  static i32 d = compute();
  static Forward owner;
  static i32 after = b + d;              // b and d stand above after: no error

  static fn i32 compute() { return 7; }
}
