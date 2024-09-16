package TableManager

import Cell.Cell
import FormulaParser.{Evaluator, FormulaParser}
import Table.Table
import _root_.Table.TableGraph.TableGraph

import scala.collection.mutable.ArrayBuffer

class TableManager {

  private var _table : Table = new Table
  private val _formulaParser = FormulaParser
  private val _evaluator = Evaluator
  private val _tableGraph = new TableGraph


  def inInitializerEvaluator(): Unit = {
    _evaluator.setCallRetriver(_table.getCell)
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


  private def evaluateChildrens(cell: Cell): Unit = {
    val children = _tableGraph.getChildRelation(cell.getId).clone()
    for (child <- children) {
      setCell(_table.getCell(child).getFormula(), child)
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

  private def validatePosition(str: String): Unit = {
    val positionPatter = "^[A-Z]+[0-9]+$".r
    if (!positionPatter.matches(str)){
      throw new IllegalArgumentException(s"Invalid position format: ${str}. Expected format: Letters followed by digits (eg. A1 AB12)")
    }
  }

  private def addRelationsBetweenCells(cells: ArrayBuffer[String], child: String): Boolean = {
    println(s"Adding relations between cells: ${cells.mkString(", ")} and $child")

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

  def printGraph() = println(_tableGraph.toString)

  def printTable(): Unit= {
    // make string with ---
    val line = "-" * _table.getColumnCount * 5
    println(line)
    println(_table.toString)
    println(line)
  }

}
