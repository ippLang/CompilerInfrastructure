# i++ – Language Specification, Version 1 (Draft)

## 1. Source Files

- File extension `.ipp`, encoding UTF-8.
- A line break is `\n`, `\r\n` or `\r`. Inside strings and text blocks every line break
  stands for `\n`.
- Every file is a module (section 12).

## 2. Lexical Structure

### 2.1 Whitespace and Comments
- Whitespace: space, tab, line break. Separates tokens, otherwise has no meaning.
- Comment: `//` up to the end of the line.

### 2.2 Identifiers
- Start with a letter (Unicode) or `_`, followed by letters, digits or `_`.
- Keywords cannot be used as identifiers. A keyword that is only part of a longer word
  (`classic`, `unsafe_casting`) is an identifier.

### 2.3 Keywords
```
fn const return if else while for break continue goto true false null
class new this with as extends implements interface abstract final override super
static unsafe_static instanceof unsafe_cast
import export protected
i8 i16 i32 i64 u8 u16 u32 u64 f32 f64 chr bool str
```

### 2.4 Integer Literals
| Form    | Example  | Value |
|---------|----------|-------|
| decimal | `1234`   | 1234  |
| hex     | `0xFF`   | 255   |
| binary  | `0b1010` | 10    |
| octal   | `0o17`   | 15    |

- `_` may be used as a separator between digits: `1_000_000`, `0xFF_FF`.
  Not at the start, not at the end, not directly after the prefix.
- A leading `0` has no special meaning: `017` is 17.
- There are no negative literals: in `-128` the `-` is an operator (see 4.2).

### 2.5 Floating-Point Literals
| Form          | Example          | Type  |
|---------------|------------------|-------|
| with point    | `3.14`, `3.`     | `f64` |
| with exponent | `1.5e10`, `2e-3` | `f64` |
| suffix `f`    | `3.14f`, `1f`    | `f32` |

### 2.6 Character Literals (`chr`)
- Exactly one UTF-16 code unit in single quotes: `'A'`, `'ä'`, `'\n'`.
- Characters outside 16 bits (e.g. emoji) are an error.

### 2.7 String Literals
| Form            | Type   | Encoding                       |
|-----------------|--------|--------------------------------|
| `"Text"`        | `str`  | UTF-16                         |
| `u8"Text"`      | `u8[]` | UTF-8, 1–4 bytes per character |
| `"""` … `"""`   | `str`  | text block                     |
| `u8"""` … `"""` | `u8[]` | text block                     |

