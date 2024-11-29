package cellEntity

class TextEntity(private var _content: String) extends CellEntity(Text) {
  override def updateContent(newContent: Any): Unit = {
    if (!newContent.isInstanceOf[String]) throw new IllegalArgumentException("Invalid content type")
    _content = newContent.asInstanceOf[String]
  }

  override def toString: String = _content

  override def add(other: CellEntity): CellEntity = other match {
    case text: TextEntity => new TextEntity(_content + text.getContent)
    case number: NumberEntity => new TextEntity(_content + number.toString)
    case _ => throwError(new UnsupportedOperationException("Addition"), this, other)
  }

  // Since text entities typically don't support subtraction or multiplication,
  // we can throw exceptions or return the current instance in those cases.
  override def subtract(other: CellEntity): CellEntity =
    throwError(new UnsupportedOperationException("Subtraction"), this, other)

  override def multiply(other: CellEntity): CellEntity =
    throwError(new UnsupportedOperationException("Multiplication"), this, other)

  override def divide(other: CellEntity): CellEntity =
    throwError(new UnsupportedOperationException("Division"), this, other)

  override def equalsTo(other: CellEntity): Boolean = other match {
    case text: TextEntity => _content == text.getContent
    case _ => false
  }

  override def getContent: String = _content

  override def compare(other: CellEntity): Int = other match {
    case text: TextEntity => _content.compareTo(text.getContent)
    case number: NumberEntity => _content.compareTo(number.getContent.toString)
    case _ => throwError(new UnsupportedOperationException("Comparison"), this, other)
  }




}
