# i++ – Language Specification, Version 1 (Draft)

> **Purpose:** This file is the language specification of i++. It defines which source texts are i++ programs,
> which of them the compiler accepts, and what a program does when it runs.
>
> **Binding force:** binding. This file is the only binding text about the language i++. Every other text about
> i++ is either descriptive (the language guide in the folder `guide/` next to this file, the READMEs) or a
> working document (the design, the work plan and the list of open questions in the folder `docs/superpowers/` of
> the repository). Where another text, a test or the compiler contradicts this specification, this specification
> applies.
>
> **Clarification:** In tables, `\|` stands for the single character `|` (vertical bar). The backslash is not part
> of it; Markdown needs it only because a plain `|` would end the table cell. `\|\|` in a table is therefore the
> operator `||`.

## 0. Terms

This section explains the fixed formulations in which the rules of this specification are written (0.1),
defines technical terms and names the sections that define the others (0.2), explains the notation of this
specification (0.3) and says how its sections are numbered (0.4). Every technical term has exactly one meaning
in this specification.

### 0.1 Fixed Formulations

Rules are written only with the following formulations or as descriptive sentences in the present tense (see
below the list):

- *must* / *must not*: a requirement on the program. A sentence with *must* or *must not* names, in the same
  sentence, the consequence of a violation: "…; otherwise it is an error" or "…; otherwise the behaviour is
  undefined".
- *may*: allowed, but not required.
- *is an error*: the compiler rejects the program.
- *gives a warning*: the compiler reports a warning and translates the program.
- *stops the program with a runtime error*: the running program writes a message to the standard error output
  and ends with exit code 70. When writing this message fails, the program ends with exit code 70 without a
  message. The cases in which this happens are listed under *runtime error* (0.2).
- *is undefined behaviour*: from the moment this happens, this specification fixes nothing more about the
  program. Output that the program has written before stays written. "The behaviour is undefined" means the
  same.
- *is unspecified*: the behaviour is one of several permitted possibilities, and this specification does not fix
  which one. A program cannot rely on any one of them.

Descriptive sentences in the present tense, such as "Overflow wraps around", also fix behaviour. The words
*usually*, *normally* and *should* are not used in rules.

**Clarification:** In rules, the noun *error* without a qualifier always means an error in the sense of *is an
error*: the compiler finds it while it translates the program. A runtime error (0.2) is not an error in this
sense. Fixed names that contain the word, such as *standard error output*, *runtime error* and the directive
`#error`, are not meant.

**Clarification:** A warning alone never makes the compiler reject a program. A program that has warnings but no
error is translated.

### 0.2 Terms

**Programs and modules**

- **compile time**: the time during which the compiler translates a program.
- **runtime**: the time during which the translated program runs.
- **program**: the modules that the compiler translates together into one executable file. At runtime, *the
  program* is this executable file while it runs.
- **module**: a single `.ipp` file. Section 12 says how a module is named and how modules use each other's
  declarations.
- **package**: a folder of modules. A package contains only the modules directly in its folder, not the modules
  in its subfolders (section 12.1).
- **source folder**: the folder that the compiler is given when it translates a program. The names of the
  modules in it are formed relative to it (section 12.1). How the compiler is given the source folder is not
  part of this specification.
- **standard library**: the modules in the standard library folder and its subfolders. By default this is the
  folder that is installed together with the compiler; the compiler can instead be given another folder. How
  the compiler is given this folder is not part of this specification.
- **top level**: the part of a module that is outside every function, class and interface. Section 5.1 says what
  may stand there. A `const` declared at the top level is a **global constant**.

**Values and types**

- **object**: an instance of a class. `new` creates objects (section 10.1). Arrays and `str` values are not
  objects.
- **object reference**: a value that points to an object, to an array or to a `str`, or that is `null`. A
  variable, constant, field, parameter, array element or return value holds an object reference when its type is
  a class, an interface or `str`, or when its type is an array type written without a length (`T[]`, where `T`
  is a placeholder for the element type) and there is no array whose memory belongs to it.