- Regular strings must not contain a line break, except after `\`:
  ```
  str s = "Hello \
           World";       // results in "Hello World" – leading whitespace of the next line is dropped
  ```
- Text blocks: after the opening `"""` only whitespace may follow up to the end of the line.
  Single `"` are allowed; only `"""` closes the block. The common indentation of all
  lines is removed (as in Java).

### 2.8 Escape Sequences (in strings, text blocks and `chr`)
| Escape                | Meaning                                  |
|-----------------------|------------------------------------------|
| `\n` `\t` `\r`        | line feed, tab, carriage return          |
| `\0`                  | null character                           |
| `\\` `\"` `\'`        | `\`, `"`, `'`                            |
| `\uXXXX`              | UTF-16 code unit, exactly 4 hex digits   |
| `\` + line break      | line continuation (strings only)         |

- Any other escape is an error.
- In `u8"…"` a lone surrogate (`\uD800`–`\uDFFF` without its partner) is an error.

### 2.9 Operators and Punctuation
```
+  -  *  /  %  =  +=  -=  *=  /=  ++  --
== !=  <  <=  >  >=  &&  ||  !
@  &  ->
(  )  {  }  [  ]  ,  ;  .  :
```

## 3. Data Types

| Type                   | Meaning                          | Size         |
|------------------------|----------------------------------|--------------|
| `i8` `i16` `i32` `i64` | signed integer                   | 1/2/4/8 byte |
| `u8` `u16` `u32` `u64` | unsigned integer                 | 1/2/4/8 byte |
| `f32` `f64`            | floating point (IEEE 754)        | 4/8 byte     |
| `chr`                  | one UTF-16 code unit             | 2 byte       |
| `bool`                 | `true` / `false`                 | 1 byte       |
| `str`                  | UTF-16 text, immutable           | –            |
| `T[]`                  | fixed-length array (section 8)   | –            |
| `@T`                   | pointer to `T` (section 9)       | –            |
| class name             | object of a class (section 10)   | –            |

## 4. Type Rules

### 4.1 Conversions
- **No implicit conversions.** Both sides of `+`, `==`, `=` etc. have the same type.
  Conversion by cast: `(i64) x`.
- The only exception: an object of a class can be used where one of its superclasses or
  interfaces is expected (upcast, section 10.3).
- **Never mix signed and unsigned:** `i32 + u32` is an error.

### 4.2 Literals
- An integer or `chr` literal may be used for any integer type its value fits into
  (`u8 b = 'a';` is allowed, `u8 b = 300;` is an error).
- Without context: integer = `i32`, floating point = `f64`.
- As in C, the range check of `-literal` uses the value of the whole expression:
  `i8 a = -128;` is allowed, `i8 c = -129;` and `u32 d = -1;` are errors.

### 4.3 Other Rules
- Unary `-` only for signed integers and floating-point numbers.
- Overflow wraps around: `u8` 255 + 1 = 0, `i8` 127 + 1 = −128.
- Conditions of `if`, `while`, `for` are `bool`. `&&`, `||`, `!` take and return `bool`.
- `%` only for integers. `chr` and `bool` cannot be used in arithmetic, only compared.

## 5. Declarations

### 5.1 Variables and Constants
```
i32 counter = 0;
f64 value;                      // without initial value
const i32 MAX = 100;            // must be initialized, immutable afterwards
```
- Local variables are valid from their declaration to the end of their block. The same
  name twice in one block is an error. The variable of a `for` head belongs to the loop.
- Global `const` (outside of functions and classes) need a value known at compile
  time: literals, other constants, operators, casts. They are visible in the whole file,
  also above their declaration.
- Local `const` may use any value; they only promise that the value does not change.
- At the top level of a file only imports, functions, classes, interfaces and global
  constants may stand.

### 5.2 Functions
```
fn functionName() { … }                 // no return value
fn i64 factorial(i32 n) { … }           // return type between fn and name
```
- Functions with a return type need a `return` with a value on every path.
- Functions without a return type may use `return;` to stop early.

### 5.3 The main Function
Every program starts in `main`. Exactly two forms are allowed:
```
fn i64 main() { … }
fn i64 main(i64 argc, @u8[] argv) { … }
```
- A program has exactly one `main`. A module without `main` is allowed.
- Any other signature is an error.
- The return value is the exit code of the program, as in C++. On Linux and macOS only
  the lowest 8 bits reach the caller, on Windows the lowest 32 bits.
- Reaching the end of `main` is the same as `return 0;`. All other functions with a
  return type need a `return`.
- The arguments follow C: `argc` counts the arguments including the program name,
  `argv[0]` is the program name (may be empty), `argv[1]` … `argv[argc - 1]` point to
  byte sequences ending with a `0` byte, `argv[argc]` is `null`, so `argv.length` is
  `argc + 1`.
- On Linux and macOS the bytes arrive unchanged as delivered by the operating system.
  On Windows the UTF-16 arguments are converted to UTF-8 before `main` starts.

## 6. Statements

```
x = 5;   x += 2;   x++;   x--;   call();
if (condition) { … } else if (…) { … } else { … }
while (condition) { … }
for (i32 i = 0; i < 10; i++) { … }
return value;   return;   break;   continue;
label:   goto label;   break label;   continue label;
with object(…) { … }            // section 11
```
- `=`, `+=`, `++` etc. are only allowed as standalone statements, not inside expressions.
- The braces of `if`, `while` and `for` are always required.
- Each of the three parts of a `for` head may be empty.

### 6.1 Labels and goto
- A label is a name followed by `:`. It stands in front of a statement or at the end of
  a block.
- A label is visible in the whole function, before and after its position. Each label
  name appears only once per function. Labels do not conflict with variable names.
- A label that is never used produces a warning.
- `goto label;` continues at the label. A `goto` to a label that does not exist is an error.
- A `goto` must not skip a variable or constant declaration and land where that variable
  is still valid. As a consequence it cannot jump into a `for` body.
- A `goto` may jump out of a `with` block, but not into one.
- A `goto` cannot leave its function.

### 6.2 Labeled break and continue
- `break label;` and `continue label;` refer to the loop directly behind `label:`.
- That loop must enclose the `break` or `continue`.

## 7. Expressions – Precedence (highest first)

| Level | Operators                                                                   |
|-------|-----------------------------------------------------------------------------|
| 1     | call `f()`, index `a[i]`, member `x.y`, `p->x`, `new`, `unsafe_cast<T>(x)`  |
| 2     | unary `-` `!`, cast `(T) x`, dereference `@p`, address `&x`                 |
| 3     | `*` `/` `%`                                                                 |
| 4     | `+` `-`                                                                     |
| 5     | `<` `<=` `>` `>=` `instanceof`                                              |
| 6     | `==` `!=`                                                                   |
| 7     | `&&`                                                                        |
| 8     | `\|\|`                                                                      |

`&&` and `||` only evaluate the right-hand side if necessary (short-circuit).

## 8. Arrays

```
i32[] numbers = { 1, 2, 3 };
i32 first = numbers[0];
i32 count = numbers.length;
u8[] text = u8"äb";             // 3 elements: C3 A4 62
```
- Fixed length. Arrays are created only by the literal `{ … }`.

## 9. Pointers

### 9.1 Types and Operators
| Code       | Meaning                                                 | C           |
|------------|---------------------------------------------------------|-------------|
| `@i32`     | pointer to `i32`                                        | `int *`     |
| `@@i32`    | pointer to pointer to `i32`                             | `int **`    |
| `@i32[]`   | array of pointers to `i32` (`[]` binds stronger than `@`) | `int *a[]` |
| `@(i32[])` | pointer to an array of `i32`                            | `int (*a)[]`|
| `&x`       | address of `x`                                          | `&x`        |
| `@p`       | the value `p` points to, readable and assignable        | `*p`        |
| `p->x`     | the same as `(@p).x`                                    | `p->x`      |

- `&` needs something with an address: a variable, a parameter, a field or an array
  element. `&5` and `&(a + b)` are errors.
- `@` only works on pointers. `@` and `&` are only prefix operators; there is no bitwise
  and.
- Pointer types follow the type rules: a `@i64` is not a `@i32`.
- `.` on a pointer and `->` on an object are errors.

### 9.2 Arithmetic
As in C:
- `p + n`, `p - n` move the pointer by `n` elements; `n` may be any integer type.
- `p++`, `p--`, `p += n`, `p -= n` move the pointer variable.
- `p[i]` is the same as `@(p + i)`.
- `p - q` is the number of elements between two pointers of the same type, as `i64`.
- `==`, `!=`, `<`, `<=`, `>`, `>=` compare two pointers of the same type.
- `p + q`, `p * 2`, `p + 1.5` are errors.

### 9.3 null
- `null` fits every pointer type. A pointer declared without a value is `null`.
- Reading or writing through `null` is undefined behaviour.

### 9.4 Warnings
The compiler warns when
- a pointer is declared without a starting value,
- a pointer is used that is `null`, or may be `null` on some path, without a check
  before (inside `if (p != null)` the warning disappears),
- a pointer to a single variable is moved or indexed with an offset other than 0,
- an index or offset lies outside an array whose length is known (one position behind
  the last element is allowed),
- a function returns the address of a local variable or parameter.

## 10. Classes

### 10.1 Basics
```
class Counter {
  i32 value;                    // field

