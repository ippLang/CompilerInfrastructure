// Errors with \ outside directives and literals, and \ followed by space or comment on a directive line
// (spec 2, spec 16.1).
// stage: M4
#define OK 1 \
  + 2

// expect-error
#define BAD_SPACE 1 \ 2

// expect-error
#define BAD_COMMENT 1 \ // comment

// expect-error
#define BAD_DIRECT_COMMENT 1 \// comment

// expect-error
#define BAD_BLOCK_COMMENT 1 \ /* comment */

fn f() {
// expect-error
  i32 x = 1 \
  + 2;
}
