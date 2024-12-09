package services.cellService

import models.cell.Cell
import models.cellEntity.CellEntity
import operationVisitors._

class CellServiceImpl extends CellService {

  private def applyOperation(cell1: Cell, cell2: Cell, visitor: CellEntityVisitor): Cell = {
    val result: CellEntity = cell1.content.accept(visitor, cell2.content)
    cell1.copy(content = result) // Create a new cell with the updated content
  }

  def add(cell1: Cell, cell2: Cell): Cell = applyOperation(cell1, cell2, new AddVisitor)

  def subtract(cell1: Cell, cell2: Cell): Cell = applyOperation(cell1, cell2, new SubtractionVisitor)

  def multiply(cell1: Cell, cell2: Cell): Cell = applyOperation(cell1, cell2, new MultiplyVisitor)

  def divide(cell1: Cell, cell2: Cell): Cell = applyOperation(cell1, cell2, new DivideVisitor)
}
