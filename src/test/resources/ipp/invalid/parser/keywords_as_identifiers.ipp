// A keyword is never an identifier (spec 2.2, 2.3), also the keywords `delete`, `ref`, `cast`, `primitive_type`,
// `primitive_num`, `defer` and `unsynced`. A correct declaration follows each error, so that the parser reports errors
// again (it is silent after a syntax error until it has read a `;` or `}` that it did not skip).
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
}
