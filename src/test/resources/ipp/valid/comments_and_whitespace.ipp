// Feature: whitespace and comments (spec 2.1)
// A line comment runs to the end of the line.
// stage: M4

fn spacing() {
  i32   a   =   1 ;      // extra spaces between tokens are fine
	i32 b = 2;             // a tab at the start of the line
  i32 c =
      3;                 // a statement may span several lines
  i32 d = 4;// a comment directly after code
}

// The last line ends with a comment and no line break