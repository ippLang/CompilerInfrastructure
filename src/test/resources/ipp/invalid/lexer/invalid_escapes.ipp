// Escape sequences that do not exist or are incomplete.
// stage: M12
fn f() {
// expect-error
  str unknown = "a\qb";
// expect-error
  str shortUnicode = "\u12";
// expect-error
  str notHex = "\uZZZZ";
// expect-error
  str hexByteNotSupported = "\x41";
// expect-error
  chr unknownInChar = '\q';
  str fine = "still ok";
}
