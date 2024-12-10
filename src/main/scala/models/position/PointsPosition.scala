package models.position

case class PointsPosition(x: Int, y: Int) extends Position {

  override def toString: String = s"Position(x=$x, y=$y)"

  override def getPosition(): (Int, Int) = (x, y)

}

