package models.cellEntity

import operationVisitors.CellEntityVisitor

case class EmptyEntity() extends CellEntity {
  override type ContentType = String
  override def getContent: String = ""
  override def isEmpty: Boolean = true
  override def nonEmpty: Boolean = false

  override def toString: String = getContent

  override def accept(visitor: CellEntityVisitor, other: CellEntity): CellEntity = {
    visitor.visitEmpty(this, other)
  }

}