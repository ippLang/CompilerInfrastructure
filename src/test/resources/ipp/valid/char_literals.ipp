// Feature: character literals (spec 2.6, 2.8), including a single surrogate written as an escape sequence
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
  chr euroEscaped = '\u20AC';   // an escape sequence is one UTF-16 code unit
  chr highSurrogate = '\uD83D'; // a single surrogate is allowed in a chr (spec 2.8)
  u8 asByte = 'a';              // a chr literal adapts to an integer type it fits into
  i32 asInt = 'a';
}
