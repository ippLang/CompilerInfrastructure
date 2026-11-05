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
- *is not fixed yet*: an open question of this specification. This specification does not yet say what holds in
  the case named, not even which possibilities are permitted, so a program cannot rely on any behaviour in that
  case. Such a sentence is replaced by a rule once the question is decided. It is not the same as *is
  unspecified*.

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
| line break                                         | 1       |
| token, literal                                     | 2       |
| whitespace, comment, line comment, block comment   | 2.1     |
| identifier, letter                                 | 2.2     |
| keyword                                            | 2.3     |
| decimal literal, digit part                        | 2.4     |
| character literal                                  | 2.6     |
| string literal, regular string literal, text block | 2.7     |
| escape sequence                                    | 2.8     |
| directive name                                     | 2.10    |
| integer type, signed integer type, unsigned integer type, floating-point type | 3 |
| implicit conversion, cast                          | 4.1     |
| branch (of the conditional operator)               | 4.4     |
| label                                              | 6.1     |
| pointer                                            | 9       |
| field, method, constructor                         | 10.1    |
| upcast                                             | 10.3    |
| interface                                          | 10.5    |
| downcast                                           | 10.7    |
| `with` block, context object                       | 11      |
| lambda                                             | 13.2    |
| function pointer                                   | 13.3    |
| directive                                          | 16.1    |
| target information                                 | 16.2    |

### 0.3 Notation

- "Section 13.1" means section 13.1 of this specification.
- `…` (**one** character, U+2026) stands for any fitting content, in examples and in the text: `u8"…"` is any
  regular string literal with the prefix `u8` (2.7), and in `fn f() { … }` the `…` is any function body. Three
  dots `...` are always i++ code, never a placeholder.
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

- Each module (0.2) is one file with the extension `.ipp`. The file must be valid UTF-8; otherwise it is an error.
- If the file begins with the bytes EF BB BF (the byte order mark, the character U+FEFF in UTF-8), these three
  bytes are skipped: they do not belong to the text of the module. Anywhere else, U+FEFF outside a comment and a
  literal is an error (section 2).
- A **line break** in a source file is one of these three character sequences:
  - U+000A (line feed),
  - U+000D directly followed by U+000A (carriage return and line feed); this pair is one line break, not two,
  - U+000D that is not directly followed by U+000A.

  The three forms have the same meaning. No other character is a line break: U+2028 (line separator), U+2029
  (paragraph separator), U+0085 (next line) and U+000C (form feed), for example, are not line breaks.
- Where a line break belongs to the value of a text block (section 2.7), it is the single character U+000A,
  whichever of the three forms the file uses.

Example: the value of `s` contains U+000A between `first` and `second`, also in a file whose line breaks are
U+000D U+000A:

```
str s = """
    first
    second
    """;
```

Counterexamples: a file that contains the byte FF (never valid in UTF-8) is an error. A U+2028 (line separator)
between two declarations is not a line break and not whitespace (2.1); outside a comment and a literal it is an
error (section 2). The same holds for a U+FEFF that is not at the start of the file.

## 2. Lexical Structure

The text of a module is a sequence of tokens, whitespace and comments (2.1). A **token** is one of the following:

- an identifier (2.2) or a keyword (2.3),
- a **literal**: an integer literal (2.4), a floating-point literal (2.5), a character literal (2.6) or a string
  literal (2.7),
- an operator or punctuation token (2.9),
- a directive name, such as `#define` (2.10).

**Longest match.** The text is read from its start to its end. Where `//` or `/*` stands outside a literal and
outside a comment, a comment begins (2.1). At every other position that is not whitespace, the longest token that
begins at this position is formed; the next token begins directly after it. This holds for every kind of token:
`classic` is one identifier and not the keyword `class` followed by `ic`, and `1000` is one integer literal.

```
a+++b                           // the tokens a, ++, +, b
&&&b                            // the tokens &&, &, b
x-->0                           // the tokens x, --, >, 0
....                            // the tokens ... and .
a>>=b                           // the tokens a, >, >=, b: there is no token >> or >>= (2.9)

i32 c = a+++b;                  // error: this is a, ++, +, b, not a, +, ++, b; ++ cannot stand in an expression (section 6)
```

A character that stands outside every comment and every literal and that is neither whitespace nor part of a token
is an error. For example, `` ` `` and `€` are not part of any token. `\` is not part of any token either; outside
a comment and a literal it is an error, except a `\` that continues a directive line (section 16).

```
i32 a = 1 + 2;                  // the tokens i32, a, =, 1, +, 2 and ;
str s = "` and €";              // inside a literal, ` and € belong to the value

i32 b = 1 ` 2;                  // error: ` is not part of any token
```

### 2.1 Whitespace and Comments

- **Whitespace** is exactly these characters: space (U+0020), tab (U+0009) and line break (section 1). Other space
  characters, such as the no-break space (U+00A0), are not whitespace.
- Any number of whitespace characters and comments may stand between two tokens, before the first token and after
  the last token. Outside literals they have no meaning, except:
  - They separate tokens: `+ =` is the token `+` followed by the token `=`, not the token `+=`. A comment
    separates tokens in the same way: `+/* c */=` is the token `+` followed by the token `=`.
  - A line break ends a line comment. Section 16.1 says where a directive ends.
- A **comment** is a line comment or a block comment:
  - A **line comment** begins with `//` and ends at the end of its line. The line break that ends it does not
    belong to the comment.
  - A **block comment** begins with `/*` and ends with the first `*/` after this `/*`; the `*/` belongs to the
    comment. A block comment may contain line breaks. A block comment that is not closed by `*/` before the end
    of the file is an error.
- Every character of a comment is ignored, also a character that is an error outside a comment; only a line
  break inside a block comment keeps its meaning (the last item of this list). `/*` inside a line comment and `//`
  and `/*` inside a block comment therefore have no meaning.
- `//` and `/*` inside a character literal, a string literal or a text block do not begin a comment.
- A line break inside a block comment is a line break (section 1) like every other line break. Where section
  16.1 says that a directive ends at the end of its line, a line break inside a block comment is such an end of
  line.

