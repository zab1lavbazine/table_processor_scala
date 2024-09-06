package Table.Position

class Position(var _x : Int, var _y : Int) {
  def setPosition(newX : Int, newY : Int): Unit = {
    _x = newX
    _y = newY
  }

  override def toString: String = {
    "Position " + _y.toString + " " + _x.toString
  }
}
