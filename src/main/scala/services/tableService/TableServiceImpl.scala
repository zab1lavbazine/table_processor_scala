package services.tableService

import models.cell.Cell
import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}
import models.position.Position
import models.table.Table
import services.positionService.PositionService

import scala.collection.mutable

class TableServiceImpl(
                         private val positionService: PositionService,
                         private var _table : Table[Cell]
                       ) extends TableService[Cell] {

  // Initialize a table with default cells
  def initializeTable(): Unit = {
    for (r <- 0 until _table.getRowCount; c <- 0 until _table.getColumnCount) {
      _table.getTable(r)(c) = new Cell(new EmptyEntity())
    }
  }

  // Resize the table if needed
  def resizeTable( newRows: Int, newCols: Int): Unit = {
    val currentRows = _table.getRowCount
    val currentCols = _table.getColumnCount

    val newTable: Array[Array[Cell]] = Array.ofDim[Cell](newRows, newCols)

    // Copy existing cells
    for (r <- 0 until math.min(currentRows, newRows); c <- 0 until math.min(currentCols, newCols)) {
      newTable(r)(c) = _table.getTable(r)(c)
    }

    // Initialize new cells
    for (r <- 0 until newRows; c <- 0 until newCols if newTable(r)(c) == null) {
      newTable(r)(c) = new Cell(new EmptyEntity())
    }

    _table.setTable(newTable)
    _table.setDimensions(newRows, newCols)
  }

  def tableToString(): String = {
    _table.getTable.map(row => row.map(_.toString).mkString(" | ")).mkString("\n")
  }

  override def setCell(cell: Cell, position: Position): Unit = {
    val (rowIndex, colIndex) = positionService.getPosition(position)
    _table.getTable(rowIndex)(colIndex) = cell
  }

  override def getCell(position: Position): Cell = {
    val (rowIndex, colIndex) = positionService.getPosition(position)
    _table.getTable(rowIndex)(colIndex)
  }

  override def setTable(table: Table[Cell]): Unit = {
    this._table = table
  }

  override def getTable: Table[Cell] = _table
}
