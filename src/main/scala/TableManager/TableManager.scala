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
        case e: Exception => println(e.getMessage)
      }
    }
  }

  def setCell(formula: String, position: String): Unit = {
    validatePosition(position)
    val parseTree = _formulaParser.buildParseTree(formula)
    val newCell = _evaluator.evaluate(parseTree)
    newCell.setFormula(formula)
    val relations = _evaluator.getRelations
    if (addRelationsBetweenCells(relations, position)) {
      _table.setCell(newCell, position)
      evaluateChildrens(newCell)
    }
  }

  def getCell(str: String): Cell = {
    _table.getCell(str)
  }

  def removeCell(position: String): Unit = {
    validatePosition(position)
    val positionWithoutSpaces = position.replaceAll("\\s", "")
    _tableGraph.removeCell(positionWithoutSpaces)
    _table.removeCell(position)
  }

  def printGraph(): Unit = println(_tableGraph.toString)

  def printTableMarkdown(withHeader: Boolean = false): Unit = {
    val headers = if (withHeader) _table.getHeader else "" // Get the headers only if needed
    val rows = _table.getRows // Get the rows

    // Combine headers and rows into a Markdown table format
    val markdownTable = if (withHeader) s"$headers\n$rows" else rows

    // Print the Markdown formatted table
    println(markdownTable)
  }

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

  def printInRange(from: String, to: String, withHeader: Boolean = false, markDownFormat: Boolean = true): Unit = {
    validatePosition(from)
    validatePosition(to)
    val header = if (withHeader) _table.getHeaderForRange(from, to) else ""
    val rows = _table.getRowsForRange(from, to)

    val tableFormat = if (markDownFormat) s"$header\n$rows"
    println(tableFormat)
  }

  private def validatePosition(str: String): Unit = {
    val positionPatter = "^[A-Z]+[0-9]+$".r
    if (!positionPatter.matches(str)) {
      throw new IllegalArgumentException(s"Invalid position format: ${str}. Expected format: Letters followed by digits (eg. A1 AB12)")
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


  private def manageInputWithCommand(maybeTuple: Option[(CommandType, List[String])]): Unit = {
    maybeTuple match {
      case Some((commandType, args)) =>
        commandType match {
          case AddCellCommand => if (args.length >= 2) setCell(args(1), args(0)) else println("Invalid parameters for add cell command")
          case CreateTable =>
            if (args.length == 2) {
              try {
                // args(0) is number of rows, args(1) is number of columns
                _table = new Table(args(0).toInt, args(1).toInt)
              } catch {
                case e: NumberFormatException => println("Invalid numbers for table dimensions")
              }
            } else {
              println("Invalid parameters for create table command")
            }

          case RemoveCell =>
            if (args.length == 1) {
              removeCell(args(0))
            } else {
              println("Invalid parameters for remove cell command")
            }
          case PrintTable =>
            val format = args.find(arg => arg == "md" || arg == "csv").getOrElse("md") // Default to "md"
            val withHeader = args.contains("--header") // header not working todo()
            println(s"Printing arguments $args")
            printTable(format, withHeader)

          case FilterWithOperatorCommand => // does not work todo()
            if (args.length == 3) {
              println(s"Filtering column: ${args(0)}, operator: /${args(1)}/, value: /${args(2)}/")
              printFilteredTable(args(0), args(1), args(2), filterType = WithOperator)
            } else {
              println(s"Invalid parameters for filter command. Received: ${args.mkString(", ")}")
            }

          case Import =>
            args match {
              case fileName :: Nil => // Expecting just the file name as the only argument
                importTable(fileName.trim) // Trim the file name
              case _ =>
                println("Invalid parameters for import command")
            }

          case FilterIsEmptyCommand => // does not work todo()
            if (args.length == 1) {
              printFilteredTable(args(0), filterType = IsEmpty)
            } else {
              println("Invalid parameters for filter is empty command")
            }

          case FilterIsNotEmptyCommand => // does not work todo()
            if (args.length == 1) {
              printFilteredTable(args(0), filterType = IsNotEmpty)
            } else {
              println("Invalid parameters for filter is not empty command")
            }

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


  private def printHelp(): Unit = {
    println("Available commands:")
    println(Commands.getCommandDescription)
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


  private def evaluateChildrens(cell: Cell): Unit = {
    val children = _tableGraph.getChildRelation(cell.getId).clone()
    for (child <- children) {
      setCell(_table.getCell(child).getFormula(), child)
    }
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
        for ((parent, child) <- addedRelations) {
          _tableGraph.removeRelation(parent, child)
        }
        false
    }
  }


}
