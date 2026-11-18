// Feature: identifiers (spec 2.2) and words that contain a keyword only as a part or differ from a keyword only in
// letter case (spec 2.3)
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
  i32 deleted = 8;        // contains the keyword delete only as a part
  i32 refs = 9;
  i32 casting = 10;
  i32 primitive = 11;
  i32 primitive_types = 12;
  i32 primitive_number = 13;
  i32 Delete = 14;        // keywords are case-sensitive
  i32 dll_path = 15;
  i32 deferred = 16;      // contains the keyword defer only as a part
  i32 Defer = 17;
  i32 switched = 18;      // contains the keyword switch only as a part
  i32 Switch = 19;
  i32 cases = 20;
  i32 defaults = 21;
  i32 yielded = 22;
  i32 matches = 23;
  i32 threadlockers = 24;
}
