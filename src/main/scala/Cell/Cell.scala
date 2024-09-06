package Cell

import CellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}




class Cell( private var _content : CellEntity = new EmptyEntity) {
  def updateContent(newContent : CellEntity): Unit = {
    _content = newContent
  }

  def getContent : CellEntity = _content

  override def toString: String = _content.toString


  def +(other: Cell): Cell = {
    val result: CellEntity =  this._content.add(other._content)
    new Cell(result)
  }

  def -(other: Cell) : Cell = {
    val result: CellEntity = this._content.subtract(other._content)
    new Cell(result)
  }

  def *(other: Cell): Cell = {
    val result: CellEntity = this._content.multiply(other._content)
    new Cell(result)
  }

  def /(other : Cell): Cell = {
    val result : CellEntity = this._content.divide(other._content)
    new Cell(result)
  }

}
