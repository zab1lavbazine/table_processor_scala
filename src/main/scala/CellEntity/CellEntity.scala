package CellEntity

abstract class CellEntity(private val entityType: CellEntityType) {
  def getEntityType: CellEntityType = entityType


  def getContent: Any

  def updateContent(newContent: Any): Unit

  def toString: String

  def add(other: CellEntity): CellEntity

  def subtract(other: CellEntity): CellEntity

  def multiply(other: CellEntity): CellEntity

  def divide(other: CellEntity): CellEntity


  def compare(other: CellEntity): Int

  def equalsTo(other: CellEntity): Boolean

}
