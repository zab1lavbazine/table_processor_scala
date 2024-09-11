package FormulaParser

import Cell.Cell
import CellEntity.{CellEntity, NumberEntity, TextEntity}

object Evaluator {
  
  def evaluate(node: PNode): Cell = {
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

  def evaluateLeafNode(node: PNode): Cell = {
    if (node.value == null) {
      throw new IllegalArgumentException("Null value encountered in leaf node.")
    } 

    // Check if it's a number
    if (checkIfNumber(node.value)) {
      return new Cell(new NumberEntity(node.value.toDouble))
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

  private def checkIfNumber(value: String): Boolean = {
    value.forall(c => c.isDigit || c == '.')
  }


  def evaluateOperation(operation: String, left: Cell, right: Cell): Cell = {
    (operation) match {
      case ("+") => left + right
      case ("-") => left - right
      case ("*") => left * right
      case ("/") => left / right
      case _ => throw new IllegalArgumentException(s"Invalid operation with $left and $right")
    }
  }
}
