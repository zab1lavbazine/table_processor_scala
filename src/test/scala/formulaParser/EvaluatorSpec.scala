package formulaParser

import models.cell.Cell
import models.table.Table
import org.scalacheck.Properties

class EvaluatorSpec extends Properties("Evaluator") {

  property("evaluate basic arithmetic expressions") = {
    val evaluator = Evaluator

    val rootNode1 = FormulaParser.buildParseTree("12 + 13")
    val cell1 = evaluator.evaluate(rootNode1)
    val result1 = cell1.toString == "25"

    val rootNode2 = FormulaParser.buildParseTree("15 * 3 - 5")
    val cell2 = evaluator.evaluate(rootNode2)
    val result2 = cell2.toString == "40"

    val rootNode3 = FormulaParser.buildParseTree("50 / 10")
    val cell3 = evaluator.evaluate(rootNode3)
    val result3 = cell3.toString == "5"

    result1 && result2 && result3
  }

  property("evaluate string concatenation") = {
    val evaluator = Evaluator
    val rootNode = FormulaParser.buildParseTree("\"hello\" + \" \" + \"world\"")
    val cell = evaluator.evaluate(rootNode)
    cell.toString == "hello world"
  }

  property("evaluate expressions with mixed data types") = {
    val evaluator = Evaluator
    val rootNode = FormulaParser.buildParseTree("12 + \"test\" + 3")
    val cell = evaluator.evaluate(rootNode)
    cell.toString == "12test3"
  }

  property("evaluate expressions with references to empty cells") = {
    val evaluator = Evaluator
    val table = new Table()
    evaluator.setCallRetriver(table.getCell)

    val rootNode = FormulaParser.buildParseTree("A1 + 10")
    try {
      evaluator.evaluate(rootNode)
      true
    } catch {
      case _: Exception => false
    }
  }

  property("evaluate expressions with invalid cell references") = {
    val evaluator = Evaluator
    val table = new Table()
    evaluator.setCallRetriver(table.getCell)

    val rootNode = FormulaParser.buildParseTree("D4 + 10")
    try {
      evaluator.evaluate(rootNode)
      false // Should throw an exception
    } catch {
      case _: IllegalArgumentException => true
    }
  }



  property("evaluate expressions with nested operations") = {
    val evaluator = Evaluator
    val rootNode = FormulaParser.buildParseTree("(10 + 5) * (2 + 3)")
    val cell = evaluator.evaluate(rootNode)
    cell.toString == "75"
  }


  property("evaluate with mixed valid and invalid references") = {
    val evaluator = Evaluator
    val table = new Table()
    evaluator.setCallRetriver(table.getCell)

    val rootNode = FormulaParser.buildParseTree("A1 + D4 + 10")
    try {
      evaluator.evaluate(rootNode)
      false // Should throw an exception
    } catch {
      case _: IllegalArgumentException => true
    }
  }

  property("evaluate complex expressions with precedence") = {
    val evaluator = Evaluator
    val rootNode = FormulaParser.buildParseTree("2 + 3 * 4 - 5 / 5")
    val cell = evaluator.evaluate(rootNode)
    cell.toString == "13"
  }
}
