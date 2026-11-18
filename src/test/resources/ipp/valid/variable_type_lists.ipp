// Variable type lists (spec 19.5, 19.3, 4.1): arguments with and without ref give the elements of the list, args...
// passes the list on as a whole, a parameter of the type @fn (A...) gives the list as well, and a function pointer
// type may end with A....
// stage: M9

fn <A...> work(A... values) { }
fn <C, B...> workAfter(C c, B... b) { }

fn <A...> forward(A... args) {
  work(args...);
  work(1, args...);                // the list of work: i32, then the list of A (F17 A)
  workAfter(1, args...);           // C = i32, the list of B is the list of A
}

fn <A...> run(@fn (A...) f, A... args) {
  f(args...);
}

fn <A...> runFirst(@fn (i32, A...) f, A... args) {
  f(1, args...);
}

fn add(&i32 t, i32 s) { t += s; }
fn addTwice(i32 base, &i32 t, i32 s) { t += base + s; }

fn use() {
  i32 total = 0;
  forward(1, 2);                   // A is the list i32, i32
  forward(ref total, 5);           // A is the list &i32, i32
  run(&add, ref total, 5);         // A is the list &i32, i32; total is 5 afterwards
  runFirst(&addTwice, ref total, 5);
}
