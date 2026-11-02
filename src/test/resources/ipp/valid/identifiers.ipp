// Feature: identifiers (spec 2.2)
// stage: M4

fn identifiers() {
  i32 counter = 0;
  i32 _tmp2 = 1;          // may start with _ and contain digits
  i32 größe = 2;          // Unicode letters are allowed
  i32 iffy = 3;           // starts like the keyword "if", but is one identifier
  i32 i32value = 4;       // starts like the type "i32"
  i32 u8value = 5;        // starts like the u8 string prefix
  i32 CamelCase = 6;
  i32 _ = 7;
}
