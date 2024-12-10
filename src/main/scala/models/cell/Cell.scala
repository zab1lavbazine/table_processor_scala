package models.cell

case class Cell[T](content: T, formula: Option[String] = None, id: Option[String] = None) {

  override def toString: String = content.toString

  def debugForPrint(): String = {
    s"Cell: ${id.getOrElse("NULL")} Content: $content Formula: ${formula.getOrElse("None")}"
  }
}
