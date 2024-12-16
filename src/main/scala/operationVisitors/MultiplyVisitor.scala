package operationVisitors

import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}

class MultiplyVisitor extends CellEntityVisitor {

  override def visitNumber(number: NumberEntity, other: CellEntity): CellEntity = other match {
    case NumberEntity(value) => NumberEntity(number.getContent * value)
    case EmptyEntity() => EmptyEntity() // Multiplying with empty results in empty
    case _ => throw new UnsupportedOperationException("Multiplication not supported")
  }

  override def visitText(text: TextEntity, other: CellEntity): CellEntity =
    throw new UnsupportedOperationException("Multiplication not supported for text entities")

  override def visitEmpty(empty: EmptyEntity, other: CellEntity): CellEntity = EmptyEntity() // Multiplying with empty always results in empty

}