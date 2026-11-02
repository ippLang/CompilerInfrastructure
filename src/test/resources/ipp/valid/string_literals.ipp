// Feature: regular string literals (spec 2.7, 2.8)
// stage: M5

fn strings() {
  str empty = "";
  str hello = "Hello, World";
  str withQuotes = "She said \"hi\".";
  str path = "C:\\temp\\file.ipp";
  str escapes = "tab\tnewline\ncr\rnul\0quote\'";
  str unicode = "\u00E4\u00F6\u00FC";
  str emoji = "😀";
  str surrogatePair = "\uD83D\uDE00";
  str loneSurrogate = "\uD83D";             // allowed in str, not in u8
  str notAComment = "// not a comment";
  str continued = "Hello \
                   World";                   // value: "Hello World"
}
