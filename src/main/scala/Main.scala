import FormulaParser.PNode
import FormulaParser.{FormulaParser, Evaluator}
import Table.Table


object Main {
  def main (args: Array[String]): Unit = {
    val formualParser = FormulaParser
    val root = formualParser.buildParseTree(" 2 * 1 + 2 + \"hello\"")
    root.printNode()

    val evaluator = Evaluator
    val result = evaluator.evaluate(root)
    println(result)

  }
}