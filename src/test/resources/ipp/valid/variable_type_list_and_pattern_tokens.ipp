// Feature: the token `...` in a variable type list and the token `$` in an array pattern (spec 2.9)
// stage: M8

fn <A...> work(A... values) {
}

fn <A...> forward(A... args) {
  work(args...);
}

fn tokens() {
  i32[4] counted = {$0 - $3 = $};
  forward(1, 2);
}
