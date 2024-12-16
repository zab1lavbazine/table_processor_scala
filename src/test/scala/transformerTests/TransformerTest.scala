package transformerTests

import models.cell.Cell
import models.cellEntity.{EmptyEntity, NumberEntity, TextEntity}
import models.table.Table
import org.scalatest.funsuite.AnyFunSuite
import transformer.DefaultTableTransformer

class TransformerTest extends AnyFunSuite {

  val transformer = new DefaultTableTransformer()

  // Positive Tests

  test("execute should transform a valid input table into a Table object") {
    val input = List(
      List("10", "Hello", "3.5"),
      List("20", "World", "4.0"),
      List("", "Test", "")
    )

    val table = transformer.execute(input)
    val rawTable = table.getTable

    assert(table.getRowCount == 3)
    assert(table.getColumnCount == 3)

    // Check first row
    assert(rawTable(0)(0).content.isInstanceOf[NumberEntity])
    assert(rawTable(0)(0).content.getContent == 10.0)

    assert(rawTable(0)(1).content.isInstanceOf[TextEntity])
    assert(rawTable(0)(1).content.getContent == "Hello")

    assert(rawTable(0)(2).content.isInstanceOf[NumberEntity])
    assert(rawTable(0)(2).content.getContent == 3.5)

    // Check second row
    assert(rawTable(1)(0).content.isInstanceOf[NumberEntity])
    assert(rawTable(1)(0).content.getContent == 20.0)

    assert(rawTable(1)(1).content.isInstanceOf[TextEntity])
    assert(rawTable(1)(1).content.getContent == "World")

    assert(rawTable(1)(2).content.isInstanceOf[NumberEntity])
    assert(rawTable(1)(2).content.getContent == 4.0)

    // Check third row (empty cells)
    assert(rawTable(2)(0).content.isInstanceOf[EmptyEntity])
    assert(rawTable(2)(1).content.isInstanceOf[TextEntity])
    assert(rawTable(2)(1).content.getContent == "Test")
    assert(rawTable(2)(2).content.isInstanceOf[EmptyEntity])
  }

  test("execute should correctly assign cell IDs in Excel-style format") {
    val input = List(
      List("10", "Hello"),
      List("20", "World")
    )

    val table = transformer.execute(input)
    val rawTable = table.getTable

    assert(rawTable(0)(0).id.contains("A1"))
    assert(rawTable(0)(1).id.contains("B1"))
    assert(rawTable(1)(0).id.contains("A2"))
    assert(rawTable(1)(1).id.contains("B2"))
  }

  test("execute should handle an empty input table") {
    val input = List.empty[List[String]]

    val table = transformer.execute(input)

    assert(table.getRowCount == 0)
    assert(table.getColumnCount == 0)
  }

  // Edge Cases

  test("execute should handle input with all empty strings") {
    val input = List(
      List("", "", ""),
      List("", "", "")
    )

    val table = transformer.execute(input)
    val rawTable = table.getTable

    assert(table.getRowCount == 2)
    assert(table.getColumnCount == 3)

    rawTable.flatten.foreach(cell => assert(cell.content.isInstanceOf[EmptyEntity]))
  }

  test("execute should correctly parse a mix of numbers, text, and empty cells") {
    val input = List(
      List("123", "SomeText", ""),
      List("", "45.67", "AnotherText")
    )

    val table = transformer.execute(input)
    val rawTable = table.getTable

    // Row 1
    assert(rawTable(0)(0).content.isInstanceOf[NumberEntity])
    assert(rawTable(0)(0).content.getContent == 123.0)

    assert(rawTable(0)(1).content.isInstanceOf[TextEntity])
    assert(rawTable(0)(1).content.getContent == "SomeText")

    assert(rawTable(0)(2).content.isInstanceOf[EmptyEntity])

    // Row 2
    assert(rawTable(1)(0).content.isInstanceOf[EmptyEntity])

    assert(rawTable(1)(1).content.isInstanceOf[NumberEntity])
    assert(rawTable(1)(1).content.getContent == 45.67)

    assert(rawTable(1)(2).content.isInstanceOf[TextEntity])
    assert(rawTable(1)(2).content.getContent == "AnotherText")
  }

  // Negative Tests

  test("execute should throw an exception for malformed input") {
    val input = null
    val exception = intercept[IllegalArgumentException] {
      transformer.execute(input)
    }
    assert(exception.getMessage.contains("Table cannot be null"))
  }
}