  Counter() {                   // constructor: class name, no fn, no return type
    value = 0;
  }

  fn increment() {              // method
    value++;
  }
}

Counter c = new Counter();
c.increment();
```
- `new ClassName(…)` creates an object and calls the constructor.
- `this` is the current object.
- A class without a constructor gets an empty constructor without parameters.
- There is no common base class of all classes.

### 10.2 Visibility of Members
| Written as           | Visible in                                                 |
|----------------------|------------------------------------------------------------|
| `f64 cache;`         | the module of the class                                    |
| `protected f64 area;`| the same package and every subclass, also in other packages|
| `export f64 x;`      | everywhere                                                 |

There is no level "only this class".

### 10.3 Inheritance
- `class Circle extends Shape` – exactly one superclass. All visible fields and methods
  are inherited.
- A method that replaces a method of the superclass or of an interface must be marked
  `override`. A method with the same name and parameters without `override` is an error,
  and so is `override` without a method to replace.
- The overriding method has the same parameters and return type.
- `super(…)` calls the constructor of the superclass; only inside a constructor.
- `super.m()` calls the superclass version of `m`.
- Upcast: a `Circle` can be used where a `Shape` is expected, without a cast. Method
  calls use the method of the object's actual class.
- An inheritance cycle is an error.

### 10.4 abstract and final
| Written as                    | Meaning                                                    |
|-------------------------------|------------------------------------------------------------|
| `abstract class Shape`        | cannot be created with `new`, only extended                |
| `abstract fn f64 area();`     | no body; only in an abstract class; every non-abstract subclass overrides it |
| `final class Square`          | cannot be extended                                         |
| `final override fn f64 area()`| cannot be overridden again                                 |

### 10.5 Interfaces
```
interface Drawable {
  fn draw();
}

