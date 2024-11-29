package table.position

class Position(var _x: Int, var _y: Int) {

  
  def setPosition(newX: Int, newY: Int): Unit = {
    _x = newX
    _y = newY
  }


  def convertToTableIndex(): String = {
    // get position like A1 or B2
    val x = _x + 1
    val y = _y + 1
    val xChar = ('A'.toInt + x).toChar
    xChar.toString + y.toString
  }

  override def equals(other: Any): Boolean = {
    other match {
      case that: Position =>
        that._x == this._x && that._y == this._y
      case _ => false
    }
  }

  override def toString: String = {
    "Position " + _y.toString + " " + _x.toString
  }
}
