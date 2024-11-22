package FormulaParser

import Cell.Cell
import CellEntity.NumberEntity
import Table.Table
import _root_.Table.TableGraph.TableGraph
import org.scalacheck.Properties

case object EvaluatorSpec extends Properties("Evaluator") {

  property("evaluate") = {
    val evaluator = Evaluator
    val rootNode = FormulaParser.buildParseTree("12 + 13")
    val cell = evaluator.evaluate(rootNode)
    cell.toString == "25.0"
    val rootNode2 = FormulaParser.buildParseTree("\"hello\" + \" \" + \"world\"")
    val cell2 = evaluator.evaluate(rootNode2)
    cell2.toString == "hello world"
    val rootNode3 = FormulaParser.buildParseTree("12 + 15 * 3")
    val cell3 = evaluator.evaluate(rootNode3)
    cell3.toString == "57.0"
    val rootNode4 = FormulaParser.buildParseTree("12 + \"hello\" + 23 * 3")
    val cell4 = evaluator.evaluate(rootNode4)
    cell4.toString == "12hello69"
  }


  // property("evaluate with cell from table") = {
  //   val evaluator = Evaluator
  //   val rootNode = FormulaParser.buildParseTree("A1 + 10")
  //   val table = new Table()
  //   table.setCell(new Cell(new NumberEntity(10)), "A1") // insert 10 in A1
  //   evaluator.setCallRetriver(table.getCell)

  //   //insert value in the table

  //   // evaluate the formula with getting cell A1 from table
  //   val cell = evaluator.evaluate(rootNode)
  //   cell.toString == "20"
  // }

  property("evaluate with empty cell from table") = {
    val evaluator = Evaluator
    val rootNode = FormulaParser.buildParseTree("A1 + 10")
    val table = new Table()
    evaluator.setCallRetriver(table.getCell)

    try {
      val cell = evaluator.evaluate(rootNode)
      true
    } catch {
      case _: Exception => false
    }
  }


  property("evaluate with invalid cell from table") = {
    val evaluator = Evaluator
    // D4 does not exist
    val rootNode = FormulaParser.buildParseTree("D4 + \"hello\"")
    val table = new Table()
    evaluator.setCallRetriver(table.getCell)

    try {
      val cell = evaluator.evaluate(rootNode)
      false
    } catch {
      case _ : java.lang.IllegalArgumentException  => true
    }
  }

}
