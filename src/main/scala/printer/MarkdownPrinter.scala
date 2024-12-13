package printer

import config.Config
import models.cell.Cell
import models.table.Table

class MarkdownPrinter(
                     config: Config
                     ) extends BasePrinter[Cell] {

  override protected def buildHeader(table: Table[Cell]): Option[String] = {
    if (config.header && !table.isEmpty) {
      val colRange = config.range.map {
        case (start, end) =>
          val startCol = start.head - 'A'
          val endCol = end.head - 'A'
          startCol to endCol
      }.getOrElse(0 until table.getColumnCount)

      // Generate column letters for the header
      val headers = colRange.map(i => columnIndexToLetter(i)).mkString(" | ")
      val separator = colRange.map(_ => "---").mkString(" | ")

      Some(s"| $headers |\n| $separator |")
    } else {
      None
    }
  }

  override protected def buildBody(table: Table[Cell]): Option[String] = {
    val rowRange = config.range.map {
      case (start, end) =>
        val startRow = start.drop(1).toInt - 1 // Convert e.g., A1 -> 0
        val endRow = end.drop(1).toInt - 1
        startRow to endRow
    }.getOrElse(0 until table.getRowCount)

    val colRange = config.range.map {
      case (start, end) =>
        val startCol = start.head - 'A'
        val endCol = end.head - 'A'
        startCol to endCol
    }.getOrElse(0 until table.getColumnCount)

    // Build the Markdown body based on the range
    val rows = rowRange.map { rowIndex =>
      val cells = colRange.map(colIndex => table.getTable(rowIndex)(colIndex).toString).mkString(" | ")
      s"| $cells |"
    }

    if (rows.nonEmpty) Some(rows.mkString("\n")) else None
  }


    override def execute(input: Table[Cell]): String = print(input)
}
