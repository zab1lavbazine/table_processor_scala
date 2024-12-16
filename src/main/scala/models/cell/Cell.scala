package models.cell

import models.cellEntity.{CellEntity, EmptyEntity}

case class Cell(content: CellEntity = new EmptyEntity, formula: Option[String] = None, id: Option[String] = None) {

  override def toString: String = content.toString

  def debugForPrint(): String = {
    s"Cell: ${id.getOrElse("NULL")} Content: $content Formula: ${formula.getOrElse("None")}"
  }
}
