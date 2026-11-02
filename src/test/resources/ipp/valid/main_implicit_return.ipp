// Feature: main without return (spec 5.3)
// As in C++: reaching the end of main is the same as "return 0;".
// This exception only applies to main.
// stage: M5

fn i64 main() {
  print("no return needed");
}
