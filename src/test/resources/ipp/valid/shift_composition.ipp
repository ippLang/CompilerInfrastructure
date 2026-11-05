// Feature: the operators >>, >>=, >>> and >>>= are formed from the tokens > and >= that stand directly one after
// the other, also when all of them come from the same replacement of one macro, and when they stand in the argument
// of a macro, written in the text or coming from another macro (spec 2.9, 7.5)
// stage: M4
#define SHR >>
#define ROR >>>
#define SHIFT_RIGHT(value, width) value >> width
#define ID(x) x

fn shifts(u32 t, i32 n) {
  u32 a = t >> 2;
  u32 b = t >>> 2;
  t >>= 1;
  t >>>= 1;
  u32 c = t SHR 2;
  u32 d = t ROR 3;
  u32 e = SHIFT_RIGHT(t, n);
  u32 h = ID(t >> 2);
  u32 k = ID(t SHR 2);
  bool f = t > 2;
  bool g = t >= 2;
}
