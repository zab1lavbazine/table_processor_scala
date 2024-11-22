package TableManager

import Cell.Cell
import FormulaParser.{Evaluator, FormulaParser}
import Table.Table
import _root_.Table.Position.PositionCounter
import _root_.Table.TableGraph.{FilterType, IsEmpty, IsNotEmpty, TableGraph, WithOperator}

import scala.collection.mutable.ArrayBuffer

class TableManager {

  private val _formulaParser = FormulaParser
  private val _evaluator = Evaluator
  private val _tableGraph = new TableGraph
  private val _inputManager = new InputManager
  private val _printManager = PrintManager
  private val _positionCounter = PositionCounter

  private val commandHandlers: Map[CommandType, List[String] => Unit] = Map(
    CreateTable -> createTable,
    RemoveCell -> removeCell,
    PrintTable -> printTable,
    AddCellCommand -> addCell,
    FilterWithOperatorCommand -> filterWithOperatorPrint,
    FilterIsEmptyCommand -> filterIsEmptyPrint,
    FilterIsNotEmptyCommand -> filterIsNotEmptyPrint,
    Exit -> (_ => exit()), // Assuming exit takes no arguments
    Help -> (_ => help()), // Assuming help takes no arguments
    Import -> importFromFile,
    Export -> exportFromFile
  )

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
        case e: Exception => println(s"Error: ${e.getMessage}, cause -> ${e.getCause}")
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

  private def printTable(args: List[String]): Unit = {
    val tableString = _printManager.printTable(_table.getTable, args)
    println(tableString)
  }

  private def filterWithOperatorPrint(args: List[String]): Unit = {
    val tableString = _printManager.filterTable(_table.getTable, WithOperator, args)
    println(tableString)
  }

  private def filterIsEmptyPrint(args: List[String]): Unit = {
    val tableString = _printManager.filterTable(_table.getTable, IsEmpty, args)
    println(tableString)
  }

  private def filterIsNotEmptyPrint(args: List[String]): Unit = {
    val tableString = _printManager.filterTable(_table.getTable, IsNotEmpty, args)
    println(tableString)
  }

  private def exit(): Unit = {
    System.exit(0)
  }

  private def importFromFile(args: List[String]): Unit = {
    if (args.length < 1) {
      throw new IllegalArgumentException("Invalid number of arguments for Import command")
    }
    val filename = args.head
    val separator = if (args.contains(SeparatorFlag.name)) {
      Some(args(args.indexOf(SeparatorFlag.name) + 1))
    } else {
      None
    }

    checkFile(filename)

    //open file
    val source = scala.io.Source.fromFile(filename)
    val lines = source.getLines().toArray
    source.close()

    // operate with filedata
    val (header, rows) = extractHeaderAndRows(lines, separator)

    _table.createTableWithHeaderAndRows(header, rows)
  }

  private def extractHeaderAndRows(strings: Array[String], maybeString: Option[String]): (Array[String], scala.collection.mutable.Map[Int, List[String]]) = {
    val separator = maybeString.getOrElse(",")
    // check if file has header
  val header = {
    val firstRow = strings.head.split(separator)
    if (firstRow.forall(_.matches("[A-Z]+"))) firstRow // Assume it's a header if all values are alphabetic (e.g., A, B, C)
    else (1 to firstRow.length).map(i => ('A' + (i - 1)).toChar.toString).toArray
  }

  // getting the rows from the file
    val rows = scala.collection.mutable.Map[Int, List[String]]()
    for (i <- 1 until strings.length) {
      val row = strings(i).split(separator).toList
      val rowNumber = row.head.toInt
      val rowData = row.tail

      val fullRowData = if (rowData.length < header.length) {
        rowData ++ Array.fill(header.length - rowData.length)("")
      } else {
        rowData
      }

      rows += (rowNumber -> fullRowData)
    }
    (header, rows)
  }

  private def checkFile(str: String): Unit = {
    val file = new java.io.File(str)
    if (!file.exists) {
      throw new IllegalArgumentException("File does not exist")
    }
  }

  private def exportFromFile(args: List[String]): Unit = {
    if (args.length < 1) {
      throw new IllegalArgumentException("Invalid number of arguments for Export command")
    }
    val filename = args.head

    val exportString = _printManager.exportTable(_table.getTable, args)

    val file = new java.io.PrintWriter(filename)
    file.write(exportString)
    file.close()
  }

  private def help(): Unit = {
    val commandDescription = Commands.getCommandDescription
    println(commandDescription)
  }


  private def createTable(args: List[String]): Unit = {
    if (args.length != 2) {
      throw new IllegalArgumentException("Invalid number of arguments for CreateTable command")
    }
    val rows = args.head.toInt
    val cols = args(1).toInt
    _table = new Table(rows, cols)
  }


  private def removeCell(args: List[String]): Unit = {
    if (args.length != 1) {
      throw new IllegalArgumentException("Invalid number of arguments for RemoveCell command")
    }
    val position = args.head
    // remove from table
    _table.removeCell(position)
    // remove from graph
    _tableGraph.removeCell(position)
  }


  private def addCell(args: List[String]): Unit = {
    if (args.length != 2) {
      throw new IllegalArgumentException("Invalid number of arguments for AddCell command")
    }

    val position = args.head
    val formula = args(1)
    // check if table can get that cell position => throw error if position invalid
    _positionCounter.validatePosition(position)

    // build parse tree and evaluate the formula
    val (newCell, relations) = getNewCellFromEvaluatorAndRelations(formula)
    if (addRelationsToGraph(position, relations)) {
      manageNewCell(newCell, position, formula)
    } else {
      throw new IllegalArgumentException("Invalid formula")
    }
  }

  private def manageNewCell(newCell: Cell, position: String, formula: String): Unit = {
    newCell.setFormula(formula)
    _table.setCell(newCell, position)
    reEvaluateChildren(position)
  }

  private def reEvaluateChildren(cellId: String): Unit = {
    val children = _tableGraph.getChildRelation(cellId)
    for (child <- children) {
      val formula = _table.getCell(child).getFormula
      val (newCell, relations) = getNewCellFromEvaluatorAndRelations(formula)
      if (addRelationsToGraph(child, relations)) {
        manageNewCell(newCell, child, formula)
      } else {
        throw new IllegalArgumentException("Invalid formula")
      }
    }
  }

  private def addRelationsToGraph(newCellID: String, parentIds: ArrayBuffer[String]): Boolean = {
    for (parentId <- parentIds) {
      if (!_tableGraph.addRelation(parentId, newCellID))
        return false
    }
    true
  }

  private def getNewCellFromEvaluatorAndRelations(formula: String): (Cell, ArrayBuffer[String]) = {
    val formulaTree = _formulaParser.buildParseTree(formula)
    val newCell = _evaluator.evaluate(formulaTree)
    val relations = _evaluator.getRelations
    (newCell, relations)
  }

}

