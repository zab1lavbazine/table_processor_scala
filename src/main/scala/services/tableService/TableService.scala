package services.tableService
import models.cell.Cell
import models.position.Position
import models.table.Table

import scala.collection.mutable

trait TableService {

  /**
   * Initialize a table with default cells.
   *
   * @param table The table to initialize.
   */
  def initializeTable(table: Table): Unit

  /**
   * Resize a table to the specified number of rows and columns.
   *
   * @param table The table to resize.
   * @param newRows The new number of rows.
   * @param newCols The new number of columns.
   */
  def resizeTable(table: Table, newRows: Int, newCols: Int): Unit

  /**
   * Set a cell at a specific position in the table.
   *
   * @param table The table to update.
   * @param cell The cell to set.
   * @param position The position where the cell should be placed.
   */
  def setCell(table: Table, cell: Cell, position: Position): Unit

  /**
   * Get a cell at a specific position in the table.
   *
   * @param table The table to query.
   * @param position The position of the cell.
   * @return The cell at the specified position.
   * @throws IllegalArgumentException if the position is invalid.
   */
  def getCell(table: Table, position: Position): Cell

  /**
   * Set a cell at a position specified by a string (e.g., "A1").
   *
   * @param table The table to update.
   * @param cell The cell to set.
   * @param positionStr The position string.
   */
  def setCellByString(table: Table, cell: Cell, positionStr: String): Unit

  /**
   * Initialize a table with a header and rows of data.
   *
   * @param table The table to initialize.
   * @param header The header for the table.
   * @param rows A map of row indices to row data.
   */
  def initializeTableWithHeaderAndRows(
                                        table: Table,
                                        header: Array[String],
                                        rows: mutable.Map[Int, List[String]]
                                      ): Unit

  /**
   * Convert a table to a string representation.
   *
   * @param table The table to convert.
   * @return A string representation of the table.
   */
  def tableToString(table: Table): String
}
