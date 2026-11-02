// '#' must be directly followed by the name of a known directive (spec 2.10).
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
