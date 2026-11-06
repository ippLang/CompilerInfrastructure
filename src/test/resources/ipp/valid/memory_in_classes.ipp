// Feature: owned arrays as instance fields and static fields and their elements (spec 8.1, 8.4); an object reference
// to an owned array field that is returned (spec 8.1); delete of a field and of an object (spec 8.6)
// stage: M6

class Buffer {
  u8[16] data;
  static i32[4] shared;
  i32[] heap;

  Buffer() {
    heap = new i32[8];
  }

  fn u8[] view() {
    u8[] r = data;
    return r;
  }

  fn release() {
    delete heap;
  }
}

fn useBuffer() {
  Buffer b = new Buffer();
  b.data[0] = 1;
  Buffer.shared[3] = 2;
  u8[] v = b.view();
  b.release();
  delete b;
}
