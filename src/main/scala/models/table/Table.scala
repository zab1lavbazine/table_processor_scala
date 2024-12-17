package models.table

import scala.reflect.ClassTag

class Table[T: ClassTag](var rows: Int = 2, var cols: Int = 2) {
  private var _table: Array[Array[T]] = Array.ofDim[T](rows, cols)

  def isEmpty: Boolean = _table.isEmpty

  def getTable: Array[Array[T]] = _table
  def setTable(newTable: Array[Array[T]]): Unit = _table = newTable

  def getRowCount: Int = rows
  def getColumnCount: Int = cols

  def setDimensions(newRows: Int, newCols: Int): Unit = {
    rows = newRows
    cols = newCols
  }


  // ------------------------------- for print only and debug ---------------------------
  override def toString: String = {
    val header = s"Table Dimensions: $rows x $cols\n"
    val content = _table.zipWithIndex.map { case (row, rowIndex) =>
      row.zipWithIndex.map { case (cell, colIndex) =>
        s"[${getExcelColumn(colIndex)}${rowIndex + 1}]: ${cell.toString}"
      }.mkString(" | ")
    }.mkString("\n")
    header + content
  }

  private def getExcelColumn(colIndex: Int): String = {
    var index = colIndex
    val column = new StringBuilder

    while (index >= 0) {
      column.insert(0, (index % 26 + 'A').toChar)
      index = index / 26 - 1
    }
    column.toString
  }
}
