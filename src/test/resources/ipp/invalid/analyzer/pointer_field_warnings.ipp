// A field of a pointer type that is declared without a starting value gives a warning (spec 9.4, warning 1); a field
// with the starting value null gives none.
// stage: M6

class Node {
// expect-warning
  @i32 ptr;
  @i32 other = null;
  i32 value = 0;
}
