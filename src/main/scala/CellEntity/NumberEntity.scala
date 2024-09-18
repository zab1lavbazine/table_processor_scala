package CellEntity

class NumberEntity(private var _content: Double) extends CellEntity(Num) {
  def updateContent(newContent: Double): Unit = {
    _content = newContent
  }

  def getContent: Double = _content

  override def toString: String = _content.toString

  override def add(other: CellEntity): CellEntity = other match {
    case number: NumberEntity => new NumberEntity(_content + number._content)
    case text: TextEntity => new TextEntity(_content.toString + text)
    case _: EmptyEntity => new NumberEntity(_content)
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString} and ${other.getEntityType.toString}")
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
