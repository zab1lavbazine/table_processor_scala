package operationVisitors

import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}

class AddVisitor extends CellEntityVisitor {

  override def visitNumber(number: NumberEntity, other: CellEntity): CellEntity = other match {
    case n: NumberEntity =>  NumberEntity(number.getContent + n.getContent)
    case t: TextEntity   =>  TextEntity(number.getContent.toString + t.getContent)
    case _: EmptyEntity  => number
    case _ => throw new UnsupportedOperationException("Addition not supported")
  }

  override def visitText(text: TextEntity, other: CellEntity): CellEntity = other match {
    case t: TextEntity   =>  TextEntity(text.getContent + t.getContent)
    case n: NumberEntity =>  TextEntity(text.getContent + n.getContent.toString)
    case _: EmptyEntity  => text
    case _ => throw new UnsupportedOperationException("Addition not supported")
  }

  override def visitEmpty(empty: EmptyEntity, other: CellEntity): CellEntity = other match {
    case _: EmptyEntity => empty
    case _ => other
  }
}
