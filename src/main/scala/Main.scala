import FormulaParser.PNode
import FormulaParser.{Evaluator, FormulaParser}
import Table.Table
import _root_.Table.TableGraph.{IsEmpty, IsNotEmpty}
import TableManager.TableManager


object Main extends App {
  val tableManager = new TableManager
   tableManager.start()
}