// Feature: str values (spec 8.5): the length in UTF-16 code units as i64, == and != compare addresses, literals with
// the same spelling, null; delete of a str, also of one that points to a literal (spec 8.6)
// stage: M5

fn texts(str other) {
  str s = "abc";
  i64 n = s.length;
  i64 two = "😀".length;
  bool sameLiteral = s == "abc";
  bool differentText = s != other;
  str empty = null;
  bool isNull = empty == null;
  delete s;
  delete other;
}
