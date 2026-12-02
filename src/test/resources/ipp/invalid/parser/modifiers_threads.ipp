// synchronized and volatile written twice (spec 10.8, Combinations; 14.2; F123 part 2 A). The parser reports a
// modifier written twice, as in invalid/parser/modifiers.ipp. Each wrong declaration stands on one line, and a
// correct declaration follows it.
// stage: M11

// expect-error
class LockedTwice { synchronized synchronized i32 count = 0; }

class Fine1 { synchronized i32 count = 0; }

// expect-error
class SeenTwice { volatile volatile i32 seen = 0; }

class Fine2 { volatile i32 seen = 0; }
