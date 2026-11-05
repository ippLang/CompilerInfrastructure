// The operand of the prefix operators & and @ must be a single name without a qualification or an expression in
// parentheses, without a postfix part after it; several @ in a row are allowed, a chain of & and @ is not
// (spec 7.2). After each error follows a correct statement, because the parser reports no further error before it
// has read a `;` that it did not skip (design 4.1, row "Folgefehler des Parsers").
// stage: M6

class Node {
  i32 x = 0;
  static i32 created = 0;
}

fn @i32 make() {
  return null;
}

fn f(@Node p, Node o, i32[] numbers, @i32[] r, @@Node pp) {
  i32 v = 1;
// expect-error
  i32 e1 = @p.x;
  i32 ok1 = (@p).x;
// expect-error
  i32 e2 = @p->x;
  i32 ok2 = p->x;
// expect-error
  i32 e3 = @r[1];
  i32 ok3 = @(r[1]);
// expect-error
  i32 e4 = @make();
  i32 ok4 = @(make());
// expect-error
  i32 e5 = @(p).x;
  i32 ok5 = (@(p)).x;
// expect-error
  @i32 e6 = &numbers[2];
  @i32 ok6 = &(numbers[2]);
// expect-error
  @i32 e7 = &(numbers)[2];
  @i32 ok7 = &(numbers[2]);
// expect-error
  @i32 e8 = &o.x;
  @i32 ok8 = &(o.x);
// expect-error
  @i32 e9 = &Node.created;
  @i32 ok9 = &(Node.created);
// expect-error
  @@Node e10 = &@pp;
  @@Node ok10 = pp;
// expect-error
  i32 e11 = @&v;
  i32 ok11 = @(&v);
// expect-error
  i32 e12 = @@pp.x;
  i32 ok12 = (@@pp).x;
}
