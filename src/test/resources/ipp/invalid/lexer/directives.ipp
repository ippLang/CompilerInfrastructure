// `#` must be directly followed by the name of a directive; names are case-sensitive, and there is no `#if`
// (spec 2.10).
// stage: M1
// expect-error
#definex A
// expect-error
#foo
// expect-error
# define B
// expect-error
#Define C
// expect-error
#switch Target
// expect-error
#if X
