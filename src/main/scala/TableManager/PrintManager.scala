package TableManager

import Cell.Cell
import CellEntity.{EmptyEntity, NumberEntity}
import Table.TableGraph.FilterType

object PrintManager {

  def printDebugTable(table: Array[Array[Cell]]): Unit = {
    println(debugTableString(table))
  }

  def debugTableString(table: Array[Array[Cell]]): String = {
    table.map(_.mkString(", ")).mkString("\n")
  }

  def considerPrintType(array: Array[Array[Cell]], args: List[String]): Unit = {
    val output = exportString(array, args)
    println(output)
  }

  def exportString(table: Array[Array[Cell]], args: List[String]): String = {
    val hasMarkdownFlag = args.contains(MarkdownFlag.name)
    val hasCsvFlag = args.contains(CsvFlag.name)
    val hasHeaderFlag = args.contains(HeaderFlag.name)

    if (hasCsvFlag) {
      tableCsvString(table, hasHeaderFlag)
    } else if (hasMarkdownFlag) {
      tableMarkdownString(table, hasHeaderFlag)
    } else {
      // Default behavior if no flags are provided
      tableDefaultString(table, hasHeaderFlag)
    }
  }

  private def tableDefaultString(table: Array[Array[Cell]], includeHeader: Boolean): String = {
    val header = if (includeHeader) headerString(table(0).length) else ""
    val rows = table.map { row =>
      row.map(_.getContent.toString).mkString(" | ")
    }.mkString("\n")
    s"$header\n$rows"
  }

  private def tableMarkdownString(table: Array[Array[Cell]], includeHeader: Boolean): String = {
    val header = if (includeHeader) headerString(table(0).length) else ""
    val rows = table.tail.map { row =>
      row.map(_.getContent.toString).mkString(" | ")
    }.mkString("\n")
    s"$header\n$rows"
  }

  private def headerString(colCount: Int): String = {
    val headers = (0 until colCount).map(i => ('A' + i).toChar).mkString(" | ")
    s"| $headers |\n|" + "---|" * colCount
  }

  private def tableCsvString(table: Array[Array[Cell]], includeHeader: Boolean): String = {
    val header = if (includeHeader) table(0).indices.map(i => ('A' + i).toChar).mkString(", ") else ""
    val rows = table.tail.map { row =>
      row.map(_.getContent.toString).mkString(", ")
    }.mkString("\n")
    s"$header\n$rows"
  }

  // Existing filter functions can call `printFilteredColumn` or create corresponding `filteredColumnString` methods if needed
}
