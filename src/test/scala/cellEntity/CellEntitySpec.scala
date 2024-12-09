package cellEntity

import models.cellEntity.{EmptyEntity, NumberEntity, TextEntity}
import org.scalacheck.Prop.forAll
import org.scalacheck.{Prop, Properties}

class CellEntitySpec extends Properties("cellEntity") {


  // Test equality of two NumberEntity instances with the same content
  property("CellEntity should be equal") = forAll { _: Unit =>
    val cellEntity1 = new NumberEntity(10)
    val cellEntity2 = new NumberEntity(10)
    cellEntity1.equalsTo(cellEntity2)
  }

  // Test inequality of two NumberEntity instances with different content
  property("CellEntity should not be equal") = forAll { _: Unit =>
    val cellEntity1 = new NumberEntity(10)
    val cellEntity2 = new NumberEntity(20)
    !cellEntity1.equalsTo(cellEntity2)
  }


  // Test comparison between NumberEntity and TextEntity
  property("Compare Number and Text entities") = forAll { _: Unit =>
    val cellEntity1 = new NumberEntity(10)
    val cellEntity2 = new TextEntity("10")
    cellEntity1.compare(cellEntity2) == 0
  }


  property("Operations between number and text entities") = {
    val cellEntity1 = new NumberEntity(10)
    val cellEntity2 = new TextEntity("10")

    // Check the addition operation
    val addResult = cellEntity1.add(cellEntity2).equalsTo(new TextEntity("1010"))

    // Check for expected exceptions in divide, multiply, and subtract
    val divideError = try {
      cellEntity1.divide(cellEntity2)
      false // If no exception, test fails
    } catch {
      case _: java.lang.UnsupportedOperationException => true // Expected exception, test passes
    }

    val multiplyError = try {
      cellEntity1.multiply(cellEntity2)
      false
    } catch {
      case _: java.lang.UnsupportedOperationException => true
    }

    val subtractError = try {
      cellEntity1.subtract(cellEntity2)
      false
    } catch {
      case _: java.lang.UnsupportedOperationException => true
    }

    // Combine all tests using Prop.all
    Prop.all(addResult, divideError, multiplyError, subtractError)
  }

  property("Operations between empty and text entity") = {
    val cellEntity1 = new EmptyEntity
    val cellEntity2 = new TextEntity("10")

    // Check the addition operation
    val addResult = cellEntity1.add(cellEntity2).equalsTo(cellEntity2)

    // Check for expected exceptions in divide, multiply, and subtract
    val divideError = try {
      cellEntity1.divide(cellEntity2)
      false // If no exception, test fails
    } catch {
      case _: UnsupportedOperationException => true // Expected exception, test passes
    }

    val multiplyError = try {
      cellEntity1.multiply(cellEntity2)
      false
    } catch {
      case _: UnsupportedOperationException => true
    }

    val subtractError = try {
      cellEntity1.subtract(cellEntity2)
      false
    } catch {
      case _: UnsupportedOperationException => true
    }

    // Combine all tests using Prop.all
    Prop.all(addResult, divideError, multiplyError, subtractError)
  }

  property("Operations between empty and number entity") = {
    val cellEntity1 = new EmptyEntity
    val cellEntity2 = new NumberEntity(10)

    // Check the addition operation
    val addResult = cellEntity1.add(cellEntity2).equalsTo(cellEntity2)

    // Check for expected exceptions in divide, multiply, and subtract
    val divideError = try {
      cellEntity1.divide(cellEntity2)
      false // If no exception, test fails
    } catch {
      case _: UnsupportedOperationException => true // Expected exception, test passes
    }

    val multiplyError = try {
      cellEntity1.multiply(cellEntity2)
      false
    } catch {
      case _: UnsupportedOperationException => true
    }

    val subtractError = try {
      cellEntity1.subtract(cellEntity2)
      true
    } catch {
      case _: UnsupportedOperationException => false
    }

    // Combine all tests using Prop.all
    Prop.all(addResult, divideError, multiplyError, subtractError)
  }

  property("check toString method for number entities") = {
    val cellEntity1 = new NumberEntity(10)
    cellEntity1.toString == "10"
    val cellEntity2 = new NumberEntity(10.5)
    cellEntity2.toString == "10.5"
    val cellEntity3 = new TextEntity("toString method")
    cellEntity3.toString == "toString method"
  }


}
