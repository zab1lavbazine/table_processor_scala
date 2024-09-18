import FormulaParser.PNode
import FormulaParser.{Evaluator, FormulaParser}
import Table.Table
import _root_.Table.TableGraph.{IsEmpty, IsNotEmpty}
import TableManager.TableManager


object Main {
  def main(args: Array[String]): Unit = {
    //    val formualParser = FormulaParser
    //    val root = formualParser.buildParseTree(" 2 + (-1 + 3) * AB23")
    //    root.printNode()

    //    val evaluator = Evaluator
    //    val result = evaluator.evaluate(root)
    //    println(result)


    val tableManager = new TableManager()
    tableManager.inInitializerEvaluator()
    //    tableManager.setCell("A1 + 10", "A2")
    //    tableManager.setCell("A2 + 12", "A1")
    //    tableManager.printTable()
    //    tableManager.removeCell("A1")
    //    tableManager.setCell("A1 + 10", "A2")
    //    val cell = tableManager.getCell("A2")
    //    println("PRINTING CELL: ")
    //    println(cell.debugForPrint)
    //    tableManager.printTable()
    //    tableManager.printGraph()

    // check for circular dependency
    //    tableManager.setCell("A1 + 10", "A2")
    //    tableManager.printTable()
    //    tableManager.setCell("\"hello\" + 12", "A1")
    //    tableManager.printGraph()
    //    tableManager.printTable()
    //    tableManager.setCell("\"hello i am under the water\"","A2")
    ////    tableManager.setCell("\"another edit of A1\"", "A1")
    //    tableManager.printGraph()
    //    tableManager.printTable()

    tableManager.setCell("A1 + 10", "A2")
    tableManager.setCell("A2 + 12", "B1")
    tableManager.setCell("\"hello\"", "A1")
    tableManager.setCell("\"hello i am under the water\"", "D4")
    //    tableManager.printTableMarkdown()

    //    tableManager.printFilteredTable("A", "<", "hel")

    //    tableManager.printFilteredTable("A", filterType = IsNotEmpty)

    tableManager.printInRange("C1", "C2", withHeader = true)

  }
}