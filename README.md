# Table Processor (Scala)

A tiny CLI that loads CSV, evaluates spreadsheet‑style formulas, filters rows, and prints as Markdown or CSV.

## Main features

* CSV import with configurable input separator.
* Spreadsheet‑style formulas: numbers, strings (quoted), cell refs (A1, B2, AA3), `+ - * /`, and text concatenation with `+`.
* Dependency graph with cycle detection to keep formulas safe.
* Column filtering: `<`, `>`, `<=`, `>=`, `==`, `!=`, plus **is empty** / **is not empty**.
* Range-limited output (e.g., `--range A1 C10`).
* Output formats: **Markdown** or **CSV** (with custom output separator).
* Destinations: print to **stdout** and/or write to **file**.

## Architecture & patterns

* **Facade** — `DefaultTableProcessor` exposes a single entry point over loading, transforming, evaluating (graph), and printing.
* **Builder** — small builders wire the service chain at runtime (Loader → Transformer → Processor → Printer → Stdout/File sinks).
* **Strategy** — pluggable printers (`CSVPrinter`, `MarkdownPrinter`) and outputs (file/stdout) selected via flags.
* **Chain of Responsibility** — `paramHandlers` parse CLI flags step‑by‑step, each handling a slice and passing the rest along.
* **Visitor** — operation visitors implement `+ − * /` over `CellEntity`; a help/description visitor renders CLI usage.
* **Graph + cycle detection** — cell dependencies tracked in a directed graph with DFS cycle checks to prevent invalid formulas.
