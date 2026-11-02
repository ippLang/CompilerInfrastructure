// Feature: character literals (spec 2.6, 2.8)
// stage: M12

fn chars() {
  chr letter = 'A';
  chr umlaut = 'ä';
  chr digit = '7';
  chr space = ' ';
  chr doubleQuote = '"';        // no escape needed inside single quotes
  chr apostrophe = '\'';
  chr newline = '\n';
  chr tab = '\t';
  chr carriageReturn = '\r';
  chr nul = '\0';
  chr backslash = '\\';
  chr euro = '€';
  u8 asByte = 'a';              // a chr literal adapts to an integer type it fits into
  i32 asInt = 'a';
}
