package filters

import models.cell.Cell
import models.cellEntity.NumberEntity

import scala.collection.mutable.ArrayBuffer

case class ValueFilter[T](columnIndex: Int, operator: String, value: T)(implicit ev: T => Double) extends Filter {

  // Helper method to apply the given operator
  private def applyOperator(cellValue: Double, targetValue: Double): Boolean = {
    operator match {
      case "<"  => cellValue < targetValue
      case ">"  => cellValue > targetValue
      case "<=" => cellValue <= targetValue
      case ">=" => cellValue >= targetValue
      case "==" => cellValue == targetValue
      case "!=" => cellValue != targetValue
      case _    => throw new FilterError(s"Unsupported filtering operator: $operator")
    }
  }

  override def matches(row: ArrayBuffer[Cell]): Boolean = {
    if (columnIndex >= row.length) {
      throw new FilterError(s"The given column index $columnIndex is out of bounds for the row.")
    }

    val cell = row(columnIndex)

    cell.content match {
      case NumberEntity(numericValue) =>
        applyOperator(numericValue, ev(value)) // Use implicit conversion to compare
      case _ =>
        false // If the cell does not contain a numeric value, return false
    }
  }
}

// Define a custom exception for filter errors
class FilterError(message: String) extends Exception(message)
