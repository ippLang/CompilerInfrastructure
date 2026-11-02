// Feature: integer literals (spec 2.4)
// stage: M4

fn integers() {
  i32 decimal = 1234;
  i32 zero = 0;
  i32 hex = 0xFF;
  i32 hexMixedCase = 0xaBcD;
  i32 binary = 0b1010;
  i32 octal = 0o17;
  i32 million = 1_000_000;
  i32 hexGrouped = 0xFF_FF;
  i32 binaryGrouped = 0b1111_0000;
  i32 leadingZero = 017;            // 17 – a leading 0 is not octal
  i64 big = 9_000_000_000;          // literal adapts to i64
  u8 maxByte = 255;
}
