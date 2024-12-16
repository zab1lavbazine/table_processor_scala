package operationVisitors

import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}

trait CellEntityVisitor {
  def visitNumber(number: NumberEntity, other: CellEntity): CellEntity
  def visitText(text: TextEntity, other: CellEntity): CellEntity
  def visitEmpty(empty: EmptyEntity, other: CellEntity): CellEntity
}

