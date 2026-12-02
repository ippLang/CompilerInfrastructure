// Feature: a switch whose selector has the type chr, with character literals as case values (spec 6.4), and a
// for-each loop over a str, whose elements are its UTF-16 code units of type chr (spec 6.6). Like every file that
// uses chr, this file has the stage M12 until F72 is answered.
// stage: M12

fn stop() { }
fn fail() { }

fn letters(chr c, str s) {
  switch (c) {
    case 'a', 'b' -> stop();
    default -> fail();
  }
  for (chr x : s) {
    switch (x) {
      case 'x' -> stop();
      default -> fail();
    }
  }
}
