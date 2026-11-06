// An owned array that is a field is never returned and never deleted (spec 8.1, 8.6).
// stage: M6

class Buffer {
  u8[16] data;

  fn u8[] get() {
// expect-error
    return this.data;
  }

  fn u8[] getWithoutThis() {
// expect-error
    return data;
  }

  fn free() {
// expect-error
    delete data;
  }
}
