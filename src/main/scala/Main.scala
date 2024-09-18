import FormulaParser.PNode
import FormulaParser.{Evaluator, FormulaParser}
import Table.Table
import _root_.Table.TableGraph.{IsEmpty, IsNotEmpty}
import TableManager.TableManager


object Main {
  def main(args: Array[String]): Unit = {
    val tableManager = new TableManager
    tableManager.start()
  }
}