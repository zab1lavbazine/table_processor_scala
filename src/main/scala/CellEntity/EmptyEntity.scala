package CellEntity

class EmptyEntity extends CellEntity(Emp) {
  override def toString: String = "EMPTY"

  override def add(other: CellEntity): CellEntity = other match {
    case number: NumberEntity => number
    case text: TextEntity => text
    case _: EmptyEntity => this
    case _ => throw new IllegalArgumentException(s"Invalid type for addition with ${this.getEntityType.toString}")
  }

  override def subtract(other: CellEntity): CellEntity = other match {
    case number: NumberEntity => new NumberEntity(-1 * number.getContent)
    case _ => throw new UnsupportedOperationException(s"Subtraction is not supported for ${this.getEntityType.toString} with ${other.getEntityType.toString}")
  }

  override def multiply(other: CellEntity): CellEntity =
    throw new UnsupportedOperationException(s"Multiplication is not supported for ${this.getEntityType.toString}")

  override def divide(other: CellEntity): CellEntity =
    throw new UnsupportedOperationException(s"Divide is not supported for ${this.getEntityType.toString}")

  override def equalsTo(other: CellEntity): Boolean = other match {
    case _: EmptyEntity => true
    case _ => false
  }

  override def compare(other: CellEntity): Int = other match {
    case _: EmptyEntity => 0
    case _ => throw new IllegalArgumentException(s"Invalid operation with ${this.getEntityType.toString} and ${other.getEntityType.toString}")
  }

  override def getContent: Any = {
    throw new UnsupportedOperationException(s"Get content is not supported for ${this.getEntityType.toString}")
  }

  override def updateContent(newContent: Any): Unit = {
    throw new UnsupportedOperationException(s"Update content is not supported for ${this.getEntityType.toString}")
  }
}