**Clarification:** Block comments do not nest. `/* a /* b */ c */` is the block comment `/* a /* b */`, followed
by the tokens `c`, `*` and `/`. In `/*/`, the `*` belongs to the `/*` and not to a `*/`, so `/*/` does not close
the block comment it begins; `/**/` is a complete block comment.

**Clarification:** A block comment that begins in a directive and contains a line break does not continue the
directive on the next line. In `#define X 1 /* a`, followed by a line break and ` b */ + 2`, the directive ends at
the line break inside the comment: `X` is defined as `1`, and `+ 2` is ordinary code on the next line. When a
block comment ends before the directive name on the line of the directive name, the directive name is still the
first token on its line (section 16.1), so the line is a directive, also when the comment begins on an earlier
line: `/* c */ #define Y 2` is a directive, and so is `#define Z 3` in `/* a`, followed by a line break and
`b */ #define Z 3`.

```
// a line comment on a line of its own
/* a block comment
   over several lines */
i32   a   =   1 ;              // extra whitespace between tokens changes nothing
i32 b =
    2;                         // a declaration may span several lines
i32 /* between tokens */ c = 3;
i32 d = 4;                     /* € and ` are ignored in a comment, and so are // and /* */
str s = "// no comment";       // inside a string literal, // does not begin a comment
str t = "/* no comment */";    // inside a string literal, /* does not begin a comment
#define ONE 1 /* the line break in this comment ends the directive,
                 so ONE is defined as 1 */ i32 e = ONE + 2;

c + = 2;                       // error: + and = are two tokens, so this is not the statement c += 2;
i32 f = 1 /* a /* b */ + 2 */; // error: the comment ends at the first */, so the tokens + 2 * / follow
#define TWO 2 /* the line break in this comment ends the directive
   */ + 2                      // error: + 2 does not belong to the definition of TWO and is not a statement
```

Counterexample: a file whose last line is `i32 g = 5; /* not closed` is an error, because the block comment is not
closed by `*/` before the end of the file.

### 2.2 Identifiers

- An **identifier** begins with a letter or `_`. Any number of letters, digits and `_` may follow.
- A **letter** is a character of the Unicode general category L (Lu, Ll, Lt, Lm or Lo), for example `a`, `Z`,
  `ä`, `ß` or `é`. Combining characters (Unicode general category M), such as U+0308, are not letters.
- The digits in an identifier are exactly the characters `0` to `9` (both included). Other Unicode digits, such as
  U+0663 (Arabic-Indic digit three), are not digits.
- Two identifiers are the same identifier exactly when they consist of the same characters in the same order. The
  compiler does not apply a Unicode normalization: `größe` written with `ö` (U+00F6) and `größe` written with `o`
  followed by U+0308 are different texts, and the second one is an error, because U+0308 is not a letter.
- A keyword (2.3) is never an identifier: where the program needs an identifier, a keyword is an error. A word
  that contains a keyword only as a part, such as `classic`, `deleted` or `unsafe_casting`, is an identifier
  (longest match, section 2).

```
i32 counter = 0;
i32 _tmp2 = 1;                 // begins with _, digits may follow
i32 größe = 2;                 // ö and ß are letters
i32 _ = 3;                     // _ alone is an identifier
i32 _1000 = 4;                 // begins with _, so it is an identifier and not an integer literal
i32 classic = 5;               // contains the keyword class only as a part

i32 price€ = 6;                // error: € is not a letter
i32 delete = 7;                // error: delete is a keyword
```

### 2.3 Keywords

A **keyword** is one of the following words. Each keyword is one token. The groups only help reading; they do not
restrict where a keyword may stand.

| Group                 | Keywords                                                                                               |
|-----------------------|--------------------------------------------------------------------------------------------------------|
| declarations          | `fn`, `const`                                                                                          |
| statements            | `return`, `if`, `else`, `while`, `for`, `break`, `continue`, `goto`                                    |
| values                | `true`, `false`, `null`                                                                                |
| classes and objects   | `class`, `new`, `delete`, `this`, `with`, `as`, `extends`, `implements`, `interface`, `abstract`, `final`, `override`, `super`, `static`, `unsafe_static` |
| casts and type tests  | `cast`, `unsafe_cast`, `instanceof`                                                                    |
| modules               | `import`, `export`, `protected`                                                                        |
| functions and threads | `ref`, `lambda`, `synchronized`, `volatile`                                                            |
| generics              | `primitive_type`, `primitive_num`                                                                      |
| native libraries      | `DLL_PATH`, `import_from`                                                                              |
| types                 | `i8`, `i16`, `i32`, `i64`, `u8`, `u16`, `u32`, `u64`, `f32`, `f64`, `chr`, `bool`, `str`              |

- Keywords are case-sensitive: `DLL_PATH` and `delete` are keywords, `dll_path` and `Delete` are identifiers.
- A keyword is never an identifier (2.2).

```
fn i32 add(i32 a, i32 b) { return a + b; }   // fn, i32 and return are keywords
i32 Delete = 1;                // Delete is an identifier: keywords are case-sensitive
i32 deleted = 2;               // contains delete only as a part, so it is an identifier

