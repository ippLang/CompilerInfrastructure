// Feature: a generic function whose parameter types, after its type arguments are inserted, are those of a
// candidate that is not generic is no longer a candidate (spec 5.4, step 3)
// stage: M8

fn <T> i32 kind(T x) { return 1; }
fn i32 kind(i32 x) { return 2; }

fn calls(i32 a, i64 b) {
  i32 r1 = kind(a);                // kind(i32 x): the generic kind with T = i32 is no longer a candidate
  i32 r2 = kind(b);                // the generic kind with T = i64, the only candidate
}
