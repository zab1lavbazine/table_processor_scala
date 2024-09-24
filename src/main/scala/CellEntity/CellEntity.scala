package CellEntity

abstract class CellEntity(private val entityType: CellEntityType) {
  def getContent: Any

  def updateContent(newContent: Any): Unit

  def toString: String

  def add(other: CellEntity): CellEntity

  def subtract(other: CellEntity): CellEntity

  def multiply(other: CellEntity): CellEntity

  def divide(other: CellEntity): CellEntity

  def compare(other: CellEntity): Int

  def equalsTo(other: CellEntity): Boolean

  protected def throwError(error: Exception, curr: CellEntity, other: CellEntity): Nothing = {
    throw new UnsupportedOperationException(s"${error.getMessage} for ${curr.getEntityType.toString} with ${other.getEntityType.toString}")
  }

  def getEntityType: CellEntityType = entityType

}