class Circle extends Shape implements Drawable, Sized { … }
```
- An interface has only methods without bodies; no fields, no constructor.
- A class can implement any number of interfaces, written after `extends`.
- A non-abstract class implements every method of its interfaces, with `override`.
- `extends` only takes a class, `implements` only interfaces.

### 10.6 Static Members
- `static` fields exist once per class; `static` methods are called without an object.
- Both are reached only through the class name: `Counter.created`, `Counter.howMany()`.
  Reaching a static member through an object, or an instance member through the class
  name, is an error.
- A static method has no `this` and cannot use instance fields or methods directly.
- Static methods cannot be `abstract` and cannot be overridden.

#### Initialization
A program never reads a `static` field before it has its value:
- A field whose starting value is a constant expression (literals, constants and
  operators on them) has its value from the start.
- A starting value that uses a call, `new`, or a static field computed at runtime is
  itself computed at runtime.
- All fields of a class that are computed at runtime are computed together, in source
  order, the first time the class is used: a static member is reached from outside the
  class, or the first object is created.
- A static field may only read the runtime-computed static fields of its own class that
  are declared above it.
- When static fields of different classes need each other directly, that is a
  compile-time error. A cycle the compiler cannot see (for example through function
  calls) stops the program with an error message when it happens.

#### unsafe_static
```
class Registry {
  unsafe_static(Log, Config) Registry instance = create();
}
```
- `unsafe_static` fields are computed before `main` and are never checked on access.
- Order: source order within a module; a field named directly in the starting value comes
  first. Hidden dependencies are listed: `unsafe_static(Log, Config)` means "all
  `unsafe_static` fields of these classes first". The list names classes, optionally
  with their module (`geometry.Point`). A cycle in these lists is an error.
- Any other order, especially between modules, is unspecified. Reading an `unsafe_static`
  field before it is computed is undefined behaviour.
- Reading a normal `static` field from an `unsafe_static` starting value is always safe.
- Only fields can be `unsafe_static`, not methods or local variables, and not together
  with `static`. A constant starting value gives a warning.

### 10.7 Type Tests and Downcasts
- `x instanceof T` is a `bool`: whether the object `x` is a `T`. A test that can never
  be true (unrelated classes, or `x` is not an object) is an error.
- A downcast `(T) x` is only allowed where the compiler can prove that `x` is a `T`:
  - inside the then-block of `if (x instanceof T)`, or to the right of `x instanceof T &&`,
  - or when `x` was assigned `new T(…)` and not changed since.

  This applies to local variables and parameters that are not assigned in between, never
  to fields. Any other downcast is a compile-time error; a failing cast at runtime is
  impossible.
- `unsafe_cast<T>(x)` performs a downcast without any check. If `x` is not a `T`, the
  behaviour is undefined. Casting between unrelated classes is an error even here.

### 10.8 Modifier Order
visibility (`protected`, `export`) → `static` or `unsafe_static` →
`abstract` / `final` / `const` → `override`

Example: `export final override fn f64 area()`, `export static const i32 MAX = 100;`

## 11. `with` Block

A `with` block executes statements **as if they were written in a method of the
context object**. It is pure syntactic sugar: it is executed exactly once, immediately,
at the place where it is written. It is not a real method, has no name and cannot be
called, stored or passed on.

```
with contextObject(argument1, argument2 as newName) {
  …
}

