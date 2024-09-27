import FormulaParser.PNode
import FormulaParser.{Evaluator, FormulaParser}
import Table.Table
import _root_.Table.TableGraph.{IsEmpty, IsNotEmpty}
import TableManager.TableManager


object Main extends App {
  val tableManager = new TableManager
  tableManager.inInitializerEvaluator()
  //  tableManager.start()

  tableManager.setCell("10 + 12", "A1")
  tableManager.setCell("A1 * 10", "A2")
  tableManager.setCell("A2 / 10", "A3")
  tableManager.setCell("A3 + 10", "A4")
  tableManager.printDebug()
  tableManager.printTableMarkdown()

  //  try {
  //    tableManager.setCell("A2", "A1")
  //  } catch {
  //    case e: Exception => println(e.getMessage)
  //  }
  //  tableManager.printDebug()
  //
  //  //  tableManager.setCell("\"HELLOWORLD\"", "A2")
  //  tableManager.setCell("\"HEHEHEHE\"", "A1")
  //
  //  tableManager.printDebug()
  //  tableManager.printTableMarkdown()
  //
  //  println(tableManager.getCell("A1").debugForPrint)
  //  println(tableManager.getCell("A2").debugForPrint)
}