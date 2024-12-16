package services.cellService

import models.cell.Cell

trait CellService {
  /**
   * Add the content of two cells and return the result as a new cell.
   *
   * @param cell1 The first cell.
   * @param cell2 The second cell.
   * @return A new cell containing the result of the addition.
   */
  def add(cell1: Cell, cell2: Cell): Cell

  /**
   * Subtract the content of one cell from another and return the result as a new cell.
   *
   * @param cell1 The first cell.
   * @param cell2 The second cell.
   * @return A new cell containing the result of the subtraction.
   */
  def subtract(cell1: Cell, cell2: Cell): Cell

  /**
   * Multiply the content of two cells and return the result as a new cell.
   *
   * @param cell1 The first cell.
   * @param cell2 The second cell.
   * @return A new cell containing the result of the multiplication.
   */
  def multiply(cell1: Cell, cell2: Cell): Cell

  /**
   * Divide the content of one cell by another and return the result as a new cell.
   *
   * @param cell1 The first cell.
   * @param cell2 The second cell.
   * @return A new cell containing the result of the division.
   */
  def divide(cell1: Cell, cell2: Cell): Cell
}
