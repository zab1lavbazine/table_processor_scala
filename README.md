# Table processor on scala

## Description

This is a simple table processor on scala. It can read a table from a file, process it and write the result to another
file. Table supports difficult expressions and variables.

## Table format

Table support two formats: `markdown` and `csv`.

### markdown format

| A | B | C     |
|---|---|-------|
| 1 | 2 | hello |
| 2 | 3 | world |

### csv format

```
A,B,C
1,2,hello
2,3,world
```

## Operations

Table support all basic operations: `+`, `-`, `*`, `/`, `()`.
Also table support three variables `Text`, `Number`, `Empty`.

## Features

User can import and export table in different formats like `markdown` and `csv` into files.
