package printer

import models.cell.Cell
import models.table.Table

abstract class BasePrinter[T] extends Printer[T] {

    protected def buildHeader(table: Table[T]): Option[String]

    protected def buildBody(table: Table[T]) : Option[String]


    override def print(table: Table[T]): String = {
        if (table.isEmpty) return ""
        val headerStr = buildHeader(table)
        val bodyStr = buildBody(table)
        if (headerStr.isEmpty && bodyStr.isEmpty) return ""
        List(headerStr, bodyStr).flatten.mkString("\n")
    }


    protected def columnIndexToLetter(index: Int): String = {
        @scala.annotation.tailrec
        def convert(index: Int, result: String): String = {
            if (index < 0) result
            else convert((index / 26) - 1, ((index % 26) + 'A').toChar + result)
        }
        convert(index, "")
    }


  
}
