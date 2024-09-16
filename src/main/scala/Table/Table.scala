package Table

import Cell.Cell
import Position.{Position, PositionCounter}

class Table(private var rows: Int = 2, private var cols: Int = 2) {
  private var _table: Array[Array[Cell]] = Array.ofDim[Cell](rows, cols)
  private val positionCounter = PositionCounter

  initializeTable()

  // Initialize the table with default Cell objects
  private def initializeTable(): Unit = {
    for (r <- 0 until rows; c <- 0 until cols) {
      _table(r)(c) = new Cell()  // Initialize each cell
    }
  }


  def getColumnCount : Int = cols
  def getRowCount : Int = rows

  // Set a cell based on position string (e.g., "A1", "B2")
  def setCell(cell: Cell, positionStr: String): Unit = {
    val position = positionCounter.countPosition(positionStr)
    checkPosition(position)
    cell.setId(positionStr)
    _table(position._x)(position._y) = cell  // Access table by row (_x) and column (_y)
  }

  def removeCell(positionStr: String): Unit = {
    val position = positionCounter.countPosition(positionStr)
    checkPosition(position)
    _table(position._x)(position._y) = new Cell()
  }

  def getCell(positionStr : String): Cell = {
    val position = positionCounter.countPosition(positionStr)
    checkPosition(position)
    _table(position._x)(position._y)
  }

  // Check if the position is within bounds, if not resize the table
  private def checkPosition(position: Position): Unit = {
    if (position._x >= rows || position._y >= cols) {
      resize(position._x + 1, position._y + 1)
    }
  }

  // Resize the table if needed
  private def resize(newRows: Int, newCols: Int): Unit = {
    // Create a new table with the new dimensions
    val newTable: Array[Array[Cell]] = Array.ofDim[Cell](newRows, newCols)

    // Copy over existing cells to the new table
    for (r <- 0 until math.min(rows, newRows); c <- 0 until math.min(cols, newCols)) {
      newTable(r)(c) = _table(r)(c)
    }

    // Initialize any new cells if the new size is larger
    for (r <- 0 until newRows; c <- 0 until newCols if newTable(r)(c) == null) {
      newTable(r)(c) = new Cell() // Initialize with default Cell
    }

    _table = newTable
    rows = newRows
    cols = newCols
  }

  // Override toString for table visualization
  override def toString: String = {
    _table.map(row => row.map(_.getContent.toString).mkString(" | ")).mkString("\n")
  }

}
