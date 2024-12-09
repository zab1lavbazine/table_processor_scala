package models.table

import models.cell.Cell

class Table(var rows: Int = 2, var cols: Int = 2) {
  // Internal storage for cells
  private var _table: Array[Array[Cell]] = Array.ofDim[Cell](rows, cols)

  // Provide access to the internal table
  def getTable: Array[Array[Cell]] = _table
  def setTable(newTable: Array[Array[Cell]]): Unit = _table = newTable

  // Provide access to rows and columns
  def getRowCount: Int = rows
  def getColumnCount: Int = cols

  // Set dimensions
  def setDimensions(newRows: Int, newCols: Int): Unit = {
    rows = newRows
    cols = newCols
  }
}
