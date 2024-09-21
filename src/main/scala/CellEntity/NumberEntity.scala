package CellEntity

class NumberEntity(private var _content: Double) extends CellEntity(Num) {

  override def updateContent(newContent: Any): Unit = {
    if (!newContent.isInstanceOf[Double]) throw new IllegalArgumentException("Invalid content type")
    _content = newContent.asInstanceOf[Double]
  }

  override def getContent: Double = _content

  override def add(other: CellEntity): CellEntity = other match {
    case number: NumberEntity => new NumberEntity(_content + number._content)
    case text: TextEntity => new TextEntity(this.toString + text)
    case _: EmptyEntity => new NumberEntity(_content)
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString} and ${other.getEntityType.toString}")
  }

  override def toString: String = {
    // check if double is a whole number and return it as an integer
    if (_content % 1 == 0) _content.toInt.toString
    else _content.toString
  }

  override def subtract(other: CellEntity): CellEntity = other match {
    case number: NumberEntity => new NumberEntity(_content - number._content)
    case _: EmptyEntity => new NumberEntity(_content)
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString} and ${other.getEntityType.toString}")
  }

  override def multiply(other: CellEntity): CellEntity = other match {
    case number: NumberEntity => new NumberEntity(_content * number._content)
    case _: EmptyEntity => new NumberEntity(_content)
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString} and ${other.getEntityType.toString}")
  }

  override def divide(other: CellEntity): CellEntity = other match {
    case number: NumberEntity => new NumberEntity(_content / number._content)
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString} and ${other.getEntityType.toString}")
  }

  override def equalsTo(other: CellEntity): Boolean = other match {
    case number: NumberEntity => _content == number._content
    case _ => false
  }

  override def compare(other: CellEntity): Int = other match {
    case number: NumberEntity => _content.compareTo(number._content)
    case text: TextEntity => _content.compareTo(text.getContent.toDouble)
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString} and ${other.getEntityType.toString}")
  }


}
