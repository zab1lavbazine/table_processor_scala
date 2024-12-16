package mock

import models.cell.Cell
import models.cellEntity.{EmptyEntity, NumberEntity, TextEntity}


// Mock implementation of Cell
object MockCell {
  def apply(content: Any): Cell = {
    content match {
      case num: Double => Cell(content = MockNumberEntity(num)) // Use MockNumberEntity for numbers
      case str: String => Cell(content = MockTextEntity(str))   // Use MockTextEntity for strings
      case null        => Cell(content = MockEmptyEntity())     // Use MockEmptyEntity for null
      case _           => throw new IllegalArgumentException("Unsupported content type for MockCell")
    }
  }
}

class MockNumberEntity(value: Double) extends NumberEntity(value)

object MockNumberEntity {
  def apply(value: Double): MockNumberEntity = new MockNumberEntity(value)
}

class MockEmptyEntity extends EmptyEntity {
  override def toString: String = ""
}

object MockEmptyEntity {
  def apply(): MockEmptyEntity = new MockEmptyEntity
}

class MockTextEntity(value: String) extends TextEntity(value)
object MockTextEntity {
  def apply(value: String): MockTextEntity = new MockTextEntity(value)
}