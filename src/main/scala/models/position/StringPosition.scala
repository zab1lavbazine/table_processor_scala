package position

case class StringPosition(val position : String) extends Position{
    override def getPosition(): String = position
}
