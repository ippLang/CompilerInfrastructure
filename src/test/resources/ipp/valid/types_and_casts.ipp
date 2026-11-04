// Feature: data types, casts, literals and type rules (spec 3, 4.1, 4.2, 4.3)
// stage: M12

fn types() {
  i8 a = -128;
  i16 b = 32_767;
  i32 c = -2_147_483_648;
  i64 d = 9_223_372_036_854_775_807;
  u8 e = 255;
  u16 f = 65_535;
  u32 g = 4_294_967_295;
  u64 h = 18_446_744_073_709_551_615;
  f32 i = 1.5f;
  f64 j = 2.5;
  chr k = 'k';
  bool l = true;
  bool m = false;
  str n = "n";
}

// The smallest value of a signed type: "-" is an operator, but "-" directly
// before an integer literal counts with it as one literal (spec 4.2).
fn minimumValues() {
  i8 minI8 = -128;
  i16 minI16 = -32_768;
  i32 minI32 = -2_147_483_648;
  i64 minI64 = -9_223_372_036_854_775_808;
  i32 spaced = - 5;                    // a space after the minus changes nothing
}

// The casts from chr depend on the open question F85, part 1.
fn casts(i32 c, u32 g, f64 j, chr k) {
  i64 widened = cast<i64>(c);
  f64 converted = cast<f64>(c);
  i32 fromFloat = cast<i32>(j);
  u8 fromChr = cast<u8>(k);
  i32 nextCode = cast<i32>(k) + 1;     // 1 gets the type i32 from the other operand
  bool compared = cast<i64>(c) < cast<i64>(g);   // signed and unsigned only after a cast
}

fn literalsAndChr(chr letter) {
  u8 code = 'a';                       // a character literal gets the type u8
  bool isA = letter == 'a';            // chr values may be compared with ==
  bool isNotB = letter != 'b';
}

fn overflowWrapsAround() {
  u8 v = 255;
  v++;                                 // v is now 0 – not an error
  i8 w = 127;
  w++;                                 // w is now -128
}
