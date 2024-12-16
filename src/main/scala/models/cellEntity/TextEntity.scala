package models.cellEntity

import operationVisitors.CellEntityVisitor

case class TextEntity(private val _content: String) extends CellEntity {

  override type ContentType = String
  override def getContent: String = _content
  override def isEmpty: Boolean = false
  override def nonEmpty: Boolean = true

  override def toString: String = getContent

  override def accept(visitor: CellEntityVisitor, other: CellEntity): CellEntity = {
    visitor.visitText(this, other)
  }

}
