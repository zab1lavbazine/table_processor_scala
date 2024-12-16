package models.supportModels

case class CSVSeparator( value: String) extends Separator {
  override def getSeparator: String = value
}
