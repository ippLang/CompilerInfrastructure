// The same character literal twice as a case value of a switch whose selector has the type chr (spec 6.4), and the
// & form of a for-each loop over a str (spec 6.6). Like every file that uses chr, this file has the stage M12 until
// F72 is answered.
// stage: M12

fn stop() { }

fn letters(chr c, str s) {
  switch (c) {
    case 'a' -> stop();
// expect-error
    case 'a' -> stop();                           // the value 'a' in an earlier case clause
    default -> stop();
  }
// expect-error
  for (&chr x : s) { }                            // the elements of a str must not be written
}
