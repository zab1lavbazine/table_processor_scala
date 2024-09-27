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

  def inInitializerEvaluator(): Unit = {
    _evaluator.setCallRetriver(_table.getCell)
  }

  def start(): Unit = {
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

  def printTableMarkdown(withHeader: Boolean = false): Unit = {
    val headers = if (withHeader) _table.getHeader else "" // Get the headers only if needed
    val rows = _table.getRows // Get the rows

    // Combine headers and rows into a Markdown table format
    val markdownTable = if (withHeader) s"$headers\n$rows" else rows

    // Print the Markdown formatted table
    println(markdownTable)
  }

  def removeCell(position: String): Unit = {
    validatePosition(position)
    val positionWithoutSpaces = position.replaceAll("\\s", "")
    _tableGraph.removeCell(positionWithoutSpaces)
    _table.removeCell(position)
  }

  private def validatePosition(str: String): Unit = {
    val positionPatter = "^[A-Z]+[0-9]+$".r
    if (!positionPatter.matches(str)) {
      throw new IllegalArgumentException(s"Invalid position format: ${str}. Expected format: Letters followed by digits (eg. A1 AB12)")
    }
  }

  def printGraph(): Unit = println(_tableGraph.toString)

  def printFilteredTable(column: String, operator: String = null, value: String = null, markdownFormat: Boolean = true, withHeader: Boolean = false, filterType: FilterType = WithOperator): Unit = {
    val filteredValues = filterTable(column, operator, value, filterType)
    // if markdown format is true, print the table in markdown format
    if (markdownFormat) {
      val header = if (withHeader) "| " + column + " |" else "" // get header from the column
      // get header from the column
      val rows = filteredValues.map(cell => s"| $cell |").mkString("\n")
      println(s"$header\n$rows")
    }
  }

  private def filterTable(column: String, operator: String, value: String, filterType: FilterType): ArrayBuffer[String] = {
    val columnIndex = evaluateColumn(column)
    filterType match {
      case WithOperator => _table.filterTable(columnIndex, operator, value)
      case IsEmpty => _table.filterIsEmpty(columnIndex, operator)
      case IsNotEmpty => _table.filterIsNotEmpty(columnIndex, operator)
    }
  }

  private def evaluateColumn(column: String): Int = {
    validateColumn(column)
    val columnNumber = column.charAt(0) - 'A'
    columnNumber
  }

  private def validateColumn(str: String): Unit = {
    val columnPattern = "^[A-Z]$".r
    if (!columnPattern.matches(str)) {
      throw new IllegalArgumentException(s"Invalid column format: ${str}. Expected format: Single letter (eg. A, B, C)")
    }
  }

  def printInRange(from: String, to: String, withHeader: Boolean = false, markDownFormat: Boolean = true): Unit = {
    validatePosition(from)
    validatePosition(to)
    val header = if (withHeader) _table.getHeaderForRange(from, to) else ""
    val rows = _table.getRowsForRange(from, to)

    val tableFormat = if (markDownFormat) s"$header\n$rows"
    println(tableFormat)
  }

  def printDebug(): Unit = {
    _table.printDebug()
    println(_tableGraph.toString)
  }

  def setCell(formula: String, position: String): Unit = {
    checkPositionNotInFormula(formula, position)
    validatePosition(position)
    val newCell = getNewEvaluatedCell(formula)
    val relations = _evaluator.getRelations
    if (addRelationsBetweenCells(relations, position)) {
      newCell.setFormula(formula)
      _table.setCell(cell = newCell, positionStr = position)
      println("NEW CELL VALUE id: " + newCell.getId + " IS: " + newCell.getContent + " and formula is: " + newCell.getFormula)
      evaluateChildren(newCell.getId)
    }
  }

  def getCell(str: String): Cell = {
    _table.getCell(str)
  }

  private def checkPositionNotInFormula(str: String, str1: String): Unit = {
    if (str.contains(str1)) {
      throw new IllegalArgumentException("Cannot set cell to formula that contains the cell itself")
    }
  }

  private def manageInputWithCommand(maybeTuple: Option[(CommandType, List[String])]): Unit = {
    maybeTuple match {
      case Some((commandType, args)) =>
        commandType match {
          case AddCellCommand => manageAddCellCommand(args)
          case CreateTable => manageCreateTable(args)
          case RemoveCell => manageRemoveCell(args)
          case PrintTable => managePrintTable(args)
          case FilterWithOperatorCommand => manageFilterWithOperatorCommand(args)
          case Import => manageImport(args)
          case FilterIsEmptyCommand => manageFilterIsEmpty(args)
          case FilterIsNotEmptyCommand => manageFilterIsNotEmpty((args))
          case Exit =>
            println("Exiting program")
            System.exit(0)
          case Help =>
            printHelp()
          case _ =>
            println("Invalid command")
        }
      case None =>
        println("Invalid command")
    }
  }

  private def manageAddCellCommand(args: List[String]): Unit = {
    if (args.length >= 2) {
      setCell(args(1), args(0))
    } else {
      throwErrorWithMessage("Invalid usage of command add cell")
    }
  }

  private def manageCreateTable(args: List[String]) = {
    if (args.length >= 2) {
      // logic for create table
    } else {
      throwErrorWithMessage("Invalid use of command create table")
    }
  }

  private def managePrintTable(args: List[String]): Unit = {
    if (args.length == 1) {
      printTable(args(0), withHeader = false)
    } else if (args.length == 2 && args(1) == "--with-header") {
      printTable(args(0), withHeader = true)
    } else {
      throwErrorWithMessage("Invalid usage of command print table")
    }
  }

  private def throwErrorWithMessage(errorStr: String): Unit = {
    throw new IllegalArgumentException(errorStr)
  }

  private def printTable(format: String, withHeader: Boolean): Unit = {
    format match {
      case "md" => printTableMarkdown(withHeader = withHeader)
      case "csv" => printTableCSV(withHeader = withHeader)
      case _ => println("Invalid format")
    }
  }

  private def printTableCSV(withHeader: Boolean = false): Unit = {
    // Implement CSV formatting and printing here
  }

  private def manageRemoveCell(args: List[String]): Unit = {
    // removeCell function
  }

  private def manageFilterWithOperatorCommand(args: List[String]): Unit = { // todo() does not work

  }

  private def manageImport(args: List[String]): Unit = {

  }

  private def manageFilterIsEmpty(args: List[String]): Unit = { // does not work todo()

  }

  private def manageFilterIsNotEmpty(args: List[String]): Unit = { // does not work properly ()

  }

  private def printHelp(): Unit = {
    println("Available commands:")
    println(Commands.getCommandDescription)
  }

  private def evaluateChildren(cellId: String): Unit = {
    val childrens = _tableGraph.getChildRelation(cellId).clone()
    println("GETTING CHILD FOR CELL: " + cellId)
    for (child <- childrens) {
      println("Evaluating child: " + child + " with formula: " + getCell(child).getFormula)
      val newCell = getNewEvaluatedCell(getCell(child).getFormula)
      newCell.setFormula(getCell(child).getFormula)
      _table.setCell(newCell, child)
      println("EVALUATE CELL VALUE id: " + newCell.getId + " IS: " + newCell.getContent + " and formula is: " + newCell.getFormula)
      evaluateChildren(child)
    }
  }

  private def getNewEvaluatedCell(formula: String): Cell = {
    val parseTree = _formulaParser.buildParseTree(formula)
    _evaluator.evaluate(parseTree)
  }

  private def addRelationsBetweenCells(cells: ArrayBuffer[String], child: String): Boolean = {

    // if cells empty, remove all parents
    if (cells.isEmpty) {
      _tableGraph.removeParentRelation(child)
      return true
    }

    // Keep track of successfully added relations for rollback if needed
    val addedRelations = ArrayBuffer[(String, String)]()

    try {
      for (parent <- cells) {
        if (!_tableGraph.addRelation(parent, child)) {
          // If adding a relation fails, throw an exception to trigger rollback
          throw new RuntimeException("Cycle detected")
        }
        addedRelations += ((parent, child))
      }
      // If no exceptions, all relations are added successfully
      true
    } catch {
      case _: RuntimeException =>
        // Rollback all added relations
        println("Rolling back all added relations due to cycle detection")
        false
    }
  }

  private def importTable(fileName: String, separator: String = ","): Unit = {
    // check for separator
    if (separator.length != 1) {
      throw new IllegalArgumentException("Separator must be a single character")
    }

    // Check if file exists
    val file = new java.io.File(fileName)
    if (!file.exists) {
      throw new IllegalArgumentException(s"File $fileName does not exist")
    }

    val fileContent = scala.io.Source.fromFile(fileName).getLines().toList

    // check if the file is empty
    if (fileContent.isEmpty) {
      throw new IllegalArgumentException("File is empty")
    }
    // get header
    val header = fileContent.head.split(separator).map(_.trim).toList
    val headerElemCount = header.length

    // get rows
    val rows = scala.collection.mutable.Map[Int, List[String]]()

    fileContent.tail.foreach { line =>
      val split = line.split(separator).map(_.trim)
      val rowNumber = split.head.toInt
      var values = split.tail.toList
      while (values.length < headerElemCount) {
        values = values :+ ""
      }
      rows(rowNumber) = values
    }

    // create a new table from the import
    createNewTableFromImport(header, rows)
  }

  private def createNewTableFromImport(header: List[String], rowsMap: scala.collection.mutable.Map[Int, List[String]]): Unit = {
    // create a new table with the header and rows
    _table.createTableWithHeaderAndRows(header.toArray, rowsMap)
  }


}

