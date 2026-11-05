// Feature: the operand of the prefix operators & and @ is a single name or an expression in parentheses
// (spec 7.2, 9.1); several @ in a row; @p++ is (@p)++; the binary & (bitwise and) is not affected (spec 7.2, 7.4)
// stage: M6

class Node {
  i32 x = 0;
  @i32 ptr;
  i32 count = 0;
  static i32 created = 0;
}

fn operands(i32[] numbers) {
  Node o = new Node();
  @Node p = &o;
  i32 a = (@p).x;                  // the field x of the object to which p points
  i32 v = 5;
  o.ptr = &v;
  i32 b = @(o.ptr);                // the value to which the field ptr points
  @(i32[]) q = &numbers;
  i32 c = (@q)[1];                 // element 1 of the array to which q points
  @i32[] r = { &v, &a };
  i32 d = @(r[1]);                 // the value to which element 1 of r points
  @i32 e = &(numbers[2]);          // the address of an element
  @i32 g = &(o.count);             // the address of a field
  @i32 h = &(Node.created);        // the address of a static field
  @i32 p2 = &v;
  @@i32 pp = &p2;
  @@pp = 9;                        // several @ in a row
  @p2++;                           // (@p2)++
  i32 k = -@p2;
  i32 m = @p2 + 1;
  i32 n = v & 0xFF;                // the bitwise and
  i32 s = (@(@pp)) & 1;
}
