// A modifier written twice and two visibilities before one declaration (spec 10.8, Combinations; F123 part 2 A).
// The parser reports these forms, as it does for the same forms in invalid/parser/module_syntax.ipp.
// stage: M7

// expect-error
export export fn twiceExported() { }

export fn i32 fine() {
  return 1;
}

// expect-error
protected export fn twoVisibilities() { }

export fn i32 fine2() {
  return 2;
}
