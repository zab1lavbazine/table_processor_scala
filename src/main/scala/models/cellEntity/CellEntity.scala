package models.cellEntity

import operationVisitors.CellEntityVisitor


trait CellEntity{
  type ContentType
  def getContent: ContentType
  def accept(visitor: CellEntityVisitor, other : CellEntity): CellEntity
  def isEmpty: Boolean
  def nonEmpty: Boolean

  def toString: String
}