- **owned array**: an array whose memory belongs to a variable, constant or field (for an instance field: one
  such array per object), as opposed to an array that `new` creates. Examples: `u8[256] b;`,
  `i32[] s = {1, 2, 3};` and `u8[] t = u8"…";` each declare an owned array. Section 8 says which declarations
  declare an owned array and how long its memory exists.
- **reference parameter**: a parameter whose type begins with `&`, such as `a` in `fn swap(&i32 a, &i32 b)`.
  Section 13.1 says what it stands for and which arguments it takes.
- **starting value**: the expression after `=` in the declaration of a variable, a constant or a field: `5` in
  `i32 x = 5;`.

**Clarification:** An object reference is not a reference parameter, and a reference parameter is not an object
reference. The word *reference* is used in this specification only as part of these two terms. A pointer (type `@T`,
where `T` is a placeholder for a type) and a function pointer (type `@fn …`) are not object references, although
they can be `null` as well.

**Clarification:** A variable, constant or field for which there is an array whose memory belongs to it (for
an instance field: one such array per object) does not hold an object reference. An object reference can point
to an owned array (section 8).

**Generics**

- **type parameter list**: the list in angle brackets that declares type parameters: `<T>` in `class Box<T>` and
  in `fn <T> T first(T[] a)`. Each name that it declares is a **type parameter**.
- **type argument list**: the list in angle brackets that gives types at a use: `<i32>` in the type `Box<i32>`,
  and `<Circle>` in `unsafe_cast<Circle>(s)`. Each type in it is a **type argument**.
- **variable type list**: a type parameter whose name is followed by `...`, such as `A...` in `<T, A...>` (`A`
  is a placeholder for the name). It stands for a list of types. A parameter or field declared as `A... args`
  (`args` is an example name) has **the type of a variable type list**.

**Running a program**

- **exit code**: the number that the program hands to the operating system when it ends. Section 5.3 says how
  `main` sets it.
- **runtime error**: exactly the following cases are runtime errors. Each of them stops the program with a
  runtime error (0.1): the program writes a message to the standard error output and ends with exit code 70.
  When writing this message fails, the program ends with exit code 70 without a message.
  1. The initialization of `static` fields runs into a cycle at runtime (section 10.6).
  2. There is not enough memory for `new`.
  3. A thread cannot be started.
  4. A write that a built-in function (section 17) or a function of the standard library performs fails. This
     holds for every output: the standard output, the standard error output and, if the standard library writes
     files, files.
  5. The stack of a thread is not large enough, for example because a function calls itself without end.

  **Clarification:** The whole program ends, not only the thread in which the runtime error happens. A runtime
  error is not an error in the sense of *is an error* (0.1): the compiler translates the program, and the
  runtime error happens only when the running program reaches such a case.

  **Clarification:** When the starting value of a `static` field reads a `static` field of its own class that
  is not computed yet, and it does so only through calls of methods of its own class, that is not a cycle in the
  sense of case 1 and not a runtime error (section 10.6).

  **Clarification:** Case 4 covers only writes that a built-in function or a function of the standard library
  performs, however that function performs them, also when it calls a function bound with `import_from` for the
  write. A function bound with `import_from` (section 15) is not a function of the standard library in the sense
  of case 4, also when a module of the standard library binds it and passes it on with `export`. When a module
  outside the standard library calls a function bound with `import_from` and the write that this function
  performs fails, that is not a runtime error: the program gets the return value of that function.

**Terms defined in other sections.** The following terms are defined in the section named next to them:

| Term                                               | Section |
|----------------------------------------------------|---------|
| identifier                                         | 2.2     |
| keyword                                            | 2.3     |
| text block                                         | 2.7     |
| escape sequence                                    | 2.8     |
| directive                                          | 2.10    |
| signed integer, unsigned integer, floating point   | 3       |
| label                                              | 6.1     |
| pointer                                            | 9       |
| field, method, constructor                         | 10.1    |
| upcast                                             | 10.3    |
| interface                                          | 10.5    |
| downcast                                           | 10.7    |
| `with` block, context object                       | 11      |
| lambda                                             | 13.2    |
| function pointer                                   | 13.3    |
| target information                                 | 16.2    |

