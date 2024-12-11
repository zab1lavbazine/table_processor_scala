package printer

import models.cell.Cell
import models.supportModels.CSVSeparator
import models.table.Table

class CSVPrinter(sep : CSVSeparator, includeHeader : Boolean) extends BasePrinter {

    override def print(table: Table[Cell]): String = {
        val header = buildHeader(table)
        val body = buildBody(table)
        List(header, body).flatten.mkString("\n")
    }

    override protected def buildBody(table: Table[Cell]): Option[String] = {
        val rows = (0 until table.getRowCount).map { rowIndex =>
            (0 until table.getColumnCount).map(colIndex => table.getTable(rowIndex)(colIndex).toString).mkString(sep.value)
        }
        Some(rows.mkString("\n"))
    }

    override def execute(input: Table[Cell]): String = print(input)

    override protected def buildHeader(table: Table[Cell]): Option[String] = {
        if (includeHeader) {
            // Generate a comma-separated header row
            val headers = (0 until table.getColumnCount).map(i => s"Column$i").mkString(sep.value)
            Some(headers)
        } else {
            None
        }
    }
}
