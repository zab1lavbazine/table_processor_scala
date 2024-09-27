package TableManager

import org.scalacheck.Prop.{forAll, propBoolean}
import org.scalacheck.Properties

case object TableManagerSpec extends Properties("TableManager") {

  property("Add cells with cycle") = {
    // Use specific values for formula1 and formula2
    val formula1 = "A1"
    val formula2 = "A2"

    val tableManager = new TableManager()
    tableManager.inInitializerEvaluator()
    tableManager.setCell(formula = formula1, position = formula2)

    // Expecting that setting a cell that creates a cycle will throw an exception
    try {
      tableManager.setCell(formula = formula2, position = formula1)
      // If no exception is thrown, the test should fail
      false :| "Expected cycle exception not thrown"
    } catch {
      case e: Exception =>
        e.getMessage == "Cycle detected" // This will return true
    }

    try {
      tableManager.setCell(formula = "\"HELLO\"", position = formula1)
      // If no exception is thrown, the test should fail
      true :| "Expected cycle exception not thrown"
    } catch {
      case e: Exception => {
        println(e.getMessage)
        false
      }
    }

    tableManager.getCell(formula1).getFormula == "\"HELLO\""
    tableManager.getCell(formula1).getId == formula1
    tableManager.getCell(formula2).getFormula == formula2
    tableManager.getCell(formula2).getFormula == formula1
  }
}
