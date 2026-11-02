// Two imports must not end with the same name – one of them needs "as".
// stage: M7
import first.text;
// expect-error
import second.text;

fn i64 main() {
  return 0;
}
