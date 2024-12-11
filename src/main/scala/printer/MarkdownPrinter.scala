package printer

import models.cell.Cell
import models.table.Table

class MarkdownPrinter(
                     includeHeader: Boolean
                     ) extends BasePrinter {

    override def print(table: Table[Cell]): String = {
        val header = buildHeader(table)
        val body = buildBody(table)
        List(header, body).flatten.mkString("\n")
    }

    override protected def buildHeader(table: Table[Cell]): Option[String] = {
        if (includeHeader) {
            // Generate a Markdown table header
            val headers = (0 until table.getColumnCount).map(i => s"Column$i").mkString(" | ")
            val separator = (0 until table.getColumnCount).map(_ => "---").mkString(" | ")
            Some(s"| $headers |\n| $separator |")
        } else {
            None
        }
    }

    override protected def buildBody(table: Table[Cell]): Option[String] = {
        val rows = (0 until table.getRowCount).map { rowIndex =>
            val cells = (0 until table.getColumnCount).map(colIndex => table.getTable(rowIndex)(colIndex).toString).mkString(" | ")
            s"| $cells |"
        }
        Some(rows.mkString("\n"))
    }

    override def execute(input: Table[Cell]): String = print(input)
}
