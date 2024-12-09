package operationVisitors

import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}

class AddVisitor extends CellEntityVisitor {

  override def visitNumber(number: NumberEntity, other: CellEntity): CellEntity = other match {
    case n: NumberEntity =>  NumberEntity(number.getContent + n.getContent)
    case t: TextEntity   =>  TextEntity(t.getContent + number.getContent.toString)
    case _: EmptyEntity  => number
    case _ => throw new UnsupportedOperationException("Addition not supported")
  }

  override def visitText(text: TextEntity, other: CellEntity): CellEntity = other match {
    case t: TextEntity   => new TextEntity(text.getContent + t.getContent)
    case n: NumberEntity => new TextEntity(text.getContent + n.getContent.toString)
    case _: EmptyEntity  => text
    case _ => throw new UnsupportedOperationException("Addition not supported")
  }

  override def visitEmpty(empty: EmptyEntity, other: CellEntity): CellEntity = other match {
    case _: EmptyEntity => empty
    case _ => other
  }
}
