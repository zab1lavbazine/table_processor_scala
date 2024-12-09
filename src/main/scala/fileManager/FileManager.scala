//package fileManager
//
//import cell.Cell
//
//import scala.collection.mutable
//
//object FileManager {
//
//  def exportTable(table: Array[Array[Cell]], flags: List[String]): String = {
//    val includeHeader = flags.contains("--header")
//    val isMarkdown = flags.contains("--md")
//    val isCsv = flags.contains("--csv")
//
//    // Generate the CSV or Markdown output
//    if (isCsv) {
//      exportCsv(table, includeHeader)
//    } else if (isMarkdown) {
//      exportMarkdown(table, includeHeader)
//    } else {
//      throw new IllegalArgumentException("Invalid export format. Use --csv or --md flag.")
//    }
//  }
//
//
//  // Generate CSV formatted output
//  private def exportCsv(table: Array[Array[Cell]], includeHeader: Boolean): String = {
//    val csvBuilder = new StringBuilder()
//
//    // If header is required, generate column headers based on the number of columns
//    if (includeHeader && table.nonEmpty) {
//      val columnCount = table(0).length
//      val header = makeCsvHeader(0, columnCount -1)
//      csvBuilder.append(header).append("\n")
//    }
//
//    // Add the rows
//    for (row <- table) {
//      val rowValues = row.map(cell => cell.getContent.toString)
//      csvBuilder.append(rowValues.mkString(",")).append("\n")
//    }
//
//    csvBuilder.toString()
//  }
//
//  private def makeCsvHeader(startCol: Int, endCol: Int): String = {
//    (startCol to endCol).map(i => ('A' + i).toChar).mkString(",")
//  }
//
//
//
//  // Generate Markdown formatted output
//  private def exportMarkdown(table: Array[Array[Cell]], includeHeader: Boolean): String = {
//    val markdownBuilder = new StringBuilder()
//
//    // If header is required, generate column headers dynamically
//    if (includeHeader && table.nonEmpty) {
//      val columnCount = table(0).length
//      val header = makeMarkdownHeader(0, columnCount - 1) // Adjusting indices for 0-based array
//      markdownBuilder.append(header).append("\n")
//    }
//
//    // Add the rows
//    for (row <- table) {
//      val rowValues = row.map(cell => cell.getContent.toString)
//      markdownBuilder.append("| ").append(rowValues.mkString(" | ")).append(" |\n")
//    }
//
//    markdownBuilder.toString()
//  }
//
//  private def makeMarkdownHeader(startCol: Int, endCol: Int): String = {
//    val headers = (startCol to endCol).map(i => ('A' + i).toChar).mkString(" | ")
//    val separator = (startCol to endCol).map(_ => "---").mkString(" | ")
//    s"| $headers |\n| $separator |"
//  }
//
//
//
//
//  def importTable(filePath: String, separator: String = ","): (Array[String], mutable.Map[Int, List[String]]) = {
//    val source = scala.io.Source.fromFile(filePath)
//
//    // Use a try-finally or Using to ensure the file is closed properly
//    val lines = try {
//      source.getLines().toArray
//    } finally {
//      source.close()
//    }
//
//    if (lines.isEmpty) throw new IllegalArgumentException("File is empty")
//
//    // Check if the first line is a header
//    val (header, dataLines) = if (isHeader(lines.head, separator)) {
//      (parseHeader(lines.head, separator), lines.tail)
//    } else {
//      // Generate a default header
//      val defaultHeader = (1 to lines.head.split(separator).length).map(i => ('A' + (i - 1)).toChar.toString).toArray
//      (defaultHeader, lines)
//    }
//
//    // Parse the rows
//    val rows = parseRows(dataLines, header.length, separator)
//
//    (header, rows)
//  }
//
//  private def isHeader(line: String, separator: String = ","): Boolean = {
//    val columns = line.split(separator).map(_.trim)
//
//    // Check if all columns are non-numeric (likely to be a header)
//    columns.forall(col => col.matches("^[A-Z]+$"))
//  }
//
//
//  private def parseHeader(line: String, separator: String): Array[String] = {
//    val columns = line.split(separator).map(_.trim)
//    if (columns.forall(_.matches("[A-Z]+"))) columns // Alphabetical header assumed
//    else Array.tabulate(columns.length)(i => ('A' + i).toChar.toString) // Default header A, B, C...
//  }
//
//  private def parseRows(lines: Array[String], columnCount: Int, separator: String): mutable.Map[Int, List[String]] = {
//    val rows = mutable.Map[Int, List[String]]()
//
//    for ((line, index) <- lines.zipWithIndex) {
//      val cells = line.split(separator).map(_.trim).toList
//      val rowData = cells ++ List.fill(columnCount - cells.length)("") // Pad missing cells
//      rows(index + 1) = rowData // Row indexing starts from 1
//    }
//
//    rows
//  }
//}
