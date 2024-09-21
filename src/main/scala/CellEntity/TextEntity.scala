package CellEntity

class TextEntity(private var _content: String) extends CellEntity(Text) {
  override def updateContent(newContent: Any): Unit = {
    if (!newContent.isInstanceOf[String]) throw new IllegalArgumentException("Invalid content type")
    _content = newContent.asInstanceOf[String]
  }

  override def toString: String = _content

  override def add(other: CellEntity): CellEntity = other match {
    case text: TextEntity => new TextEntity(_content + text.getContent)
    case number: NumberEntity => new TextEntity(_content + number.toString)
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString}")
  }

  override def getContent: String = _content

  // Since text entities typically don't support subtraction or multiplication,
  // we can throw exceptions or return the current instance in those cases.
  override def subtract(other: CellEntity): CellEntity =
    throw new UnsupportedOperationException(s"Subtraction is not supported for ${this.getEntityType.toString} entities")

  override def multiply(other: CellEntity): CellEntity =
    throw new UnsupportedOperationException(s"Multiplication is not supported for ${this.getEntityType.toString} entities")

  override def divide(other: CellEntity): CellEntity =
    throw new UnsupportedOperationException(s"Divide is not possible for the ${this.getEntityType.toString} entities")

  override def equalsTo(other: CellEntity): Boolean = other match {
    case text: TextEntity => _content == text.getContent
    case _ => false
  }

  override def compare(other: CellEntity): Int = other match {
    case text: TextEntity => _content.compareTo(text.getContent)
    case number: NumberEntity => _content.compareTo(number.getContent.toString)
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString}")
  }
}