### 0.3 Notation

- "Section 13.1" means section 13.1 of this specification.
- `…` (**one** character, U+2026) stands for any fitting content, in examples and in the text: `u8"…"` is any
  UTF-8 literal, and in `fn f() { … }` the `…` is any function body. Three dots `...` are always i++ code,
  never a placeholder.
- In i++ code, `<` and `>` are always code. A name in angle brackets, such as `<path>`, is a placeholder only
  in prose.
- When a name in an example is a placeholder, the text says so directly after the example, for example:
  "`class K`, where `K` is a placeholder for a class name".
- Comments in examples mark what an example shows:
  - `// error: …` marks the line because of which the example is an error: the compiler rejects a program that
    contains the example.
  - `// warning: …` marks a line for which the compiler gives a warning.
  - `// output: …` shows what the running program writes as output at this line.
  - `// undefined behaviour` marks a line whose execution is undefined behaviour.

  The text after `error:` and `warning:` explains the reason. It is not the message of the compiler.
- A paragraph that begins with **Clarification:** follows a passage that could be misunderstood and says what
  that passage does not mean. It is as binding as the rest of this specification.
- A comparison with another language, such as "as in C", only helps understanding. The rule is always written
  out in full next to it; where the comparison and the written rule differ, the written rule applies.

### 0.4 Section Numbers

- The sections are numbered from 0. A section keeps its number.
- A section that is added to this specification gets the next free number at the end of its parent section:
  one more than the highest number that a section at the same level of that parent has ever had. A new
  top-level section gets one more than the highest top-level number that was ever given. Section 0 is the only
  exception: it stands before section 1.
- A heading without a number inside a section, such as *Initialization* and *unsafe_static* in section 10.6, is
  a part of that section and not a section of its own. It gets no number.
- A number is never given to another section, also not when its section is removed. A section number named in
  a text therefore keeps naming the same section.

Example: if the last subsection of section 9 is 9.4, a new subsection of section 9 gets the number 9.5 and
stands after 9.4, even if its topic would fit better before it.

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
synchronized volatile lambda DLL_PATH import_from
i8 i16 i32 i64 u8 u16 u32 u64 f32 f64 chr bool str
```
Keywords are case-sensitive: `DLL_PATH` is a keyword, `dll_path` an identifier.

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

### 2.10 Preprocessor Directives
```
#define #undef #ifdef #ifndef #else #endif
#switch-start #case #default #switch-end #error
```
- A directive is `#` directly followed by its name (letters and `-`). `# define` and unknown
  names such as `#foo` are errors.
- What the directives do is described in section 16.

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
| `@fn R (P…)`           | function pointer (section 13)    | –            |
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
- At the top level of a file only imports, functions, classes, interfaces, global
  constants and `DLL_PATH` declarations (section 15) may stand.
- Local variables and fields can be `synchronized` and/or `volatile` (section 14).

### 5.2 Functions
```
fn functionName() { … }                 // no return value
fn i64 factorial(i32 n) { … }           // return type between fn and name
```
- Functions with a return type need a `return` with a value on every path.
- Functions without a return type may use `return;` to stop early.
- Parameters are copies. A parameter written `&T` is a reference to the caller's variable
  (section 13.1).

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
| 1     | call `f()`, index `a[i]`, member `x.y`, `p->x`, `new`, `unsafe_cast<T>(x)`, `lambda` |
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
visibility (`protected`, `export`) → `static` or `unsafe_static` → `synchronized` →
`volatile` → `abstract` / `final` / `const` → `override`

Example: `export final override fn f64 area()`, `export static const i32 MAX = 100;`,
`protected static synchronized volatile i64 count;`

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

## 13. Lambdas and Function Pointers

