package models.cellEntity

import operationVisitors.CellEntityVisitor

case class NumberEntity(private val _content: Double) extends CellEntity {
  override type ContentType = Double
  override def getContent: Double = _content

  override def isEmpty: Boolean = false

  override def nonEmpty: Boolean = true

  override def toString: String = getContent.toString

  override def accept(visitor: CellEntityVisitor, other: CellEntity): CellEntity = {
    visitor.visitNumber(this, other)
  }

}
