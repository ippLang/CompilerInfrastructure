// Feature: heap arrays with new T[n], new T[] {…} and new u8"…" (spec 8.2), patterns after new (spec 8.3), the
// delete statement on heap arrays and array elements, also when the operand is null (spec 6, 8.6), defer delete
// (spec 6.3, 8.6)
// stage: M5

const i32 COUNT = 40;
const i32 LAST = 39;

fn i64 compute(i64 index) {
  return index * 2;
}

fn heap(i64 n, u8 small, i16 medium) {
  i32[] a = new i32[n];
  i32[] b = new i32[small];
  i32[] c = new i32[medium];
  i32[] d = new i32[] {1, 2, 3};
  u8[] e = new u8"abc";
  i32[] empty = new i32[0];
  i64 none = empty.length;
  str[] names = new str[3];
  i32[] later;
  later = new i32[5];
  later[4] = 1;
  delete names[1];
  delete a;
  delete b;
  delete c;
  delete d;
  delete e;
  delete empty;
  delete names;
  delete later;
  delete later;
}

fn heapPatterns() {
  i32[] up = new i32[40] {$0 - $39 = $};
  i32[] withConstants = new i32[COUNT] {$0 - $LAST = $ * $ + 4};
  i64[] calls = new i64[3] {$0 - $2 = compute($)};
  f64[] halves = new f64[4] {$0 - $3 = $ * 0.5};
  defer delete up;
  defer delete withConstants;
  defer delete calls;
  defer delete halves;
}
