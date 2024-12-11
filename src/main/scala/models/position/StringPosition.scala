package models.position

case class StringPosition(val position : String) extends Position{
    override def getPosition: String = position

    override def toString: String = s"Position: $position"
}
