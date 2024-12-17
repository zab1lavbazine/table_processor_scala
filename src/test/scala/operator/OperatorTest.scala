

package operator

import models.operator.{Operator, OperatorError}
import org.scalatest.funsuite.AnyFunSuite

class OperatorTest extends AnyFunSuite {

  // Test the fromString method
  test("fromString should throw OperatorError for invalid operator string") {
    intercept[OperatorError] {
      Operator.fromString("invalid")
    }
  }

  // Test the applyOperator method
  test("applyOperator should return correct results for LessThan operator") {
    assert(Operator.applyOperator(Operator.fromString("<"), 5, 10))  // 5 < 10
    assert(!Operator.applyOperator(Operator.fromString("<"), 10, 5)) // 10 !< 5
  }

  test("applyOperator should return correct results for GreaterThan operator") {
    assert(Operator.applyOperator(Operator.fromString(">"), 10, 5))  // 10 > 5
    assert(!Operator.applyOperator(Operator.fromString(">"), 5, 10)) // 5 !> 10
  }

  test("applyOperator should return correct results for LessThanOrEqual operator") {
    assert(Operator.applyOperator(Operator.fromString("<="), 5, 5))  // 5 <= 5
    assert(Operator.applyOperator(Operator.fromString("<="), 4, 5))  // 4 <= 5
    assert(!Operator.applyOperator(Operator.fromString("<="), 6, 5)) // 6 !<= 5
  }

  test("applyOperator should return correct results for GreaterThanOrEqual operator") {
    assert(Operator.applyOperator(Operator.fromString(">="), 5, 5))  // 5 >= 5
    assert(Operator.applyOperator(Operator.fromString(">="), 6, 5))  // 6 >= 5
    assert(!Operator.applyOperator(Operator.fromString(">="), 4, 5)) // 4 !>= 5
  }

  test("applyOperator should return correct results for Equal operator") {
    assert(Operator.applyOperator(Operator.fromString("=="), 5, 5))  // 5 == 5
    assert(!Operator.applyOperator(Operator.fromString("=="), 5, 10)) // 5 !== 10
  }

  test("applyOperator should return correct results for NotEqual operator") {
    assert(Operator.applyOperator(Operator.fromString("!="), 5, 10))  // 5 != 10
    assert(!Operator.applyOperator(Operator.fromString("!="), 5, 5))   // 5 !!= 5
  }

  test("applyOperator should throw OperatorError for unsupported operators") {
    intercept[OperatorError] {
      Operator.applyOperator(null, 5, 5)  // Invalid operator
    }
  }
}
