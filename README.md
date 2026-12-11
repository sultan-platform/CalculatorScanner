# Simple Calculator Scanner

A Java lexical analyzer for a small calculator language, built for the COSC4461 Programming Languages course. The scanner reads a text file and prints one `<type, lexeme>` pair per token. For example, `x:=5+y` produces five tokens even without spaces between them.

## Run the scanner

Use JDK 11 or later. Save the source as `CalculatorScanner.java` and the sample input as `input.txt`. From the directory containing both files, run:

```sh
javac CalculatorScanner.java
java CalculatorScanner input.txt
```

To scan another file, replace `input.txt` with its path.

## Example

Sample input:

```text
read x
x:=5+y
// hello world
```

Expected output:

```text
<read, read>
<id, x>
<id, x>
<assign, :=>
<number, 5>
<plus, +>
<id, y>
```

The final line is a comment, so it produces no tokens.

## Token reference

| Input | Token type | Recognition rule |
| --- | --- | --- |
| `read`, `write` | `read`, `write` | Exact lowercase keywords. |
| `x`, `read2`, `READ` | `id` | An ASCII letter followed by zero or more ASCII letters or digits, excluding keywords. |
| `42`, `3.14`, `.5`, `5.` | `number` | At least one digit, with an optional decimal point. |
| `:=` | `assign` | The colon and equals sign must be adjacent. |
| `+`, `-`, `*`, `/` | `plus`, `minus`, `times`, `div` | Each operator produces its own token. |
| `(`, `)` | `lparen`, `rparen` | Opening and closing parentheses. |

Whitespace, single-line comments (`// ...`), and block comments (`/* ... */`) are skipped. Block comments can span multiple lines.

## How it works

The scanner uses a table-driven deterministic finite automaton (DFA). Each table row represents a state, and each column represents an input character or character class. The table tells the scanner when to consume a character, emit a token, or report an error. It can distinguish division from a comment by looking at the character after `/`.

Lexical errors include a one-based line and column. For example, scanning `x:5` on the first line reports the incomplete assignment and continues with the digit:

```text
<id, x>
Error at line 1, column 2: expected '=' after ':'
<number, 5>
```

If a block comment is still open at the end of the file, the diagnostic points to its opening delimiter.

## Authors

Sultan Alshammari, Ahmad Alkhayal, and Saud Alali