i32 ref = 3;                   // error: ref is a keyword
i32 primitive_num = 4;         // error: primitive_num is a keyword
```

### 2.4 Integer Literals

| Form        | Prefix | Digits                                                  | Example  | Value |
|-------------|--------|---------------------------------------------------------|----------|-------|
| decimal     | none   | `0` to `9`                                              | `1234`   | 1234  |
| hexadecimal | `0x`   | `0` to `9`, `a` to `f` and `A` to `F` for the values 10 to 15 (`a` and `A` are 10, `f` and `F` are 15) | `0xFF`   | 255   |
| binary      | `0b`   | `0`, `1`                                                | `0b1010` | 10    |
| octal       | `0o`   | `0` to `7`                                              | `0o17`   | 15    |

The ranges of digits in this table include both ends.

- The prefixes are written in lower case only. `0XFF`, `0B1` and `0O7` are errors.
- A prefix must be followed by at least one digit of its form; otherwise it is an error: `0x` and `0b` alone are
  errors.
- A leading `0` has no special meaning: `017` is the decimal literal 17.
- There are no negative literals: in `-128` the `-` is an operator (section 4.2).

**End of a number literal.** An integer literal or floating-point literal (2.5) ends before the first character
that cannot belong to it. If this character is a letter (2.2), a digit or `.`, that is an error. Examples of this
error: `2fast`, `0b12` (`2` is not a binary digit), `0o78`, `0xFFg`, `3.x`, `1.5.3`, `1fx`, `0b1f` (the suffix `f`
belongs only to decimal literals, 2.5) and `1E5` (the exponent is written with a lower case `e`, 2.5).

**Clarification:** `0x1f` is the hexadecimal literal 31: there, `f` is a hexadecimal digit, not the suffix `f`.

**The separator `_`.** `_` may stand in an integer literal as a separator. It does not change the value: `1_000`
is 1000.

- In every integer literal, `_` stands only directly between two digits; otherwise it is an error. Therefore `_`
  cannot stand directly after the prefix (`0x_FF`), at the end (`100_`) or next to another `_` (`1__000`,
  `0xF__F`).
- In a hexadecimal, binary or octal literal, this is the only rule for `_`: `0xF_FFF` and `0b1_0_1` are allowed.
- In a decimal integer literal, the rule for decimal literals below applies as well.

**Clarification:** `_1000` begins with `_` and is therefore an identifier (2.2), not an integer literal.

**Decimal literals.** A **decimal literal** is an integer literal without a prefix, or a floating-point literal
(2.5). Its digits form up to three **digit parts**:

- the digits before the point (there are none in a literal that begins with the point); in a literal without a
  point, the digits before the exponent or before the suffix `f`, or all digits if there is neither,
- the digits after the point,
- the digits of the exponent (2.5), without the sign before them.

In a decimal literal, `_` stands only directly between two digits of the same digit part, and only at a group
boundary:

- in the part before the point and in the exponent: the number of digits to the right of the `_`, up to the end
  of the digit part, is 3, 6, 9 or a larger multiple of 3;
- in the part after the point: the number of digits to the left of the `_`, up to the point, is 3, 6, 9 or a
  larger multiple of 3.

`_` does not count as a digit. A `_` that breaks this rule is an error. Not every group boundary needs a `_`:
`1000_000` is allowed.

```
i32 x1 = 1_000;                // 3 digits to the right of _
i32 x2 = 1_000_000;
i32 x3 = 1000_000;             // not every group boundary needs a _
i32 x4 = 1_000000;             // 6 digits to the right of _
i32 x5 = 0xF_FFF;              // hexadecimal: _ between any two digits
i32 x6 = 0xff;                 // hexadecimal digits in lower case
f64 x7 = 0.000_1;              // 3 digits to the left of _, up to the point
f64 x8 = 1_000.000_1;
f32 x9 = 1_000f;               // the suffix f is not a digit
f64 x10 = 1e0_100;             // exponent: 3 digits to the right of _

i32 y1 = 10_0;                 // error: 1 digit to the right of _
i32 y2 = 1_0000;               // error: 4 digits to the right of _
i32 y3 = 100_;                 // error: _ at the end
i32 y4 = 0x_FF;                // error: _ directly after the prefix
i32 y5 = 1__000;               // error: _ next to another _
f64 y6 = 0._1;                 // error: _ directly after the point
f64 y7 = 1_000_.5;             // error: _ directly before the point
f64 y8 = 0.00_01;              // error: 2 digits to the left of _, up to the point
f64 y9 = 1e1_00;               // error: 2 digits to the right of _ in the exponent
i32 y10 = 0XFF;                // error: the prefix is written in lower case
i32 y11 = 2fast;               // error: a letter directly after an integer literal
```

### 2.5 Floating-Point Literals

A floating-point literal has one of these two forms:

- **Form 1:** digits (the part before the point), then optionally the point `.` followed by zero or more digits
  (the part after the point), then optionally an exponent, then optionally the suffix `f`. It has at least one of
  the point, the exponent and the suffix `f`; digits alone are an integer literal (2.4).
- **Form 2:** the point `.` followed by one or more digits (the part after the point), then optionally an
  exponent, then optionally the suffix `f`.

The **exponent** is the letter `e`, optionally followed by `+` or `-`, followed by one or more digits. An `e`
without digits after it (and after its sign) is an error: `1e` and `1e+` are errors. A floating-point literal is
always written in decimal: there are no hexadecimal, binary or octal floating-point literals. The letters `e` and
`f` are written in lower case only: `1E5` and `1F` are errors (2.4, *End of a number literal*).

| Form            | Examples                                  | Type  |
|-----------------|-------------------------------------------|-------|
| with point      | `3.14`, `3.`, `.5`                        | `f64` |
| with exponent   | `1.5e10`, `2e-3`, `1e+5`, `3.e5`, `.5e3`  | `f64` |
| with suffix `f` | `3.14f`, `1f`, `3.f`, `1.5e3f`, `.5f`     | `f32` |

- With the suffix `f` the type is `f32`, without it `f64`.
- The exact value of the literal is the decimal number that the part before the point and the part after the point
  form, multiplied by 10 to the power of the exponent. A missing part counts as 0: `3.` is 3.0 and `.5` is 0.5.
  `1e+5` is the same as `1e5`.
- The value of the literal is the exact value rounded to its type (`f64` or `f32`) by the rounding
  roundTiesToEven of IEEE 754: to the nearest value of the type; if two values of the type are equally near, to the
  one whose lowest bit of the significand is 0. As in IEEE 754, an exact value whose magnitude is at least the
  largest finite value of the type plus half a unit in the last place of that largest value rounds to infinity.
- A literal whose value rounds to infinity is an error: `1e999` and `1e39f` are errors.
- A literal that is too small for its type is not an error. It is rounded in the same way to the nearest value of
  the type; that can be a subnormal value or 0: `5e-324` is the smallest positive subnormal `f64` value, and
  `1e-999` is 0.0.
- The point may be directly followed by `e` or by `f`: `3.e5` is the same as `3.0e5`, and `3.f` is the `f32`
  literal 3.0.
- `_` follows the rules for decimal literals (2.4).

**Clarification:** A literal of form 2 begins with the point only when a digit follows the point directly. `.`
followed by anything else is the token `.` (2.9): in `a.b` the `.` is the token `.`, and `....` is the tokens `...`
and `.`.

```
f64 a = 3.14;
f64 b = 3.;                    // 3.0
f64 c = .5;                    // 0.5
f64 d = 1.5e10;                // 1.5 times 10 to the power of 10
f64 g = 2e-3;                  // 0.002
f64 h = 1e+5;                  // the same as 1e5
f64 k = 3.e5;                  // the same as 3.0e5
f32 m = 3.f;                   // the f32 literal 3.0
f32 n = 1f;                    // the f32 literal 1.0
f64 p = 1e-999;                // too small for f64: rounded to 0.0, not an error