with contextObject {            // without arguments the parentheses are omitted
  …
}
```

### 11.1 Name Resolution Inside the Block
An unqualified name is looked up in this order:

1. local variables declared inside the block itself
2. names passed in the parentheses (under their `as` name, if given)
3. fields and methods of the context object
4. globals (global constants and functions)

Everything from the surrounding context – local variables, fields and methods of the
enclosing class – is **not** visible unless it is passed in.
Inside the block, `this` refers to the context object.

### 11.2 Arguments
The parentheses may contain:
- **a variable** (local, parameter or field of the surrounding context)
- **a method** of the surrounding context – it keeps its original `this`
- **a method call** with arbitrary arguments, e.g. a getter – only together with `as`:
  ```
  with n(getSomeVar(5) as someVar) { … }
  with n(getSomeVar(i + 1) as someVar) { … }
  ```

A method call is evaluated **once**, before the block starts; the block works with its
return value. Since a return value is not a variable, it cannot be assigned inside the
block (`someVar = 3;` is an error). If the return value is an object or array, its
contents may still be modified.

Other expressions such as `a + 1` are **not** allowed.

A passed **variable** is not a copy but only a name referring to the same variable.
An assignment inside the block therefore changes the variable outside:
```
i32 x = 1;
with n(x) {
  x = 5;
}
// here x == 5
```

### 11.3 Shadowing and Renaming
- If an argument has the same name as a member of the context object, it shadows the
  member – like a parameter shadows a field of the same name. The member remains
  accessible via `this.`.
- `name as newName` passes the argument under a different name and avoids shadowing.

### 11.4 `return`, `break`, `continue`, `goto`
Since the block is not a real method, they behave as in any other block:
- `return` exits the **enclosing** method.
- `break` and `continue` refer to a loop **around** the `with` block.
- `goto` may jump out of the block, but not into it.

### 11.5 Example
```
class N {
  fn k() { print("n"); }
}

class M {
  N n;
  i32 counter = 0;

  fn k() { print("m"); }

  fn i32 getStart(i32 offset) { return offset * 2; }

  M() {
    n = new N();

    with n(k) {                  // k of M passed in – shadows N.k
      k();                       // "m"  – the passed k
      this.k();                  // "n"  – member of the context object
      // counter = 1;            // error: counter was not passed in
    }

    with n(k as outerK, counter, getStart(5) as start) {
      k();                       // "n"  – member of the context object
      outerK();                  // "m"  – passed k under a new name
      counter += start;          // changes M.counter, start is 10
      // start = 3;              // error: return values are read-only
    }
  }
}
```

## 12. Modules

### 12.1 Files, Modules and Packages
- Every `.ipp` file is a module. Its name is its path below the source folder with `/`
  replaced by `.`: `geometry/point.ipp` is the module `geometry.point`. The file does not
  repeat its name.
- A folder is a package. A package contains only the modules directly in its folder;
  `geometry/shapes/` is the separate package `geometry.shapes`.

### 12.2 Visibility
Functions, classes, interfaces and global constants:

| Written as                 | Visible in                       |
|----------------------------|----------------------------------|
| `fn i32 helper()`          | only this module                 |
| `protected fn i32 helper()`| all modules of the same package  |
| `export fn i32 helper()`   | every module                     |

For members of classes see 10.2.

### 12.3 Imports
```
import geometry.point;
import geometry.line as ln;

point.Point a = new point.Point(0.0, 0.0);
ln.Line l = a.lineTo(new point.Point(3.0, 4.0));
```
- Imports stand at the top of the file, before any other declaration.
- Imported declarations are always reached through the last part of the module name,
  or through the name given with `as`.
- Two imports with the same short name are an error.
- Importing a module that does not exist is an error.
- Modules may import each other in a cycle.
- A class may extend an exported class of another module, or a `protected` class of a
  module in the same package: `class Square extends shape.Shape { … }`.

## 13. Built-in Functions (Draft)

- `print(str text)` – writes to the console.

A standard library will follow later.

## 14. Open Questions

1. Threads: how they are started, how shared data is protected (locks, `synchronized`,
   atomics) and when one thread sees what another one wrote (memory model). Objects have
   no common base class, so not every object can serve as a lock as in Java.
2. Classes: is memory freed automatically (garbage collector) or manually?
3. Arrays: index check at runtime (crash on `a[99]`)?
4. Arrays: only `{ … }` – so no empty buffer of 1000 elements without writing 1000 zeros?
5. `3.` as a number conflicts with possible future ranges like `1..10`.
6. Modules: re-export of another module's declarations, and how the standard library
   is found.
