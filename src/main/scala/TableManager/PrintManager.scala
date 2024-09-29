package TableManager


import Cell.Cell

object PrintManager {
  def printDebugTable(table: Array[Array[Cell]]): Unit = {
    for (row <- table) {
      println(row.mkString(", "))
    }
  }

  def filterIsNotEmpty(table: Array[Array[Cell]], args: List[String]): Unit = {
    val hasHeader = args.contains(HeaderFlag.name)
    val column = args.head // Assuming the first argument is the column letter
    val colIndex = column.head - 'A' // Convert column letter to index (A -> 0, B -> 1, ...)

    // Print only the filtered rows for the specified column
    val predicateIsNotEmpty: Cell => Boolean = cell => cell.getContent.toString.nonEmpty
    printFilteredColumn(table, colIndex, predicateIsNotEmpty, hasHeader) // Pass true if you want to include the header
  }

  def considerPrintType(array: Array[Array[Cell]], args: List[String]): Unit = {
    val hasMarkdownFlag = args.contains(MarkdownFlag.name)
    val hasCsvFlag = args.contains(CsvFlag.name)
    val hasHeaderFlag = args.contains(HeaderFlag.name)

    if (hasCsvFlag) {
      printTableCsv(array, hasHeaderFlag)
    } else if (hasMarkdownFlag) {
      printTableMarkdown(array, hasHeaderFlag)
    } else {
      // Default behavior if no flags are provided
      printTableDefault(array, hasHeaderFlag)
    }
  }

  // default print table with md format
  def printTableDefault(table: Array[Array[Cell]], includeHeader: Boolean): Unit = {
    if (includeHeader) printHeader(table.length)
    val rows = table.length
    val cols = table(0).length

    // Iterate over each row, convert the content of each cell to a string, and format it in Markdown table row format
    for (rowIdx <- 0 until rows) {
      val rowContent = (0 until cols).map { colIdx =>
        table(rowIdx)(colIdx).getContent.toString
      }.mkString(" | ")

      println(s"| $rowContent |")
    }
  }

  private def printTableMarkdown(table: Array[Array[Cell]], includeHeader: Boolean): Unit = {
    if (includeHeader) printHeader(table.length)

    for (rowIdx <- 1 until table.length) { // Start from 1 to skip header row if included
      val rowContent = table(rowIdx).indices.map { colIdx =>
        table(rowIdx)(colIdx).getContent.toString
      }.mkString(" | ")
      println(s"| $rowContent |")
    }
  }

  private def printHeader(colCount: Int): Unit = {
    // Generate alphabetic headers (A, B, C, ...)
    val headers = (0 until colCount).map(i => ('A' + i).toChar).mkString(" | ")
    println(s"| $headers |")
    println("|" + "---|" * colCount) // Print separator line
  }

  private def printTableCsv(table: Array[Array[Cell]], includeHeader: Boolean): Unit = {
    if (includeHeader) {
      val headers = table(0).indices.map(i => ('A' + i).toChar).mkString(", ")
      println(headers)
    }

    for (rowIdx <- 1 until table.length) { // Start from 1 to skip header row if included
      val rowContent = table(rowIdx).indices.map { colIdx =>
        table(rowIdx)(colIdx).getContent.toString
      }.mkString(", ")
      println(rowContent)
    }
  }

  def filterIsEmpty(table: Array[Array[Cell]], args: List[String]): Unit = {
    val hasHeader = args.contains(HeaderFlag.name)
    val column = args.head // Assuming the first argument is the column letter
    val colIndex = column.head - 'A' // Convert column letter to index (A -> 0, B -> 1, ...)

    // Print only the filtered rows for the specified column
    val predicateIsEmpty: Cell => Boolean = cell => cell.getContent.toString.isEmpty
    printFilteredColumn(table, colIndex, predicateIsEmpty, hasHeader) // Pass true if you want to include the header
  }

  private def printFilteredColumn(
                                   table: Array[Array[Cell]],
                                   columnIndex: Int,
                                   predicate: Cell => Boolean,
                                   includeHeader: Boolean = false): Unit = {
    if (includeHeader) {
      // Print the header for the specified column
      println(s"| ${('A' + columnIndex).toChar} |")
      println("| --- |") // Print separator line
    }

    // Iterate through the table and print the specified column only
    for (row <- table.drop(if (includeHeader) 1 else 0)) { // Skip header if included
      row.lift(columnIndex).foreach { cell =>
        if (predicate(cell)) {
          println(s"| ${cell.getContent} |")
        }
      }
    }
  }

  def filterWithOperator(table: Array[Array[Cell]], args: List[String]): Unit = {
    val hasHeader = args.contains(HeaderFlag.name)
    val column = args.head // Assuming the first argument is the column letter
    val operator = args(1)
    val value = args(2)
    val colIndex = column.head - 'A' // Convert column letter to index (A -> 0, B -> 1, ...)

    // Define a map of operators to their corresponding functions
    val operatorMap: Map[String, (String, String) => Boolean] = Map(
      "==" -> (_ == _),
      "!=" -> (_ != _),
      ">" -> (_ > _),
      "<" -> (_ < _),
      ">=" -> (_ >= _),
      "<=" -> (_ <= _)
    )

    // Get the comparison function from the map
    val compare: (String, String) => Boolean = operatorMap.getOrElse(operator,
      throw new IllegalArgumentException(s"Invalid operator: $operator")
    )

    // Create the predicate using the retrieved comparison function
    val predicate: Cell => Boolean = cell => compare(cell.getContent.toString, value)

    printFilteredColumn(table, colIndex, predicate, hasHeader)
  }


}