f64 q = 3._;                   // error: _ directly after the point
f64 r = 1e999;                 // error: infinite after rounding
f64 s = 1E5;                   // error: the exponent is written with a lower case e
```

### 2.6 Character Literals

- A **character literal** is one character or one escape sequence (2.8) between two single quotes `'`. Its type is
  `chr`. Its value is one UTF-16 code unit.
- The character must be a single UTF-16 code unit, that is, a character from U+0000 to U+FFFF (both included);
  otherwise it is an error. Most emoji, for example, lie above U+FFFF.
- An empty character literal `''`, two or more characters or escape sequences between the quotes, and a character
  literal without its closing `'` are errors.
- A character literal must not contain a line break; otherwise it is an error.
- A `'` inside a character literal is written as the escape sequence `\'`. A `"` may stand without `\`.

```
chr a = 'A';
chr b = 'ä';
chr c = '\n';                  // an escape sequence
chr d = '\u20AC';              // €, written as an escape sequence
chr e = '"';
chr f = '\'';

chr g = '';                    // error: no character
chr h = 'ab';                  // error: two characters
chr i = '😀';                  // error: above U+FFFF, it needs two UTF-16 code units
chr j = ''';                   // error: ' must be written as \'
```

### 2.7 String Literals

| Form            | Type   | Value                                                       |
|-----------------|--------|-------------------------------------------------------------|
| `"…"`           | `str`  | the characters as UTF-16 code units                         |
| `u8"…"`         | `u8[]` | the characters as UTF-8 bytes, 1 to 4 bytes per character   |
| `"""` … `"""`   | `str`  | text block, the characters as UTF-16 code units             |
| `u8"""` … `"""` | `u8[]` | text block, the characters as UTF-8 bytes                   |

The first two forms are **regular string literals**, the last two are **text blocks**. All four are string
literals. In all four forms, each escape sequence (2.8) stands for the character it describes.

- `u8` and the `"` after it stand directly next to each other. `u8 "…"`, with whitespace in between, is the
  keyword `u8` followed by a regular string literal of type `str`.
- A `"` inside a regular string literal is written as the escape sequence `\"`. A `"` without `\` ends the
  literal.

**Regular string literals.**

- A regular string literal must not contain a line break, except directly after a `\` (line continuation, 2.8);
  otherwise it is an error. A regular string literal that is not closed by `"` before the end of its line is
  therefore an error, also at the end of the file.
- In a line continuation, the `\`, the line break and all spaces and tabs at the start of the next line do not
  belong to the value.

```
str a = "Hello";
str b = "Hello \
         World";               // the value is "Hello World"
u8[] c = u8"äb";               // the 3 bytes C3 A4 62
str q = "She said \"hi\".";    // She said "hi".

str d = "Hello
World";                        // error: a line break without \ in a regular string literal
str e = "She said "hi".";      // error: the second " ends the literal; then hi and "." follow
```

**Text blocks.**

- A text block begins with `"""` or `u8"""`. Between this opening `"""` and the end of its line there must be
  nothing but spaces and tabs; otherwise it is an error.
- The text block ends at the next `"""` that does not belong to an escape sequence. A single `"` and two `""` in a
  row belong to the value. `\"""` is the escape sequence `\"` followed by `""` and does not end the text block. A
  text block that is not closed before the end of the file is an error.
- A text block must not contain a line continuation (`\` directly followed by a line break); otherwise it is an
  error.
- The value of a text block is formed in these steps, in this order:
  1. The **content** consists of the characters after the line break that ends the line of the opening `"""`, up
     to the closing `"""` (the closing `"""` does not belong to it). The content is divided into **lines** at its
     line breaks. The last line is the text between the last line break and the closing `"""`; it can be empty.
  2. The common indentation is the smallest number of spaces and tabs at the start of the following lines: every
     line that contains a character other than space and tab, and also the last line if it consists only of
     spaces and tabs. A space and a tab count as one character each.
  3. From every line, as many characters as the common indentation are removed at its start. A line that consists
     only of spaces and tabs becomes empty.
  4. Spaces and tabs at the end of every line are removed.
  5. The lines are joined: one U+000A stands between two neighbouring lines, and no U+000A is added before the
     first line or after the last line. If the closing `"""` stands on a line of its own (only spaces and tabs
     before it), the last line is empty after step 4. With two or more lines the value then ends with U+000A;
     with only this one line the value is empty. Otherwise the value ends with the last character of the last
     line.
  6. Only now each escape sequence (2.8) is replaced by the character it stands for. For a text block that begins
     with `u8"""`, the result is then encoded as UTF-8 bytes.

```
str poem = """
    Roses are "red",
      violets are ""blue"".
    """;
// the value of poem is: Roses are "red",U+000A  violets are ""blue"".U+000A

str nothing = """
    """;                       // one line, empty after step 4: the value is empty

str joined = """
    first
    second""";                 // the value is: firstU+000Asecond, without a line break at the end

str bad = """text""";          // error: text after the opening """ on the same line
str worse = """
    one \
    two
    """;                       // error: the line continuation after one is inside a text block
```

In the comments of this example, U+000A stands for the single character line feed.

### 2.8 Escape Sequences

Escape sequences may stand in character literals, regular string literals and text blocks.

| Escape sequence                   | Stands for                                                                  |
|-----------------------------------|-----------------------------------------------------------------------------|
| `\n`, `\t`, `\r`                  | line feed (U+000A), tab (U+0009), carriage return (U+000D)                  |
| `\0`                              | the null character (U+0000)                                                 |
| `\\`, `\"`, `\'`                  | `\`, `"`, `'`                                                               |
| `\uXXXX`                          | the UTF-16 code unit with the hexadecimal number `XXXX`                     |
| `\` directly followed by a line break | line continuation (2.7), only in a regular string literal               |

In `\uXXXX`, `XXXX` is a placeholder for exactly 4 hexadecimal digits (2.4); upper and lower case are both allowed:
`\u00E4` and `\u00e4` are the same.

- A `\` in a literal must be followed by one of the forms in the table; otherwise it is an error. `\q`, `\x41`,
  `\u12` and `\uZZZZ` are errors.
- A line continuation in a character literal or in a text block is an error.
- In a `u8` string literal (a regular string literal `u8"…"` or a text block that begins with `u8"""`), each
  character becomes its UTF-8 bytes, also a character written as an escape sequence: `u8"\u00E4"` is the 2 bytes
  C3 A4. A `\uXXXX` with a high surrogate (`\uD800` to `\uDBFF`, both included) directly followed by a `\uXXXX`
  with a low surrogate (`\uDC00` to `\uDFFF`, both included) stands for one character above U+FFFF and becomes 4
  bytes. A `\uXXXX` with a surrogate (`\uD800` to `\uDFFF`) that is not part of such a pair is an error in a `u8`
  string literal, because UTF-8 cannot encode it.
- In a `str` string literal and in a character literal, a surrogate that is not part of a pair is allowed:
  `"\uD83D"` is a `str` with one UTF-16 code unit.

```
str a = "She said \"hi\".";    // She said "hi".
str b = "C:\\temp";            // C:\temp
str c = "\uD83D\uDE00";        // 😀, written as a surrogate pair
str d = "\uD83D";              // a single surrogate is allowed in a str
u8[] e = u8"\uD83D\uDE00";     // the 4 bytes F0 9F 98 80

str f = "a\qb";                // error: \q is not an escape sequence
u8[] g = u8"\uD83D";           // error: a single surrogate in a u8 string literal
```

### 2.9 Operators and Punctuation

The following character sequences are tokens. Each pair of backticks holds one token: `<<` and `<<=`, for example,
are two different tokens.

| Group                       | Tokens                                                                 |
|-----------------------------|------------------------------------------------------------------------|
| arithmetic                  | `+`, `-`, `*`, `/`, `%`, `++`, `--`                                    |
| comparison                  | `==`, `!=`, `<`, `<=`, `>`, `>=`                                       |
| logic                       | `&&`, `\|\|`, `!`                                                      |
| bit operations              | `&`, `\|`, `^`, `~`, `<<`, `<<<`                                       |
| assignment                  | `=`, `+=`, `-=`, `*=`, `/=`, `&=`, `\|=`, `^=`, `<<=`, `<<<=`          |
| pointers                    | `@`, `&`, `->`                                                         |
| punctuation                 | `(`, `)`, `{`, `}`, `[`, `]`, `,`, `;`, `.`, `:`                       |
| conditional operator        | `?`                                                                    |
| variable type lists (0.2)   | `...`                                                                  |
| index in an array pattern   | `$`                                                                    |

- `&` stands in two rows: it is one token with several uses: the bitwise and of two operands, the address of a
  single operand, and, in a type, the mark of a reference parameter (`&i32`, section 13.1).
- `~` also stands before the name of a destructor: `~Counter()`.
- `?` is the token of the conditional operator `c ? a : b`, where `c`, `a` and `b` are placeholders for
  expressions; the `:` in it is the punctuation token `:`. Section 7 describes the conditional operator.
- The groups only help reading; what each token does is described in the section about its use.

**Clarification:** `>>`, `>>=`, `>>>` and `>>>=` are not tokens. `>>` is the two tokens `>`, `>`. `>>=` is the
two tokens `>`, `>=`. `>>>` is the three tokens `>`, `>`, `>`. `>>>=` is the three tokens `>`, `>`, `>=`. Section 7
says when these tokens together form the operators `>>`, `>>=`, `>>>` and `>>>=`.

**Clarification:** `...` is one token made of three full stops (U+002E). The single character `…` (U+2026) is
not a token; this specification uses it only as a placeholder (0.3). Outside a comment and a literal, `…` is an
error.

```
u32 c = a | b;                 // the token |
c <<<= 1;                      // the single token <<<=
c >>= 1;                       // the tokens >, >= and the operator >>= (section 7)
i32[4] counted = {$0 - $3 = $};   // the tokens {, $, 0, -, $, 3, =, $ and }
u32 d = ok ? a : b;            // the tokens ? and : of the conditional operator (section 7)

i32 e = c ` 1;                 // error: ` is not a token
```

In this example, `a` and `b` are placeholders for variables of type `u32`, and `ok` for a variable of type
`bool`.

### 2.10 Preprocessor Directives

Each directive (section 16) begins with a **directive name**: `#` directly followed by the name of the directive.
A directive name is one token. These are the directive names:

| Group       | Directive names                                       |
|-------------|-------------------------------------------------------|
| definitions | `#define`, `#undef`                                   |
| conditions  | `#ifdef`, `#ifndef`, `#else`, `#endif`                |
| switch      | `#switch-start`, `#case`, `#default`, `#switch-end`   |
| error       | `#error`                                              |

- The name of the directive is the sequence of letters (2.2) and `-` directly after the `#`. Names are
  case-sensitive.
- Outside a comment and a literal, a `#` together with the name directly after it must be one of the directive
  names in the table; otherwise it is an error.
- What the directives do is described in section 16.

```
#define LOGGING
#switch-start Target

# define A                      // error: whitespace between # and the name
#foo                            // error: foo is not the name of a directive
#Define B                       // error: names are case-sensitive
#definex C                      // error: the name is definex, not define
#if X                           // error: there is no directive #if
```

## 3. Data Types

| Type                      | Meaning                                                                             | Size             |
|---------------------------|-------------------------------------------------------------------------------------|------------------|
| `i8`, `i16`, `i32`, `i64` | signed integer types                                                                | 1, 2, 4, 8 bytes |
| `u8`, `u16`, `u32`, `u64` | unsigned integer types                                                              | 1, 2, 4, 8 bytes |
| `f32`, `f64`              | floating-point types (IEEE 754)                                                     | 4, 8 bytes       |
| `chr`                     | one UTF-16 code unit                                                                | 2 bytes          |
| `bool`                    | `true` or `false`                                                                   | 1 byte           |
| `str`                     | UTF-16 text, immutable                                                              | –                |
| `T[]`                     | fixed-length array (section 8)                                                      | –                |
| `@T`                      | pointer to `T` (section 9)                                                          | –                |
| `@fn R (P…)`              | function pointer (section 13)                                                       | –                |
| class name                | object reference to an object of the class or of one of its subclasses (section 10.3) | – |
| interface name            | object reference to an object whose class implements the interface (section 10.5) | – |

In the table, `T` is a placeholder for a type, `R` for the return type and `P…` for the parameter types of a
function pointer. A row with two or four types gives their sizes in the order of the types.

- **Integer types.** `i8`, `i16`, `i32` and `i64` are the **signed integer types**; `u8`, `u16`, `u32` and `u64`
  are the **unsigned integer types**. Together they are the **integer types**. An integer type holds exactly the
  whole numbers of its range:

  | Type  | Range (both ends included)                         |
  |-------|----------------------------------------------------|
  | `i8`  | −128 to 127                                        |
  | `i16` | −32768 to 32767                                    |
  | `i32` | −2147483648 to 2147483647                          |
  | `i64` | −9223372036854775808 to 9223372036854775807        |
  | `u8`  | 0 to 255                                           |
  | `u16` | 0 to 65535                                         |
  | `u32` | 0 to 4294967295                                    |
  | `u64` | 0 to 18446744073709551615                          |

  With N as the number of bits of the type (8 times its size in bytes), a signed integer type holds −2^(N−1) to
  2^(N−1) − 1 and an unsigned integer type 0 to 2^N − 1, both ends included.
- **Floating-point types.** `f32` and `f64` are the **floating-point types**. `f32` is the format binary32 and
  `f64` the format binary64 of IEEE 754.
- `chr` is neither an integer type nor a floating-point type. The value of a `chr` is the number of its UTF-16
  code unit, from 0 to 65535 (both included).
- `bool` has exactly the two values `true` and `false`. It is neither an integer type nor a floating-point type.

```
i8 a = -128;                          // the smallest value of i8
u64 b = 18_446_744_073_709_551_615;   // the largest value of u64
f32 c = 1.5f;
chr d = 'A';                          // the code unit with the number 65
bool e = true;

u8 f = 256;                           // error: 256 lies outside the range of u8 (section 4.2)
i16 g = 32_768;                       // error: 32768 lies outside the range of i16 (section 4.2)
```

## 4. Type Rules

### 4.1 Conversions

i++ has no **implicit conversions**: a value never gets another type by itself. Only a cast converts a value
into a value of another type. Where this section requires the same type, the exceptions listed under
*Exceptions* below are the only cases in which a value may stand whose type differs.

**Casts.** A **cast** is written `cast<T>(x)`, where `T` is a placeholder for a type and `x` for an expression.

- After the keyword `cast` (section 2.3) follow `<`, exactly one type, `>`, `(`, exactly one expression and `)`.
  Any other form after `cast` is an error.
- The result of `cast<T>(x)` has the type `T`.
- A cast is allowed when `x` has an integer type or a floating-point type and `T` is another integer type or
  floating-point type. When `T` can hold the value of `x` exactly, the result is that value.
- A cast whose `x` has the type of a class or of an interface and whose `T` is the type of a subclass of that
  class or of a class that implements that interface is a **downcast**; section 10.7 says when it is allowed.
- A cast whose `T` is a function pointer type and whose `x` is `&f`, where `f` is a placeholder for the name of a
  function, gives `&f` the target type `T`; section 13.3 says how this selects one of several functions with the
  name `f` (`cast<@fn i32 (i32)>(&square)`, where `square` is a placeholder for the name of a function).
- The form `(T) x` does not exist. In an expression, a `(` that begins an operand always begins a parenthesized
  expression: `(a) - b` is the subtraction of `b` from `a`, where `a` and `b` are placeholders for names of
  variables. `(i64) a` is an error, because `i64` is a keyword and not an expression.

Which further casts are allowed (for example a cast into the type that `x` already has, a cast from or into
`chr` or `bool`, a cast from a class into one of its superclasses, or a cast of any expression other than `&f`
into a function pointer type), and which value the result of a cast
between integer types and floating-point types has when `T` cannot hold the value of `x` exactly (for example a
cast from `i32` to `u8` of the value 300, or from `f64` to `i32` of the value 2.5), is not fixed yet.

**Places with an expected type.** In each place of this table, the value must have the expected type; otherwise
it is an error, except in the cases under *Exceptions*. `x` and `y` are placeholders for expressions.

| Place                                                                           | Value              | Expected type                    |
|---------------------------------------------------------------------------------|--------------------|----------------------------------|
| declaration of a variable, constant or field with a starting value              | the starting value | the declared type                |
| element of `{…}` (section 8)                                                    | the element        | the element type of the array    |
| `x = y`                                                                         | `y`                | the type of `x`                  |
| `x += y`, `x -= y`, `x *= y`, `x /= y`, `x &= y`, `x \|= y`, `x ^= y`           | `y`                | the type of `x`                  |
| argument of a call for a parameter that is not a reference parameter (13.1)     | the argument       | the type of the parameter        |
| `return y;`                                                                     | `y`                | the return type of the function  |

**Operands of the same type.** The two operands `x` and `y` of each operator in this table must have the same
type; otherwise it is an error, except in the cases under *Exceptions*.

| Operators                                                       |
|-----------------------------------------------------------------|
| `x + y`, `x - y`, `x * y`, `x / y`, `x % y`                     |
| `x == y`, `x != y`, `x < y`, `x <= y`, `x > y`, `x >= y`        |
| `x && y`, `x \|\| y`                                            |
| `x & y`, `x \| y`, `x ^ y`                                      |

**Exceptions.** A value whose type differs from the expected type, or an operand whose type differs from the type
of the other operand, is allowed only in these cases:

1. **Literals:** an integer literal or a character literal gets the type of its place as section 4.2 says.
2. **`null`:** `null` may stand in a place of the first table whose expected type is a pointer type, a function
   pointer type or a type whose values are object references (section 0.2: a class, an interface, `str` or an
   array type written without a length). `null` may also be one operand of `==` or `!=` when the other operand
   has such a type.
3. **Upcast** (section 10.3): in a place of the first table, a value whose type is a class may stand where the
   expected type is one of its superclasses or one of its interfaces.
4. **Pointer arithmetic** (section 9.2): `p + n`, `p - n`, `p += n` and `p -= n` with a pointer `p` and an
   operand `n` of any integer type, where `p` and `n` are placeholders for expressions.

Whether the two operands of `==` and `!=` may have two different class types or interface types, for example
the type of a class and the type of its superclass, is not fixed yet.

**Clarification:** Signed and unsigned integer types are never mixed: `i32 + u32` is an error, because `i32` and
`u32` are two different types. The same holds for `i64` and `u8`, although every value of `u8` lies in the range
of `i64`. A cast makes the types the same: `cast<i64>(x) + cast<i64>(y)`, where `x` and `y` are placeholders for
an expression of type `i32` and one of type `u32`.

```
i32 a = 5;
i64 b = cast<i64>(a);          // the value 5 as an i64
f64 c = cast<f64>(a);          // the value 5.0
i32 d = (a) - 1;               // ( and ) enclose the expression a: a subtraction
i64 e = b + cast<i64>(a);      // both operands have the type i64
@i32 p = null;                 // null where a pointer type is expected
Shape s = new Circle();        // upcast: a Circle where a Shape is expected (section 10.3)
u32 u = 7;

i64 f = a;                     // error: the starting value has the type i32, not i64
f64 g = a;                     // error: i32 is not f64
i64 h = b + a;                 // error: i64 and i32 are different types
bool k = a < u;                // error: i32 and u32 are different types
i64 m = (i64) a;               // error: the form (T) x does not exist
i64 n = cast<i64> a;           // error: the expression of a cast stands between ( and )
```

In this example, `Shape` and `Circle` are placeholders for a class and a subclass of it.

### 4.2 Literals

- An integer literal (2.4) or a character literal (2.6) gets the integer type `T` of its place when it stands
  - as the value in a place of the first table of section 4.1 whose expected type `T` is an integer type
    (`u8 b = 200;`, `return 0;` in a function with the return type `i64`), or
  - as one operand of an operator of the second table of section 4.1 whose other operand is not a literal and has
    the integer type `T` (`x + 1`, where `x` is a placeholder for an expression of type `i64`).

  Its value must lie in the range of `T` (section 3); otherwise it is an error.
- When unary `-` stands directly before an integer literal, the two count together as one integer literal with
  the negative value, for the rules of this section. Whitespace and comments between `-` and the literal change
  nothing (section 2.1). `i8 a = -128;` is allowed; `i8 c = -129;` and `u32 d = -1;` are errors.
- An integer literal that gets no type by the first item, and that is not in one of the cases listed as not
  fixed yet below, has the type `i32`; its value must lie in the range of `i32`; otherwise it is an error. A
  character literal that gets no type by the first item, and that is not in one of these cases, has the type
  `chr`.
- An integer literal never has a floating-point type or the type `chr`. A floating-point literal always has the
  type that section 2.5 gives it (`f64`, or `f32` with the suffix `f`).

**Clarification:** There are still no negative literals (section 2.4). In `-128`, `-` is the unary operator and
`128` the literal; the second item only says that `-` and the literal are treated as one literal with the value
−128 for the rules of this section, that is, for its type and for its range check.

Not fixed yet is which type an integer literal or a character literal has, and how its range is checked, in
these cases:

- it is an operand of an operator of the second table of section 4.1 whose other operand is also a literal
  (`i64 x = 1 + 2;`, `u8 y = 200 + 100;`);
- it stands between `(` and `)` (`i8 z = -(128);`);
- it is the expression `x` of a cast `cast<T>(x)` (4.1);
- it is the left operand of `<<`, `>>`, `<<<` or `>>>`, or the operand of `~` (`i64 m = 1 << n;` and
  `u8 k = ~0;`, where `n` is a placeholder for a variable of type `i32`);
- it is the width of a shift or rotation or an index, and its value lies outside the range of `i32`;
- it is a branch of the conditional operator in a case that section 4.4 lists as not fixed yet.

```
u8 a = 200;                    // the literal 200 gets the type u8
u8 b = 'a';                    // the character literal 'a' (value 97) gets the type u8
i8 c = -128;                   // - and 128 count as one literal with the value -128
i64 d = 5_000_000_000;
i64 e = d + 1;                 // 1 gets the type i64 from the other operand
f32 f = 2.5f;

u8 g = 300;                    // error: 300 lies outside the range of u8
i8 h = -129;                   // error: -129 lies outside the range of i8
u32 k = -1;                    // error: -1 lies outside the range of u32
i32 m = 2_147_483_648;         // error: 2147483648 lies outside the range of i32
chr n = 65;                    // error: an integer literal never has the type chr
f64 p = 1;                     // error: an integer literal never has a floating-point type
f32 q = 2.5;                   // error: 2.5 has the type f64 (section 2.5)
```

### 4.3 Other Rules

- **Arithmetic.** The operands of `+`, `-`, `*`, `/` and of unary `-` must have an integer type or a
  floating-point type; otherwise it is an error. The only exception is the pointer arithmetic of section 9.2. The
  operands of `%` must have an integer type; otherwise it is an error. `chr`, `bool` and `str` therefore cannot be
  used in arithmetic.
- **Unary `-`.** Its operand must have a signed integer type or a floating-point type; otherwise it is an error:
  `-y` with `y` of type `u32` is an error.
- **Overflow of integer types.** The following operations on an integer type wrap around:
  - the binary operators `+`, `-` and `*`, also in `+=`, `-=` and `*=`,
  - unary `-`,
  - `++` and `--`.

  When the mathematical result of such an operation lies outside the range of the type, the result is the value
  in the range of the type that differs from the mathematical result by a multiple of 2^N, where N is the number
  of bits of the type (section 3). Examples: `u8` 255 + 1 is 0; `i8` 127 + 1 is −128; unary `-` on the `i8` value
  −128 is −128.
- **Division of integer types.** For `/` and `%` on an integer type:
  - `/` and `%` with the divisor 0 are undefined behaviour;
  - on a signed integer type, `x / y` and `x % y` are undefined behaviour when the value of `x` is the smallest
    value of the type and the value of `y` is −1, where `x` and `y` are placeholders for expressions; for `i32`
    the smallest value is −2147483648.

  Which result `/` and `%` give when the division does not come out even (for example for the `i32` values 7 and
  2, −7 and 2, or 7 and −2) is not fixed yet.
- **Floating-point types.** On `f32` and on `f64`, the operations follow IEEE 754 in the format of the type
  (section 3):
  - `+`, `-`, `*` and `/` give the result of the operation of IEEE 754, rounded with roundTiesToEven;
  - unary `-` reverses the sign;
  - the comparisons compare as IEEE 754 defines: NaN is not equal to any value, also not to itself.

  A division by zero on these types is neither an error nor undefined behaviour nor a runtime error; its result
  is the one IEEE 754 defines, for example `1.0 / 0.0` is +∞ and `0.0 / 0.0` is NaN. Each of the operations
  `+`, `-`, `*` and `/` gives +∞ or −∞ when its result is too large for the type; it does not wrap around. Casts
  are described in section 4.1.

  Whether the compiler may compute several operations with a single rounding or with more precision than the
  type (for example `a * b + c`, where `a`, `b` and `c` are placeholders for expressions of type `f64`, with one
  rounding instead of two) is not fixed yet.
- **`bool`.** The condition of `if` and `while` and the condition of a `for` head (when it is not empty) must have
  the type `bool`; otherwise it is an error. The operands of `&&`, `||` and `!` must have the type `bool`;
  otherwise it is an error. The result of `&&`, `||` and `!` has the type `bool`.
- **Comparisons.** The result of each comparison operator (the operators in the second row of the second table
  of section 4.1) has the type `bool`. Two values of type
  `chr` and two values of type `bool` may be compared with `==` and `!=`. The operands of `<`, `<=`, `>` and `>=`
  must have an integer type, a floating-point type, a pointer type (section 9.2), the type `chr` or the type
  `bool`; otherwise it is an error. Whether `<`, `<=`, `>` and `>=` may compare two values of type `chr` or two
  values of type `bool` is not fixed yet.

```
u8 v = 255;
v++;                           // v is now 0
i8 w = 127;
w++;                           // w is now -128
f64 inf = 1.0 / 0.0;           // +∞, no error
chr letter = 'a';
bool same = letter == 'b';     // false: chr values may be compared with ==
i32 zero = 0;
i32 q = 7 / zero;              // undefined behaviour
i32 min = -2_147_483_648;
i32 r = min / -1;              // undefined behaviour

u32 y = 1;
u32 z = -y;                    // error: unary - on an unsigned integer type
f64 s = 5.0 % 2.0;             // error: % only for integer types
chr c = 'a';
chr d = c + c;                 // error: chr cannot be used in arithmetic
bool t = true + false;         // error: bool cannot be used in arithmetic
bool u = zero && true;         // error: && needs operands of type bool
if (zero) { }                  // error: the condition has the type i32, not bool
```

### 4.4 Types of the Conditional Operator

In `c ? a : b`, `c`, `a` and `b` are placeholders for expressions; `a` and `b` are the two **branches**. Section 7
describes how the conditional operator is evaluated.

- `c` must have the type `bool`; otherwise it is an error.
- When `a` and `b` have the same type, `c ? a : b` has this type.
- When one branch is `null` and the other branch has a type whose values are object references (section 0.2: a
  class, an interface, `str` or an array type written without a length), `c ? a : b` has the type of the other
  branch.
- In the following cases, the type of `c ? a : b`, and whether it is an error, is not fixed yet:
  - one branch has the type of a class, and the other branch the type of one of its superclasses or of one of
    its interfaces;
  - the two branches have two other different types, each of which is the type of a class or of an interface
    (for example two classes of which neither is a superclass of the other);
  - one branch is an integer literal or a character literal, and the other branch is such a literal as well or
    has an integer type (for example `c ? 1 : x`, where `x` is a placeholder for an expression of type `i64`);
  - one branch is `null`, and the other branch has a pointer type or a function pointer type;
  - both branches are `null`.
- In every other case in which `a` and `b` have different types, it is an error. Examples: one branch of type
  `i32` and one of type `i64`; `null` and a branch of type `i32`.

Like every other value, `c ? a : b` must have the expected type of its place (section 4.1); otherwise it is an
error, except in the cases under *Exceptions* in section 4.1. With `a` and `b` of type `i32`, `i64 x = c ? a : b;`
is an error, because `c ? a : b` has the type `i32`.

```
fn pick(bool ok, i32 a, i32 b, i64 big, u32 u, str s) {
  i32 m = ok ? a : b;          // both branches have the type i32
  str t = ok ? s : null;       // null and a str: the type is str
  i64 n = ok ? big : big;

  i32 p = a ? a : b;           // error: the condition has the type i32, not bool
  i64 q = ok ? a : big;        // error: i32 and i64 are different types
  i32 r = ok ? a : u;          // error: i32 and u32 are different types
  i32 v = ok ? a : null;       // error: null and i32
  i64 w = ok ? a : b;          // error: the expression has the type i32, not i64
}
```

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
- A directive is the first token on its line (spaces before it are allowed; so are
  comments, section 2.1) and ends at the end of that line.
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
