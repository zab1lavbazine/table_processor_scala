package Cell

import CellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}
import Table.Position.Position


class Cell(private var _content: CellEntity = new EmptyEntity, private var _formula: String = null) {

  private var _id: Option[String] = None

  def getId: String = _id.get

  def setId(id: String): Unit = {
    _id = Option(id)
  }

  def updateContent(newContent: CellEntity): Unit = {
    _content = newContent
  }

  def getFormula: String = _formula

  def setFormula(formula: String): Unit = {
    _formula = formula
  }

  def getContent: CellEntity = _content

  override def toString: String = _content.toString

  def debugForPrint(): String = {
    s"Cell: ${_id.getOrElse("NULL")} Content: ${_content.toString} Formula: ${_formula}"
  }


  def +(other: Cell): Cell = {
    val result: CellEntity = this._content.add(other._content)
    new Cell(result)
  }

  def -(other: Cell): Cell = {
    val result: CellEntity = this._content.subtract(other._content)
    new Cell(result)
  }

  def *(other: Cell): Cell = {
    val result: CellEntity = this._content.multiply(other._content)
    new Cell(result)
  }

  def /(other: Cell): Cell = {
    val result: CellEntity = this._content.divide(other._content)
    new Cell(result)
  }

  override def hashCode(): Int = _id.hashCode()

  override def equals(other: Any): Boolean = other match {
    case that: Cell => this._id == that._id
    case _ => false
  }

}
