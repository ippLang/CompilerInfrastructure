// Feature: the match statement and the match expression (spec 6, 6.5, 7.6): match conditions of type bool, also
// calls; the new form and the old form with falling through until break; a match statement without default; break
// ends the match; a match expression with yield; a match condition whose value the compiler knows does not make the
// following case clauses an error.
// stage: M4

const i32 LIMIT = 10;

fn wait() { }
fn flush() { }
fn push(i32 item) { }
fn bool isEmpty(i32 size) { return size == 0; }

fn newForm(i32 size, i32 count, i32 item) {
  match {
    case isEmpty(size) -> wait();
    case count > LIMIT -> flush();
    default -> push(item);
  }
}

fn oldForm(i32 count) {
  match {
    case count < 0:
      flush();
    case count == 0:
      wait();
      break;
    case count > LIMIT:
      flush();
  }
}

fn i32 expression(i32 count, i32 low, i32 high) {
  i32 level = match {
    case count < LIMIT -> low;
    default -> { yield high; }
  };
  return level;
}

fn knownCondition(i32 count) {
  match {
    case true -> wait();
    case count > 0 -> flush();
  }
}
