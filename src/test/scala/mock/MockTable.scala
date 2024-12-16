package mock

import models.cell.Cell
import models.table.Table

// Mock implementation of Table
object MockTable {
  def apply(data: Seq[Seq[Cell]]): Table[Cell] = {
    val rows = data.length
    val cols = if (rows > 0) data.head.length else 0
    val table = new Table[Cell](rows, cols)
    val cellData = data.map(_.toArray).toArray

    table.setTable(cellData)
    table
  }
}
