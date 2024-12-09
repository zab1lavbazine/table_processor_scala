package services.tableService

import models.cell.Cell
import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}
import models.position.Position
import models.table.Table
import services.positionService.PositionService

import scala.collection.mutable

class TableServiceImpl(positionService: PositionService) extends TableService {

  // Initialize a table with default cells
  def initializeTable(table: Table): Unit = {
    for (r <- 0 until table.getRowCount; c <- 0 until table.getColumnCount) {
      table.getTable(r)(c) = new Cell(new EmptyEntity())
    }
  }

  // Resize the table if needed
  def resizeTable(table: Table, newRows: Int, newCols: Int): Unit = {
    val currentRows = table.getRowCount
    val currentCols = table.getColumnCount

    val newTable: Array[Array[Cell]] = Array.ofDim[Cell](newRows, newCols)

    // Copy existing cells
    for (r <- 0 until math.min(currentRows, newRows); c <- 0 until math.min(currentCols, newCols)) {
      newTable(r)(c) = table.getTable(r)(c)
    }

    // Initialize new cells
    for (r <- 0 until newRows; c <- 0 until newCols if newTable(r)(c) == null) {
      newTable(r)(c) = new Cell(new EmptyEntity())
    }

    table.setTable(newTable)
    table.setDimensions(newRows, newCols)
  }

  // Set a cell based on Position
  def setCell(table: Table, cell: Cell, position: Position): Unit = {
    if (position.x >= table.getRowCount || position.y >= table.getColumnCount) {
      resizeTable(table, math.max(table.getRowCount, position.x + 1), math.max(table.getColumnCount, position.y + 1))
    }
    table.getTable(position.x)(position.y) = cell
  }

  // Get a cell at a given position
  def getCell(table: Table, position: Position): Cell = {
    if (position.x >= table.getRowCount || position.y >= table.getColumnCount) {
      throw new IllegalArgumentException(s"Invalid position: ($position)")
    }
    table.getTable(position.x)(position.y)
  }

  // Set a cell using a position string (e.g., "A1")
  def setCellByString(table: Table, cell: Cell, positionStr: String): Unit = {
    val position = positionService.countPosition(positionStr)
    setCell(table, cell, position)
  }

  // Initialize table with header and rows
  def initializeTableWithHeaderAndRows(
                                        table: Table,
                                        header: Array[String],
                                        rows: mutable.Map[Int, List[String]]
                                      ): Unit = {
    val numCols = header.length

    // Validate rows
    if (rows.exists { case (_, row) => row.length != numCols }) {
      throw new IllegalArgumentException("All rows must have the same number of columns as the header")
    }

    // Resize table
    val maxRowIndex = rows.keys.maxOption.getOrElse(0)
    resizeTable(table, maxRowIndex, numCols)

    // Populate cells
    for ((rowIndex, rowValues) <- rows) {
      for ((value, colIndex) <- rowValues.zipWithIndex) {
        val cellEntity: CellEntity = value match {
          case v if v.isEmpty => new EmptyEntity()
          case v if v.forall(_.isDigit) => new NumberEntity(v.toDouble)
          case v => new TextEntity(v)
        }
        setCell(table, new Cell(cellEntity), Position(rowIndex - 1, colIndex))
      }
    }
  }


  def tableToString(table: Table): String = {
    table.getTable.map(row => row.map(_.toString).mkString(" | ")).mkString("\n")
  }

}