### 13.1 Reference Parameters
```
fn swap(&i32 a, &i32 b) {
  i32 tmp = a;
  a = b;
  b = tmp;
}

swap(x, y);                     // no & at the call
```
- A parameter written `&T` is a reference to the caller's variable, as `T&` in C++. Reading
  and assigning use its name directly, without `@`.
- The argument must be something with an address (a variable, parameter, field or array
  element) of exactly the type `T`. Literals and other expressions are errors.
- Parameters without `&` are copies.

### 13.2 Lambdas
```
lambda i32 (i32 x) { return x * x; }
lambda (&i8 total, i8 step) { total += step; }
```
- A lambda is a function without a name, written where a value is expected. Its return
  type stands between `lambda` and `(`; without it, the lambda returns nothing.
- The same rules as for functions apply: every parameter has a name, and a lambda with a
  return type needs a `return` with a value on every path.
- A lambda gets values only through its parameters. It cannot see the local variables or
  `this` of the code around it, only global declarations.
- The value of a lambda is a function pointer (13.3).

### 13.3 Function Pointers
```
fn i32 square(i32 x) { return x * x; }

@fn i32 (i32) f = &square;                               // a named function
@fn i32 (i32) g = lambda i32 (i32 x) { return x + 1; };  // a lambda
@fn (&i8, i8) add = lambda (&i8 total, i8 step) { total += step; };

i32 a = f(3);                   // 9
f = g;                          // same type
```
- The type is `@fn`, the return type (if any) and the parameter types without names, with
  `&` for references.
- A function pointer is created with `&name` from a named function, or by a lambda. A
  function name without `&` is not a value.
- Return type, number and types of the parameters, and reference or copy must match exactly.
- The function is called directly through the pointer: `f(3)`.
- `null` fits every function pointer type; the null warnings of 9.4 apply. There is no
  arithmetic on function pointers.

## 14. Threads and Synchronization

### 14.1 Starting Threads
Threads are started through the standard library, with a function pointer and the
arguments for its parameters:
```
Thread t = new Thread(lambda (&i32 counter, i32 step) { counter += step; }, total, 5);
t.join();
```
The exact API of the standard library is not specified yet (section 18).

### 14.2 synchronized and volatile Variables
| Declaration                   | Reading                      | Writing, `++`, `+=`           |
|-------------------------------|------------------------------|-------------------------------|
| `i32 x`                       | unprotected                  | unprotected                   |
| `volatile i32 x`              | visible, without a lock      | visible, without a lock       |
| `synchronized i32 x`          | under the lock               | under the lock                |
| `synchronized volatile i32 x` | visible, without a lock      | under the lock                |

- `synchronized` and `volatile` may stand on local variables, fields and static fields;
  not on functions, methods or constants. When both are used, the order is
  `synchronized volatile`, each at most once.
- Every variable has its own lock: a field has one per object, a static field one per class.
- **synchronized:** every single access takes the lock. `x++` and `x += 1` are one step
  that no other thread can interrupt.
- **volatile:** every read sees the latest value written by any thread. Everything a thread
  wrote before writing a `volatile` variable is visible to another thread once it has read
  that value. `++` and `+=` are allowed, but they are not one step: another thread can
  write in between.
- **synchronized volatile:** reads see the latest value without taking the lock; writes,
  `++` and `+=` take the lock.

### 14.3 synchronized Blocks
```
synchronized (from.balance, to.balance) {
  if (from.balance >= amount) {
    from.balance -= amount;
    to.balance += amount;
  }
}
```
- A block locks one or more variables: local variables, parameters, fields or static
  fields of any type, whether they are declared `synchronized` or not. Expressions,
  literals and functions cannot be locked.
- It uses the same lock as the automatic locking of a `synchronized` variable.
- Several variables are always locked in the same order, whatever order they are written
  in. Two blocks that lock the same variables can therefore never block each other.
- A thread may lock a variable again that it already holds (reentrant).
- The locks are released on every way out of the block: its end, `return`, `break`,
  `continue` and `goto`. A `goto` cannot jump into a `synchronized` block.

