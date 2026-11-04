// Feature: block comments (spec 2, 2.1). A block comment may stand on a line of its own, span several lines and
// stand between tokens; like whitespace, it separates tokens. `//` inside a block comment and `/*` inside a line
// comment have no meaning, and `/*` inside a string literal or a text block does not begin a comment. A block
// comment ends at the first `*/` after its `/*`; `/**/` is complete, and `/*/` does not end the comment it begins
// (spec 2.1, first clarification). A line break inside a block comment ends a directive, and a block comment
// before a directive name does not hinder the directive (spec 2.1, second clarification; spec 16.1).
// stage: M5
/* a block comment on a line of its own */
/* a block comment
   over several lines */
/**/
/*/ the star of the opening belongs to it, so this comment ends only here */
#define ONE 1 /* the line break in this comment ends the directive,
                 so ONE is defined as 1 */ const i32 TWO = ONE + 1;
/* before the directive name */ #define THREE 3
/* a block comment that ends on the line
   of the directive name */ #define FIVE 5
#define FOUR /* between the tokens of a directive */ 4

fn i32 sum() {
  i32 /* between tokens */ a = 1;
  i32/**/b = 2;                       // the comment separates the tokens i32 and b
  i32 d = 4; /* // has no meaning inside a block comment, and neither has /* */
  i32 e = 5; // /* has no meaning inside a line comment
  str s = "/* not a comment */";
  str t = """
      /* not a comment either */
      """;
  return a + b + d + e + ONE + TWO + THREE + FOUR + FIVE;
}
