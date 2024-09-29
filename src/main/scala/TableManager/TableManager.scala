package TableManager

import Cell.Cell
import FormulaParser.{Evaluator, FormulaParser}
import Table.Table
import _root_.Table.TableGraph.{FilterType, IsEmpty, IsNotEmpty, TableGraph, WithOperator}

import scala.collection.mutable.ArrayBuffer

class TableManager {

  private val _formulaParser = FormulaParser
  private val _evaluator = Evaluator
  private val _tableGraph = new TableGraph
  private val _inputManager = new InputManager
  private var _table: Table = new Table


  def start(): Unit = {
    // init the evaluator with the table getCell method
    _evaluator.setCallRetriver(_table.getCell)
    // i need to run all the time until stop command
    while (true) {
      var input: Option[(CommandType, List[String])] = null
      try {
        input = _inputManager.readInput()
        manageInputWithCommand(input)
      } catch {
        case e: Exception => println(s"Error: ${e.getMessage}")
      }
    }
  }

  private def manageInputWithCommand(input: Option[(CommandType, List[String])]): Unit = {
    input match {
      case Some((commandType, args)) => {
        commandHandlers.get(commandType) match {
          case Some(handler) => handler(args)
          case None => throw new Exception("Invalid command type: " + commandType)
        }
      }
      case None => throw new Exception("Invalid command type: " + input)
    } 
  }


 private val commandHandlers: Map[CommandType, List[String] => Unit] = Map(
  CreateTable -> createTable,
  RemoveCell -> removeCell,
  PrintTable -> (_ => printTable()), // Assuming printTable takes no arguments
  AddCellCommand -> addCell,
  FilterWithOperatorCommand -> filterWithOperator,
  FilterIsEmptyCommand -> filterIsEmpty,
  FilterIsNotEmptyCommand -> filterIsNotEmpty,
  Exit -> (_ => exit()), // Assuming exit takes no arguments
  Help -> (_ => help()) // Assuming help takes no arguments
)


private def createTable(args: List[String]): Unit = {
  if (args.length != 2) {
    throw new IllegalArgumentException("Invalid number of arguments for CreateTable command")
  }
  val rows = args(0).toInt
  val cols = args(1).toInt
  _table = new Table(rows, cols)
}


private def removeCell(args: List[String]): Unit = {
  if (args.length != 1) {
    throw new IllegalArgumentException("Invalid number of arguments for RemoveCell command")
  }
  val position = args(0)
  // remove from table
  _table.removeCell(position)
  // remove from graph
  _tableGraph.removeCell(position)
}




private def addCell(args: List[String]): Unit = {
  if (args.length != 3) {
    throw new IllegalArgumentException("Invalid number of arguments for AddCell command")
  }


  val position = args(0)
  val formula = args(1)

  // build parse tree and evaluate the formula
  val formulaTree = _formulaParser.parse(formula)
  val newCell = _evaluator.evaluate(formulaTree)
  val relations = _evaluator.getRelations
  // if (addRelationBetweenCells())

}

}

