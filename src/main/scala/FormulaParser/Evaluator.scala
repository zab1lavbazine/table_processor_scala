package FormulaParser

import Cell.Cell
import CellEntity.{CellEntity, NumberEntity, TextEntity}

import scala.collection.mutable.ArrayBuffer



object Evaluator {

  private var callRetriver : Option[(String) => Cell] = None

  private val _relations = ArrayBuffer[String]()


  def getRelations: ArrayBuffer[String] = {
    val rel = _relations.clone()
    _relations.clear()
    rel
  }


  def setCallRetriver(retriver : (String) => Cell) : Unit = {
    callRetriver = Some(retriver)
  }
  
  def evaluate(node: PNode): Cell = {
    // clear relations before new evaluation
    if (node == null) return new Cell

    // Evaluate leaf nodes directly
    if (node._left_node == null && node._right_node == null) {
      return evaluateLeafNode(node)
    }

    // Evaluate left and right nodes
    val left = evaluate(node._left_node)
    val right = evaluate(node._right_node)

    // Evaluate the operation
    evaluateOperation(node.value, left, right)
  }

  private def evaluateLeafNode(node: PNode): Cell = {
    if (node.value == null) {
      throw new IllegalArgumentException("Null value encountered in leaf node.")
    } 

    // Check if it's a number
    if (checkIfNumber(node.value)) {
      return new Cell(new NumberEntity(node.value.toDouble))
    }

    // check if cell
    if (checkIfCell(node.value)){
      return getCellFromTable(node)
    }

    // Check if it's text
    if (isText(node.value)) {
      return new Cell(new TextEntity(node.value.stripPrefix("\"").stripSuffix("\"")))
    }

    // If it's neither a number nor text, throw an exception
    throw new IllegalArgumentException(s"Invalid token encountered: $node.value")
  }

  private def isText(value: String): Boolean = {
    value.startsWith("\"") && value.endsWith("\"")
  }

  private def getCellFromTable(node: PNode): Cell = {
    val cellFromTable = callRetriver.get(node.value)
    _relations += node.value
    cellFromTable
  }

  private def checkIfCell(str: String): Boolean = {
    // Define a regular expression for cell references
    val cellPattern = """^[A-Z]+[0-9]+$""".r

    // Check if the string matches the pattern
    cellPattern.matches(str)
  }


  private def checkIfNumber(value: String): Boolean = {
    value.forall(c => c.isDigit || c == '.')
  }


  private def evaluateOperation(operation: String, left: Cell, right: Cell): Cell = {
    (operation) match {
      case "+" => left + right
      case "-" => left - right
      case "*" => left * right
      case "/" => left / right
      case _ => throw new IllegalArgumentException(s"Invalid operation with $left and $right")
    }
  }
}
