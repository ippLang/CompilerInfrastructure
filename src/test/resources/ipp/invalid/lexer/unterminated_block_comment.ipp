// A block comment that is not closed by `*/` before the end of the file is an error (spec 2.1). The error is
// reported on the line of the `/*` (README, section Where an error is reported).
// stage: M1
// expect-error
/* this block comment is never closed:
   it runs to the end of the file
