package printer

import config.Config
import filters.FilterChain
import models.cell.Cell
import models.supportModels.CSVSeparator
import models.table.Table

class CSVPrinter(sep : CSVSeparator, config: Config ) extends BasePrinter[Cell] {

    override protected def buildBody(table: Table[Cell]): Option[String] = {
        // Check if there's a range in the config
        val rowRange = config.range.map {
            case (start, end) =>
                val startRow = start.drop(1).toInt - 1 // Convert e.g., A1 -> 0
                val endRow = end.drop(1).toInt - 1
                startRow to endRow
        }.getOrElse(0 until table.getRowCount)

        val colRange = config.range.map {
            case (start, end) =>
                val startCol = start.head - 'A' // Convert e.g., A -> 0
                val endCol = end.head - 'A'
                startCol to endCol
        }.getOrElse(0 until table.getColumnCount)

        // Filter rows and columns based on the range and filters
        val rows = rowRange.flatMap { rowIndex => // Use flatMap to eliminate None directly
            val row = table.getTable(rowIndex)
            if (config.filters.isEmpty || FilterChain(config.filters).matches(row)) {
                Some(colRange.map(colIndex => row(colIndex).toString).mkString(sep.value))
            } else {
                None
            }
        }

        if (rows.nonEmpty) Some(rows.mkString("\n")) else None
    }



    override def execute(input: Table[Cell]): String = print(input)

    override protected def buildHeader(table: Table[Cell]): Option[String] = {
        if (config.header) {
            val colRange = config.range.map {
                case (start, end) =>
                    val startCol = start.head - 'A'
                    val endCol = end.head - 'A'
                    startCol to endCol
            }.getOrElse(0 until table.getColumnCount)

            // Generate column letters (e.g., A, B, ..., Z, AA, AB, etc.) based on the range
            val headers = colRange.map(i => columnIndexToLetter(i)).mkString(sep.value)
            Some(headers)
        } else {
            None
        }
    }

}