## 15. Native Libraries
```
DLL_PATH kernel32 = "kernel32.dll";

export class KernelServices {
  import_from kernel32.CreateThread as protected i64 createThread(…);
  import_from kernel32.GetTickCount64 as export u64 GetTickCount64();
}

u64 ticks = KernelServices.GetTickCount64();
```
- `DLL_PATH name = "path";` declares a native library (`.dll`, `.so`, `.dylib`). It stands
  at the top level. The path is relative to the source folder unless it is absolute. The
  name is only a reference for the linker; it is not a value and cannot be used in
  expressions. Each name is declared once per module.
- `import_from library.Symbol as …;` binds the function `Symbol` of the library. It stands
  inside a class. After `as` follows a complete signature: visibility (optional), return
  type (optional) and a name with named parameters. There is no body.
- To keep the original name, write it again after `as`.
- An imported function is a static method of its class: `KernelServices.GetTickCount64()`.
- The compiler cannot check that the signature matches the library. A wrong signature is
  undefined behaviour.

## 16. Preprocessor

### 16.1 Directives
- A directive is the first token on its line (spaces before it are allowed) and ends at
  the end of that line.
- The preprocessor works on tokens, not on text: nothing is replaced inside strings or
  inside longer names.

### 16.2 Target Information
The compiler provides the target it compiles for. These are the only names that are
valid in the whole project; they cannot be defined or undefined.

| Name     | Values                                                     |
|----------|------------------------------------------------------------|
| `Target` | `win`, `linux`, `macos`; `unix` matches `linux` and `macos` |
| `Arch`   | `x86_64`, `aarch64`                                        |

### 16.3 #switch
```
#switch-start Target
#case(win)
DLL_PATH system = "kernel32.dll";
#case(unix)
DLL_PATH system = "libc.so.6";
#default
#error "unsupported target"
#switch-end
```
- The first `#case` whose value matches is used; `#default` is used when none matches. All
  other branches are dropped.
- An unknown name or value and the same value twice are errors. `#default` is optional.

### 16.4 #define and Conditions
```
#define LOGGING                       // a switch for #ifdef
#define MAX_USERS 100                 // a name replaced by tokens
#define SQUARE(x) ((x) * (x))         // a macro with parameters

#ifdef LOGGING
print("area");
#else
print("quiet");
#endif
```
- A `#define` is valid from its line to the end of the file. It is **never** visible in
  other files, also not through `import`.
- Defining a name that is already defined is an error; `#undef NAME` removes it first.
- A macro with parameters needs exactly as many arguments as it has parameters. Each
  argument is inserted wherever its parameter appears, and is evaluated that many times.
- A macro is not replaced again inside its own replacement.
- `#ifdef`, `#ifndef`, `#else` and `#endif` can be nested. Each `#else` appears at most
  once per `#ifdef`/`#ifndef`. A block that is not closed is an error.
- Dropped branches only need to consist of valid tokens. Names and types are not checked
  there.
- `#error "message"` in a branch that is used stops the compilation with that message.
- An error inside replaced tokens points to where the macro is used and where it is defined.

## 17. Built-in Functions (Draft)

- `print(str text)` – writes to the console.

A standard library will follow later.

## 18. Open Questions

1. Threads: the API of the standard library (`Thread`, `join`, results of a thread),
   and what an unprotected access from two threads at once means (in Java an
   unpredictable value, in C++ undefined behaviour).
2. Function pointers to methods, and whether `(@f)(3)` is allowed besides `f(3)`.
3. Preprocessor: conditions with expressions such as `#if VERSION > 2`, and asking for the
   target information with `#ifdef`.
4. Classes: is memory freed automatically (garbage collector) or manually?
5. Arrays: index check at runtime (crash on `a[99]`)?
6. Arrays: only `{ … }` – so no empty buffer of 1000 elements without writing 1000 zeros?
7. `3.` as a number conflicts with possible future ranges like `1..10`.
8. Modules: re-export of another module's declarations, and how the standard library
   is found.
