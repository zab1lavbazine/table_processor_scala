package TableManager

import Cell.Cell

import scala.collection.mutable

object FileManager {

  def exportTable(table: Map[String, Map[Int, Cell]], flags: List[String]): String = {
    val includeHeader = flags.contains("--header")
    val isMarkdown = flags.contains("--md")
    val isCsv = flags.contains("--csv")

    // Collect all columns that have data
    val columns = table.keys.toList.sorted

    // Collect all rows and format as lists of cell values
    val rows = (for {
      rowIndex <- table.headOption.map(_._2.keys).getOrElse(Set.empty[Int]).toList.sorted
    } yield columns.map(col => table.get(col).flatMap(_.get(rowIndex)).map(_.getContent.toString).getOrElse("")))

    // Generate the CSV or Markdown output
    if (isCsv) {
      exportCsv(columns, rows, includeHeader)
    } else if (isMarkdown) {
      exportMarkdown(columns, rows, includeHeader)
    } else {
      throw new IllegalArgumentException("Invalid export format. Use --csv or --md flag.")
    }
  }

  // Generate CSV formatted output
  private def exportCsv(columns: List[String], rows: List[List[String]], includeHeader: Boolean): String = {
    val csvBuilder = new StringBuilder()

    // Optionally add the header row
    if (includeHeader) {
      val header = columns.indices.map(i => ('A' + i).toChar.toString).mkString(",")
      csvBuilder.append(header).append("\n")
    }

    // Add the rows
    for (row <- rows) {
      csvBuilder.append(row.mkString(",")).append("\n")
    }

    csvBuilder.toString()
  }

  // Generate Markdown formatted output
  private def exportMarkdown(columns: List[String], rows: List[List[String]], includeHeader: Boolean): String = {
    val markdownBuilder = new StringBuilder()

    // Optionally add the header row
    if (includeHeader) {
      val header = columns.indices.map(i => ('A' + i).toChar.toString).mkString(" | ")
      markdownBuilder.append("| " + header + " |\n")
      markdownBuilder.append("| " + columns.map(_ => "---").mkString(" | ") + " |\n")
    }

    // Add the rows
    for (row <- rows) {
      markdownBuilder.append("| " + row.mkString(" | ") + " |\n")
    }

    markdownBuilder.toString()
  }



  def importTable(filePath: String, separator: String = ","): (Array[String], mutable.Map[Int, List[String]]) = {
    val source = scala.io.Source.fromFile(filePath)

    // Use a try-finally or Using to ensure the file is closed properly
    val lines = try {
      source.getLines().toArray
    } finally {
      source.close()
    }

    if (lines.isEmpty) throw new IllegalArgumentException("File is empty")

    // Check if the first line is a header
    val (header, dataLines) = if (isHeader(lines.head, separator)) {
      (parseHeader(lines.head, separator), lines.tail)
    } else {
      // Generate a default header
      val defaultHeader = (1 to lines.head.split(separator).length).map(i => ('A' + (i - 1)).toChar.toString).toArray
      (defaultHeader, lines)
    }

    // Parse the rows
    val rows = parseRows(dataLines, header.length, separator)

    (header, rows)
  }

  private def isHeader(line: String, separator: String = ","): Boolean = {
    val columns = line.split(separator).map(_.trim)

    // Check if all columns are non-numeric (likely to be a header)
    columns.forall(col => !col.matches("""^-?\d+(\.\d+)?$"""))
  }


  private def parseHeader(line: String, separator: String): Array[String] = {
    val columns = line.split(separator).map(_.trim)
    if (columns.forall(_.matches("[A-Z]+"))) columns // Alphabetical header assumed
    else Array.tabulate(columns.length)(i => ('A' + i).toChar.toString) // Default header A, B, C...
  }

  private def parseRows(lines: Array[String], columnCount: Int, separator: String): mutable.Map[Int, List[String]] = {
    val rows = mutable.Map[Int, List[String]]()

    for ((line, index) <- lines.zipWithIndex) {
      val cells = line.split(separator).map(_.trim).toList
      val rowData = cells ++ List.fill(columnCount - cells.length)("") // Pad missing cells
      rows(index + 1) = rowData // Row indexing starts from 1
    }

    rows
  }
}
