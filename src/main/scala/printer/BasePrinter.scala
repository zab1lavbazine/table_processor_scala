package printer

import models.cell.Cell
import models.table.Table

abstract class BasePrinter extends Printer[Cell] {

    protected def buildHeader(table: Table[Cell]): Option[String]

    protected def buildBody(table: Table[Cell]) : Option[String]


    override def print(table: Table[Cell]): String = {
        val headerStr = buildHeader(table)
        val bodyStr = buildBody(table)
        headerStr.get + bodyStr.get
    }
  
}
