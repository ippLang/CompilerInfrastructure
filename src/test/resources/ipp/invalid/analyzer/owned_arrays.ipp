// Rules for owned arrays (spec 8.1) and for the starting value of a global constant (spec 5.1); array literals and
// u8 string literals only as starting-value literals or after new (spec 8); new with a length and an array literal
// (spec 8.2); patterns (spec 8.3).
// stage: M5

const i32[] PRIMES = {2, 3, 5};

fn i32 compute() {
  return 1;
}

// expect-error
const i32[] COMPUTED = {compute()};

fn tooLong() {
// expect-error
  i32[2] a = {1, 2, 3};
// expect-error
  u8[2] b = u8"abc";
}

fn zeroLength() {
// expect-error
  i32[0] a;
}

fn runtimeLength(i32 n) {
// expect-error
  i32[n] a;
}

fn assignToOwned() {
  i32[] s = {1, 2};
  i32[] t = {3, 4};
// expect-error
  s = t;
  i32[3] u;
  i32[] r = new i32[3];
// expect-error
  u = r;
}

fn deleteOwned() {
  u8[16] buffer;
// expect-error
  delete buffer;
}

fn i32[] returnOwned() {
  i32[] s = {1, 2};
// expect-error
  return s;
}

fn i32[] returnOwnedInParentheses() {
  i32[3] s;
// expect-error
  return (s);
}

fn i32[] returnGlobalOwned() {
// expect-error
  return PRIMES;
}

// expect-error
fn takesLength(i32[3] a) {
}

// expect-error
fn i32[3] givesLength() {
}

fn constantElements() {
// expect-error
  PRIMES[0] = 1;
// expect-error
  PRIMES[1] += 1;
// expect-error
  PRIMES[2]++;
}

fn takeBytes(u8[] b) {
}

fn u8LiteralOutsideDeclaration(u8[] bytes) {
// expect-error
  bytes = u8"abc";
// expect-error
  takeBytes(u8"abc");
}

fn u8[] returnU8Literal() {
// expect-error
  return u8"abc";
}

fn lengthAndLiteral() {
// expect-error
  i32[] a = new i32[3] {1};
}

fn patternWithoutLength() {
// expect-error
  i32[] a = {$0 - $3 = $};
// expect-error
  i32[] b = new i32[] {$0 = 1};
}

fn patternWithRuntimeLength(i32 n) {
// expect-error
  i32[] a = new i32[n] {$0 = 1};
}

fn patternIndices() {
// expect-error
  i32[] a = new i32[40] {$0 - $5 = 1, $5 = 2};
// expect-error
  i32[] b = new i32[40] {$40 = 1};
// expect-error
  i32[] c = new i32[40] {$5 - $3 = 1};
// expect-error
  i32[10] d = {$0 - $10 = 0};
}

fn patternValueType() {
// expect-error
  i32[] a = new i32[4] {$0 - $3 = true};
}

fn heapElementType() {
// expect-error
  i32[] a = new i32[] {1, true};
}
