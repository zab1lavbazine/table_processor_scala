package operationVisitors

import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}

class DivideVisitor extends CellEntityVisitor {

  override def visitNumber(number: NumberEntity, other: CellEntity): CellEntity = other match {
    case NumberEntity(value) if value != 0 => NumberEntity(number.getContent.asInstanceOf[Double] / value)
    case NumberEntity(_) => throw new ArithmeticException("Division by zero")
    case EmptyEntity() => throw new UnsupportedOperationException("Division by empty entity not allowed")
    case _ => throw new UnsupportedOperationException("Division not supported")
  }

  override def visitText(text: TextEntity, other: CellEntity): CellEntity =
    throw new UnsupportedOperationException("Division not supported for text entities")

  override def visitEmpty(empty: EmptyEntity, other: CellEntity): CellEntity =
    throw new UnsupportedOperationException("Division by empty entity not allowed")
}
