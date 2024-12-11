package filters

import models.cell.Cell

import scala.collection.mutable.ArrayBuffer

case class EmptyFilter(colIndex: Int, isEmpty: Boolean) extends Filter {
    override def matches(row: ArrayBuffer[Cell]): Boolean = {
        if (colIndex >= row.length) false // Out of bounds
        else if (isEmpty) row(colIndex) == null || row(colIndex).toString.isEmpty
        else row(colIndex) != null && row(colIndex).toString.nonEmpty
    }
}
