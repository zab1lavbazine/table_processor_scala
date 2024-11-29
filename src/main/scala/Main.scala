import formulaParser.PNode
import formulaParser.{Evaluator, FormulaParser}
import table.Table
import _root_.table.tableGraph.{IsEmpty, IsNotEmpty}
import tableManager.TableManager


object Main extends App {
  val tableManager = new TableManager
   tableManager.start()
}