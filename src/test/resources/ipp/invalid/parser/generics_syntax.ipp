// Syntax of type parameter lists (spec 19.1): a variable type list stands at most once and only last, exactly one
// class after extends, implements after extends, no constraint after primitive_type or primitive_num, and no type
// parameter list on a constructor or a destructor.
// stage: M8
class Shape { }
class Circle extends Shape { }
interface Drawable { fn draw(); }

// expect-error
fn <A..., T> late(T x, A... rest) { }

// expect-error
fn <A..., B...> two(A... a) { }

// expect-error
fn <T extends (Shape, Circle)> both(T x) { }

// expect-error
fn <T implements Drawable extends Shape> order(T x) { }

// expect-error
fn <primitive_num T extends Shape> mixed(T x) { }

// expect-error
class Cell<T> { <U> Cell(U v) { } }

// expect-error
class Holder<T> { <U> ~Holder() { } }
