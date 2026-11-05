// Feature: pointers (spec 9); the operands of & and @ (spec 7.2); a local variable without a starting value of a
// pointer type or of a type whose values are object references (spec 5.1)
// stage: M12

fn swap(@i32 a, @i32 b) {
  i32 tmp = @a;
  @a = @b;
  @b = tmp;
}

fn pointerToVariable() {
  i32 x = 5;
  @i32 p = &x;                     // p points to x
  @p = 7;                          // x is now 7
  i32 y = @p;                      // y is 7
  @p += 1;                         // x is now 8
  @p++;                            // x is now 9
}

fn pointerToPointer() {
  i32 x = 5;
  @i32 p = &x;
  @@i32 pp = &p;
  @@pp = 9;                        // x is now 9
}

fn functionChangesCallerVariables() {
  i32 x = 1;
  i32 y = 2;
  swap(&x, &y);                    // x is 2, y is 1
}

fn arrayOfPointers() {
  i32 x = 1;
  i32 y = 2;
  @i32[] pointers = { &x, &y };    // [] binds stronger: an array of pointers
  i32 first = @(pointers[0]);      // index first, then dereference; the parentheses are required
  @(pointers[1]) = 5;              // y is now 5
}

fn pointerToArray() {
  i32[] numbers = { 1, 2, 3 };
  @(i32[]) toArray = &numbers;     // parentheses: a pointer to the whole array
  i32 second = (@toArray)[1];      // dereference first, then index
  @i32 element = &(numbers[2]);    // pointer to one element
  @element = 30;
}

fn arithmeticAndIndexing() {
  i32[] numbers = { 10, 20, 30, 40 };
  @i32 p = &(numbers[0]);
  @i32 third = p + 2;              // moves by 2 elements, not 2 bytes
  i32 v1 = @(p + 1);               // 20
  i32 v2 = p[3];                   // 40 – the same as @(p + 3)
  p[1] = 21;                       // numbers is now { 10, 21, 30, 40 }
  p++;                             // p points to numbers[1]
  p += 2;                          // p points to numbers[3]
  p -= 1;                          // p points to numbers[2]
  i64 distance = third - &(numbers[0]); // 2 – difference of two pointers is an i64
  bool before = p < third;
  u8 index = 1;
  i32 v3 = p[index];               // any integer type works as an index or offset
}

fn walkThroughText(@chr text) {
  i64 n = 0;
  while (text[n] != '\0') {        // read until the null character
    n++;
  }
}

fn nullPointers() {
  @i32 p = null;                   // explicitly empty – no warning
  if (p == null) {
    print("empty");
  }
  i32 x = 1;
  p = &x;
  if (p != null) {
    @p = 2;                        // checked before use – no warning
  }
}

fn withoutStartingValue() {
  @i32 q;                          // null until a value is assigned (a warning, spec 9.4)
  str name;                        // null until a value is assigned
}
