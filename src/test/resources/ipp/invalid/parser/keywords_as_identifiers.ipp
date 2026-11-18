// A keyword is never an identifier (spec 2.2, 2.3), also the keywords `delete`, `ref`, `cast`, `primitive_type`,
// `primitive_num`, `defer`, `unsynced`, `switch`, `case`, `default`, `yield`, `match` and `threadlocker`. After each
// error a correct declaration follows, so that the parser reports errors again (after it has skipped to `;` or `}`).
// stage: M4
fn f() {
// expect-error
  i32 delete = 1;
  i32 ok1 = 0;
// expect-error
  i32 ref = 2;
  i32 ok2 = 0;
// expect-error
  i32 cast = 3;
  i32 ok3 = 0;
// expect-error
  i32 primitive_type = 4;
  i32 ok4 = 0;
// expect-error
  i32 primitive_num = 5;
  i32 ok5 = 0;
// expect-error
  i32 class = 6;
  i32 ok6 = 0;
// expect-error
  i32 DLL_PATH = 7;
  i32 ok7 = 0;
// expect-error
  i32 defer = 8;
  i32 ok8 = 0;
// expect-error
  i32 unsynced = 9;
  i32 ok9 = 0;
// expect-error
  i32 switch = 10;
  i32 ok10 = 0;
// expect-error
  i32 case = 11;
  i32 ok11 = 0;
// expect-error
  i32 default = 12;
  i32 ok12 = 0;
// expect-error
  i32 yield = 13;
  i32 ok13 = 0;
// expect-error
  i32 match = 14;
  i32 ok14 = 0;
// expect-error
  i32 threadlocker = 15;
  i32 ok15 = 0;
}
