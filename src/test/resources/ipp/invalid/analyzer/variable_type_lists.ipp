// Variable type lists (spec 19.5, 19.1, 19.3): args only as args... and only as the last argument of a call whose
// last parameter has the type of a variable type list, the elements &T only for reference parameters &T, and a type
// of a reference parameter only as an element of a variable type list.
// stage: M9

class Box<T> { }

fn <A...> work(A... values) { }
fn plain(i32 x) { }
fn show(i32 t, i32 s) { }

fn <A...> run(@fn (A...) f, A... args) {
  f(args...);
}

fn <A...> misuse(A... args) {
// expect-error
  work(args);
// expect-error
  work(args..., 1);
// expect-error
  plain(args...);
}

// expect-error
fn <A...> unused(i32 x) { }

fn wrong() {
  i32 total = 0;
// expect-error
  run(&show, ref total, 5);
// expect-error
  Box<&i32> b = null;
}
