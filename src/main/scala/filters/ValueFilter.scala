package filters

import models.cell.Cell
import models.cellEntity.NumberEntity
import models.operator.Operator

import scala.collection.mutable.ArrayBuffer

case class ValueFilter[T](columnIndex: Int, operator: Operator.Operator, value: T)(implicit ev: T => Double) extends Filter {

  override def matches(row: Array[Cell]): Boolean = {
    if (columnIndex >= row.length) {
      throw new FilterError(s"The given column index $columnIndex is out of bounds for the row.")
    }

    val cell = row(columnIndex)

    cell.content match {
      case NumberEntity(numericValue) =>
        Operator.applyOperator(operator, numericValue, ev(value)) // Use the Operator's method
      case _ =>
        false // If the cell does not contain a numeric value, return false
    }
  }
}


// Define a custom exception for filter errors
class FilterError(message: String) extends Exception(message)
