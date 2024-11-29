# Table Processor in Scala

## Overview

The Table Processor is a lightweight and efficient tool implemented in Scala for manipulating tabular data. It enables users to perform operations like filtering, formatting, and exporting tables in user-friendly formats such as Markdown and CSV. Designed for flexibility and scalability, this tool is ideal for scenarios ranging from data preprocessing to simple table management tasks.

The processor can handle complex expressions, variables, and dynamic filtering, making it a robust solution for users who need to work with tabular datasets programmatically.

## Description

The Table Processor reads a table from an input source, processes it based on user-defined criteria, and outputs the result in the desired format. With support for custom formatting, range selection, and advanced operations, it is well-suited for various data manipulation needs.

## Key Features

- **Flexible Input and Output**:

  - Supports importing and exporting tables in `Markdown` and `CSV` formats.
  - Allows customization of output with optional headers and formatting styles.

- **Rich Data Processing**:

  - Performs basic arithmetic and logical operations on table cells.
  - Handles three variable types: `Text`, `Number`, and `Empty`.

- **Dynamic Filtering**:

  - Filters rows based on user-defined conditions, including comparisons and presence checks.

- **Range Selection**:

  - Processes specific cell ranges within the table, ensuring flexibility in data handling.

- **Export Formats**:
  - Outputs tables in `Markdown` for human-readable documentation.
  - Exports data in `CSV` for compatibility with spreadsheets and data analysis tools.

---

This more detailed introduction gives potential users a better understanding of the project's capabilities and use cases while maintaining a concise and professional tone.

# Table Processor in Scala

## Description

This is a simple table processor implemented in Scala. It can read a table from a file, process it, and write the result to another file. The table supports complex expressions and variables.

## Table Formats

The table processor supports two formats: `Markdown` and `CSV`.

### Markdown Format

| A   | B   | C     |
| --- | --- | ----- |
| 1   | 2   | hello |
| 2   | 3   | world |

### CSV Format

A,B,C
1,2,hello
2,3,world

## Operations

The table processor supports all basic operations: `+`, `-`, `*`, `/`, `()`.  
Additionally, it supports three variable types: `Text`, `Number`, and `Empty`.

## Features

- Import and export tables in different formats like `Markdown` and `CSV`.
- Filter and process table data based on user-specified criteria.
- Select specific ranges for processing.

---

## Print Manager

The `PrintManager` is a core component of the table processor that handles the functionality for displaying and exporting tables. It provides flexible options for formatting table outputs, filtering data, and handling specific ranges of cells.

### Features

1. **Table Printing**:

   - Supports exporting tables in two formats:
     - **CSV**: Comma-separated values format, useful for integration with spreadsheet software.
     - **Markdown**: Easy-to-read and render format for documentation or text-based usage.
   - Allows users to include or exclude headers.

2. **Filtering**:

   - Filters rows based on specific conditions (`IsEmpty`, `IsNotEmpty`, or `WithOperator`).
   - Supports operators like `==`, `!=`, `<`, `>`, `<=`, and `>=` for comparisons.

3. **Range Selection**:

   - Enables selecting a subset of the table based on specified ranges.
   - Ensures that the range is valid and within the bounds of the table.

4. **Formatting**:
   - Formats the table to include headers and separators for better readability in Markdown or CSV.

### Methods

#### `printTable(table: Array[Array[Cell]], args: List[String]): String`

- Prints the entire table or a selected range in the desired format.
- **Arguments**:
  - `table`: The table to print, represented as a 2D array of `Cell` objects.
  - `args`: List of command-line arguments specifying format and options.
- **Options**:
  - `--header`: Includes headers in the output.
  - `--csv`: Exports in CSV format.
  - `--markdown`: Exports in Markdown format.
  - `--range <start-end>`: Selects a specific range of cells.

#### `filterTable(table: Array[Array[Cell]], filterType: FilterType, args: List[String]): String`

- Filters the table based on a predicate and projects results in the desired format.
- **Arguments**:
  - `table`: The table to filter.
  - `filterType`: The type of filter (`IsEmpty`, `IsNotEmpty`, or `WithOperator`).
  - `args`: List of arguments specifying column, operator, and value for filtering.

#### Private Helpers

- **Range Extraction**: Ensures selected ranges are valid and extracts sub-tables.
- **Formatting Utilities**: Converts tables to the desired CSV or Markdown format.
- **Predicate Filters**: Dynamically generates predicates for filtering rows.

### Usage

To print a table:

```scala
val args = List("--header", "--markdown")
PrintManager.printTable(table, args)

```

### Example Outputs

- Markdown Format with Header

| A   | B   | C     |
| --- | --- | ----- |
| 1   | 2   | hello |
| 2   | 3   | world |

- CSV format without header

1,2,hello
2,3,world

## Importing and Exporting

The Table Processor provides robust support for importing and exporting tables in `CSV` and `Markdown` formats. These functionalities are handled by the `FileManager` module.

### Importing Tables

Tables can be imported from files with customizable delimiters (default is a comma `,`). The `importTable` method automatically detects whether the file contains a header row or generates a default header if one is not present.

#### Process:

1. Reads the file line by line.
2. Identifies whether the first row is a header based on non-numeric content.
3. Parses rows and pads missing cells to ensure consistency.

#### Example Input File:

A,B,C
1,2,hello
2,3,world

#### Example Code:

```scala
val (header, rows) = FileManager.importTable("path/to/file.csv")
```

### Exporting Tables

Tables can be exported in CSV or Markdown formats with options for including headers.

Supported Flags:
`--header`: Includes a header row in the output.
`--csv`: Exports the table in CSV format.
`--md`: Exports the table in Markdown format.

### CSV Export Example:

#### Input Table:

A B C
1 2 hello
2 3 world

Output:

A,B,C
1,2,hello
2,3,world

### Markdown Export Example:

Input Table:

A B C
1 2 hello
2 3 world
Output:

#### markdown

| A   | B   | C     |
| --- | --- | ----- |
| 1   | 2   | hello |
| 2   | 3   | world |
