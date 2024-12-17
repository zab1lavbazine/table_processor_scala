package models.operator

object Operator extends Enumeration {
  type Operator = Value

  private val LessThan: Operator = Value("<")
  private val GreaterThan: Operator = Value(">")
  private val LessThanOrEqual: Operator = Value("<=")
  private val GreaterThanOrEqual: Operator = Value(">=")
  private val Equal: Operator = Value("==")
  private val NotEqual: Operator = Value("!=")

  def fromString(op: String): Operator = {
    values.find(_.toString == op).getOrElse(
      throw new OperatorError(s"Unsupported filtering operator: $op")
    )
  }

  def applyOperator(operator: Operator, cellValue: Double, targetValue: Double): Boolean = {
    operator match {
      case LessThan         => cellValue < targetValue
      case GreaterThan      => cellValue > targetValue
      case LessThanOrEqual  => cellValue <= targetValue
      case GreaterThanOrEqual => cellValue >= targetValue
      case Equal            => cellValue == targetValue
      case NotEqual         => cellValue != targetValue
      case _                => throw new OperatorError(s"Unsupported filtering operator: $operator")
    }
  }
}


case class OperatorError(message: String) extends Exception(message)