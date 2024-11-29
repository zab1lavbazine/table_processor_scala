package table

import cell.Cell
import cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}
import position.{Position, PositionCounter}

import scala.collection.mutable.ArrayBuffer

class Table(private var rows: Int = 2, private var cols: Int = 2) {
  private val positionCounter = PositionCounter
  private var _table: Array[Array[Cell]] = Array.ofDim[Cell](rows, cols)

  initializeTable()

  def getColumnCount: Int = cols

  def getRowCount: Int = rows


  def createTableWithHeaderAndRows(header: Array[String], rows: scala.collection.mutable.Map[Int, List[String]]): Unit = {
    // get the number of columns from the header
    val numberOfColumns = header.length
    // print header
    println(s"Header: ${header.mkString(", ")}")
    // print row and columns
    println(s"Rows: ${rows.mkString(", ")}")

    // Check that all adjusted rows have the same number of columns as the header
    if (rows.exists { case (_, row) => row.length != numberOfColumns }) {
      throw new IllegalArgumentException("All rows must have the same number of columns as the header")
    }
    // init the cells or perform a resize if needed
    initializeCells(rows, numberOfColumns)
  }


  private def initializeCells(rows: scala.collection.mutable.Map[Int, List[String]], numberOfColumns: Int): Unit = {
    // Take the maximum row number from the map
    val maxRowIndex = rows.keys.maxOption.getOrElse(0)
    resize(newRows = maxRowIndex, newCols = numberOfColumns)

    // Initialize cells based on the rows data
    for (rowIndex <- 1 to maxRowIndex) { // Iterate over existing row indices
      for (colIndex <- 0 until numberOfColumns) {
        // Get the value for the current row and column, default to empty if not present
        val cellValue = rows.get(rowIndex) match {
          case Some(values) =>
            if (colIndex < values.length) values(colIndex).trim else "" // Handle missing columns
          case None => "" // Handle missing rows
        }

        // Determine the cell entity based on the content
        val cellEntity: CellEntity = cellValue match {
          case value if value.isEmpty => new EmptyEntity() // Handle empty string as EmptyEntity
          case value if value.forall(_.isDigit) => new NumberEntity(value.toDouble) // Numeric value
          case value => new TextEntity(value) // Default to TextEntity
        }

        val cell = new Cell(cellEntity)
        val position = new Position(rowIndex - 1, colIndex) // Adjust for zero-based index
        setCell(cell = cell, position = position)
      }
    }
  }


  def setCell(cell: Cell, position: Position): Unit = {
    checkPosition(position)
    cell.setId(position.convertToTableIndex())
    _table(position._x)(position._y) = cell
  }

  // Check if the position is within bounds, if not resize the table
  private def checkPosition(position: Position): Unit = {
    if (position._x >= rows || position._y >= cols) {
      resize(position._x + 1, position._y + 1)
    }
  }

  // Resize the table if needed
  protected def resize(newRows: Int, newCols: Int): Unit = {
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

    // Replace the old table with the new resized table
    _table = newTable

    // Update rows and columns to the new sizes
    rows = newRows
    cols = newCols
  }

  // Set a cell based on position string (e.g., "A1", "B2")
  def setCell(cell: Cell, positionStr: String): Unit = {
    val position = positionCounter.countPosition(positionStr)
    checkPosition(position)
    cell.setId(positionStr)
    _table(position._x)(position._y) = cell
  }

  def removeCell(positionStr: String): Unit = {
    val position = positionCounter.countPosition(positionStr)
    checkPosition(position)
    _table(position._x)(position._y) = new Cell()
  }

  def getCell(positionStr: String): Cell = {
    val position = positionCounter.countPosition(positionStr)
    checkGetCellPosition(position = position)
    _table(position._x)(position._y)
  }

  private def checkGetCellPosition(position: Position): Unit = {
    // check for the table size
    if (position._x >= rows || position._y >= cols) {
      throw new IllegalArgumentException("Get cell: cell does not exists")
    }
  }

  // Override toString for table visualization
  override def toString: String = {
    _table.map(row => row.map(_.getContent.toString).mkString(" | ")).mkString("\n")
  }


  // return the full trable like array of arrays / copy
  def getTable: Array[Array[Cell]] = {
    _table.map(_.clone()) // deep clone of the table
  }


  def getTableMap: Map[String, Map[Int, Cell]] = {
    (for (r <- 0 until rows) yield {
      val rowKey = s"${r + 1}"  // You can use a numeric or string representation for rowKey

      val rowMap = (for (c <- 0 until cols) yield {
        c -> _table(r)(c)  // Use integer column index (0, 1, 2, ...) directly
      }).toMap

      rowKey -> rowMap  // Return the rowKey (string) and map of column indices to cells
    }).toMap
  }


  private def columnIndexToExcel(colIndex: Int): String = {
    var col = colIndex + 1 // Excel columns are 1-based, so add 1 to index
    val result = new StringBuilder

    while (col > 0) {
      val remainder = (col - 1) % 26
      result.insert(0, ('A' + remainder).toChar)
      col = (col - 1) / 26
    }

    result.toString()
  }




  def printDebug(): Unit = {
    for (r <- 0 until rows; c <- 0 until cols) {
      println(s"Row: $r, Col: $c, Cell: ${_table(r)(c).debugForPrint()}")
    }
  }

  // Initialize the table with default Cell objects
  private def initializeTable(): Unit = {
    for (r <- 0 until rows; c <- 0 until cols) {
      _table(r)(c) = new Cell() // Initialize each cell
    }
  }

}
