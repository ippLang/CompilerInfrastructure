// Module util – declarations for top-level name conflict tests (spec 12.3)
// stage: M7
export fn i32 helper() {
  return 1;
}

export class Tag {
  export i32 id = 1;
}

export interface Printable {
  fn i32 code();
}

export const i32 LIMIT = 10;
