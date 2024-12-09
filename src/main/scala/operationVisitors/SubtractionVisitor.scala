package operationVisitors

import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}

class SubtractionVisitor extends CellEntityVisitor {

  override def visitNumber(number: NumberEntity, other: CellEntity): CellEntity = other match {
    case NumberEntity(value) => NumberEntity(number.getContent - value)
    case EmptyEntity() => number // Subtracting empty has no effect
    case _ => throw new UnsupportedOperationException("Subtraction not supported")
  }

  override def visitText(text: TextEntity, other: CellEntity): CellEntity =
    throw new UnsupportedOperationException("Subtraction not supported for text entities")

  override def visitEmpty(empty: EmptyEntity, other: CellEntity): CellEntity = other match {
    case EmptyEntity() => empty // If both are empty, return empty
    case _ => other // Subtracting empty has no effect, return the non-empty entity
  }
}
