//package printManager
//
//import cell.Cell
//import cellEntity.{CellEntity, NumberEntity, TextEntity}
//import commands.{CsvFlag, HeaderFlag, MarkdownFlag, RangeFlag}
//import table.tableGraph.{FilterType, IsEmpty, IsNotEmpty, WithOperator}
//
//object PrintManager {
//
//  def printTable(table: Array[Array[Cell]], args: List[String]): String = {
//    val headerFlag = args.contains(HeaderFlag.name)
//    val markdownFlag = args.contains(MarkdownFlag.name)
//    val csvFlag = args.contains(CsvFlag.name)
//
//    // Extract range
//    val (filteredTable, startCol, endCol) = extractRange(table, args)
//
//    // Choose the output format
//    if (csvFlag) {
//      makeCsvFormat(filteredTable, headerFlag, startCol, endCol)
//    } else {
//      makeMarkdownFormat(filteredTable, headerFlag, startCol, endCol)
//    }
//  }
//
//  def filterTable(table: Array[Array[Cell]], filterType: FilterType, args: List[String]): String = {
//    val headerFlag = args.contains(HeaderFlag.name)
//    val markdownFlag = args.contains(MarkdownFlag.name)
//    val csvFlag = args.contains(CsvFlag.name)
//
//    val column = args.headOption.getOrElse("")
//    val colIndex = column.head - 'A'
//
//    val operator = args.lift(1).getOrElse(null)
//    val value = args.lift(2).getOrElse(null)
//
//    val predicate = getPredicateFilter(filterType, operator, value)
//
//    // Filter rows based on the predicate
//    val filteredRows = table.filter(row => predicate(row(colIndex)))
//
//    // Project only the specific column
//    val filteredColumn = filteredRows.map(row => Array(row(colIndex)))
//
//    // Choose the output format
//    if (csvFlag) {
//      makeCsvFormat(filteredColumn, headerFlag, colIndex, colIndex)
//    } else {
//      makeMarkdownFormat(filteredColumn, headerFlag, colIndex, colIndex)
//    }
//  }
//
//  private def extractRange(table: Array[Array[Cell]], args: List[String]): (Array[Array[Cell]], Int, Int) = {
//    args.indexOf(RangeFlag.name) match {
//      case idx if idx >= 0 && idx + 1 < args.length =>
//        val range = args(idx + 1).split("-").map(_.trim)
//        if (range.length == 2) {
//          val (startRow, startCol) = parsePosition(range(0))
//          val (endRow, endCol) = parsePosition(range(1))
//          // check that end is not before start position
//          if (!isValidRange(startRow, startCol, endRow, endCol, table)) {
//            throw new IllegalArgumentException(s"End position (${range(1)}) is before start position (${range(0)})")
//          }
//          val subTable = table.slice(startRow, endRow + 1).map(row => row.slice(startCol, endCol + 1))
//          (subTable, startCol, endCol)
//        } else {
//          (table, 0, table.headOption.map(_.length - 1).getOrElse(0))
//        }
//      case _ =>
//        (table, 0, table.headOption.map(_.length - 1).getOrElse(0))
//    }
//  }
//
//
//private def isValidRange(
//    startRow: Int,
//    startCol: Int,
//    endRow: Int,
//    endCol: Int,
//    table: Array[Array[Cell]]
//): Boolean = {
//  val numRows = table.length
//  val numCols = if (numRows > 0) table(0).length else 0
//
//  // Check if the range is within the bounds of the table
//  val isWithinBounds =
//    startRow >= 0 && startRow < numRows &&
//      endRow >= 0 && endRow < numRows &&
//      startCol >= 0 && startCol < numCols &&
//      endCol >= 0 && endCol < numCols
//
//  // Ensure the start position is before or equal to the end position
//  val isStartBeforeOrEqualEnd =
//    startRow < endRow || (startRow == endRow && startCol <= endCol)
//
//  isWithinBounds && isStartBeforeOrEqualEnd
//}
//
//
//
//  private def parsePosition(position: String): (Int, Int) = {
//    val col = position.charAt(0) - 'A' // Convert column letter to 0-based index
//    val row = position.substring(1).toInt - 1 // Convert row number to 0-based index
//    (row, col)
//  }
//
//  private def makeCsvFormat(table: Array[Array[Cell]], headerFlag: Boolean, startCol: Int, endCol: Int): String = {
//    val rows = table.map(_.map(_.getContent.toString).mkString(",")).mkString("\n")
//    if (headerFlag) {
//      val header = makeCsvHeader(startCol, endCol)
//      s"$header\n$rows"
//    } else rows
//  }
//
//  private def makeMarkdownFormat(table: Array[Array[Cell]], headerFlag: Boolean, startCol: Int, endCol: Int): String = {
//    val rows = table.map { row =>
//      row.map(_.getContent.toString).mkString(" | ")
//    }.map(row => s"| $row |").mkString("\n")
//
//    if (headerFlag) {
//      val header = makeMarkdownHeader(startCol, endCol)
//      s"$header\n$rows"
//    } else {
//      rows
//    }
//  }
//
//  private def makeMarkdownHeader(startCol: Int, endCol: Int): String = {
//    val headers = (startCol to endCol).map(i => ('A' + i).toChar).mkString(" | ")
//    val separator = (startCol to endCol).map(_ => "---").mkString(" | ")
//    s"| $headers |\n| $separator |"
//  }
//
//  private def makeCsvHeader(startCol: Int, endCol: Int): String = {
//    (startCol to endCol).map(i => ('A' + i).toChar).mkString(",")
//  }
//
//  private def getPredicateFilter(filterType: FilterType, operator: String = null, value: String = null): Cell => Boolean = {
//    filterType match {
//      case IsEmpty     => (cell: Cell) => cell.getContent.isEmpty
//      case IsNotEmpty  => (cell: Cell) => !cell.getContent.isEmpty
//      case WithOperator =>
//        val cellEntityToCompare = determineCellEntityToCompare(value)
//        operator match {
//          case "==" => (cell: Cell) => cell.getContent.equalsTo(cellEntityToCompare)
//          case "!=" => (cell: Cell) => !cell.getContent.equalsTo(cellEntityToCompare)
//          case ">"  => (cell: Cell) => cell.getContent.compare(cellEntityToCompare) > 0
//          case "<"  => (cell: Cell) => cell.getContent.compare(cellEntityToCompare) < 0
//          case ">=" => (cell: Cell) => cell.getContent.compare(cellEntityToCompare) >= 0
//          case "<=" => (cell: Cell) => cell.getContent.compare(cellEntityToCompare) <= 0
//          case _    => throw new IllegalArgumentException("Invalid operator")
//        }
//    }
//  }
//
//
//  private def determineCellEntityToCompare(value: String): CellEntity = {
//    try {
//      new NumberEntity(value.toDouble)
//    } catch {
//      case _: NumberFormatException => new TextEntity(value)
//    }
//  }
//}
