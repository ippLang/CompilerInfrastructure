// Feature: UTF-8 string literals (spec 2.7, 2.8), including escape sequences that become UTF-8 bytes
// stage: M5

fn utf8() {
  u8[] empty = u8"";
  u8[] ascii = u8"abc";                 // 61 62 63
  u8[] umlaut = u8"äb";                 // C3 A4 62
  u8[] euro = u8"€";                    // E2 82 AC
  u8[] emoji = u8"😀";                  // F0 9F 98 80
  u8[] escaped = u8"line\nä";
  u8[] surrogatePair = u8"😀";
  u8[] escapedUmlaut = u8"ä";      // C3 A4 – an escape sequence becomes UTF-8 bytes as well
  u8[] escapedPair = u8"😀";  // F0 9F 98 80 – a surrogate pair is one character
  u8[] continued = u8"Hello \
                      World";
  u8[] u8copy = ascii;                  // u8copy is an identifier, not a u8 string
}
