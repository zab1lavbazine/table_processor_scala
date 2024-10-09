package TableManager

import Cell.Cell
import CellEntity.{EmptyEntity, NumberEntity}
import Table.TableGraph.{FilterType, IsEmpty, IsNotEmpty, WithOperator}

object PrintManager {


  def printTable(table: Array[Array[Cell]], args: List[String]): String = {
    val headerFlag = args.contains(HeaderFlag.name)
    val markdownFlag = args.contains(MarkdownFlag.name)
    val csvFlag = args.contains(CsvFlag.name)

    // consider using a match statement here
    if (csvFlag) {
      makeCsvFormat(table, headerFlag)
    } else {
      makeMarkDownFormat(table, headerFlag)
    }
  }

  def filterTable(table: Array[Array[Cell]], filterType: FilterType, args: List[String]): String = {
    val headerFlag = args.contains(HeaderFlag.name)
    val markdownFlag = args.contains(MarkdownFlag.name)
    val csvFlag = args.contains(CsvFlag.name)

    val column = args.head
    val colIndex = column.head - 'A'
    

    // Get the predicate filter for filtering the table
    val predicate = getPredicateFilter(filterType, args(1), args(2))
    // Filter the table rows based on the predicate for the given column
    val filteredRows = table.filter(row => predicate(row(colIndex)))

    // Project only the specific column from each filtered row
    val filteredColumn = filteredRows.map(row => Array(row(colIndex)))

    // Output the filtered column in the specified format
    if (csvFlag) {
      makeCsvFormat(filteredColumn, headerFlag)
    } else if (markdownFlag || !csvFlag) {
      makeMarkDownFormat(filteredColumn, headerFlag)
    } else {
      ""
    }
  }

  // making csv format for the table
  private def makeCsvFormat(table: Array[Array[Cell]], headerFlag: Boolean, from: Int = 0): String = {
    val rows = table.map { row =>
      row.map(_.getContent.toString).mkString(",")
    }.mkString("\n")
    if (headerFlag) {
      val header = makeCsvHeader(from, table)
      s"$header\n$rows"
    } else {
      rows
    }
  }

  private def makeCsvHeader(fromIndex: Int, table: Array[Array[Cell]]): String = {
    val numColumns = table.headOption.map(_.length).getOrElse(0) // Get the number of columns
    val headers = (fromIndex until numColumns).map(i => ('A' + i).toChar).mkString(",")
    s"$headers"
  }

  // making Markdown format for the table
  private def makeMarkDownFormat(table: Array[Array[Cell]], headerFlag: Boolean, from: Int = 0): String = {
    val rows = table.map { row =>
      row.slice(from, table.length).map(cell => cell.getContent.toString).mkString(" | ")
    }.map(row => s"| $row |").mkString("\n")
    if (headerFlag) {
      val header = makeMarkdownHeader(from, table)
      s"$header\n$rows"
    } else {
      rows
    }
  }

  // making header for the table
  private def makeMarkdownHeader(fromIndex: Int, table: Array[Array[Cell]]): String = {
    val numColumns = table.headOption.map(_.length).getOrElse(0) // Get the number of columns
    val headers = (fromIndex until numColumns).map(i => ('A' + i).toChar).mkString(" | ")
    s"| $headers |\n|" + "---|" * (numColumns - fromIndex)
  }

  private def getPredicateFilter(filterType: FilterType, operator: String = null, value: String = null): Cell => Boolean = {
    filterType match {
      case IsEmpty => (cell: Cell) => cell.getContent.isEmpty
      case IsNotEmpty => (cell: Cell) => !cell.getContent.isEmpty
      case WithOperator => {
        operator match {
          case "==" => (cell: Cell) => cell.getContent.toString == value
          case "!=" => (cell: Cell) => cell.getContent.toString != value
          case ">" => (cell: Cell) => cell.getContent.toString > value
          case "<" => (cell: Cell) => cell.getContent.toString < value
          case ">=" => (cell: Cell) => cell.getContent.toString >= value
          case "<=" => (cell: Cell) => cell.getContent.toString <= value
          case _ => throw new IllegalArgumentException("Invalid operator")
        }
      }
    }
  }

  def exportTable(table: Array[Array[Cell]], args: List[String]): String = {
    val headerFlag = args.contains(HeaderFlag.name)
    val markdownFlag = args.contains(MarkdownFlag.name)
    val csvFlag = args.contains(CsvFlag.name)
    // get the separator flag from the arguments
    val separatorFlag = args.indexOf(SeparatorFlag.name)
    val separator = if (separatorFlag != -1) {
      Some(args(separatorFlag + 1))
    } else {
      None
    }

    // consider using a match statement here
    withSeparator(table, headerFlag, separator)
  }

  private def withSeparator(table: Array[Array[Cell]], headerFlag: Boolean, separator: Option[String]): String = {
    // get the separator and use it
    val separatorString = separator.getOrElse(" | ")
    val rows = table.map { row =>
      row.map(_.getContent.toString).mkString(separatorString)
    }.map { row =>
      s"$separatorString $row $separatorString"
    }.mkString("\n")

    if (headerFlag) {
      val header = makeCsvHeader(0, table)
      s"$header\n$rows"
    } else {
      rows
    }
  }
}
