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

    val value = node.value.trim

    // Handle unary minus by checking if the value starts with '-'
    if (value.startsWith("-")) {
      val positiveValue = value.stripPrefix("-")
      val positiveCell = evaluateLeafNode(new PNode(new NumberEntity(positiveValue.toDouble)))
      return new Cell(new NumberEntity(-positiveCell.entity.asInstanceOf[NumberEntity].value))
    }
    
    // Check if it's a number
    if (isDigit(value)) {
      return new Cell(new NumberEntity(value.toDouble))
    }

    // Check if it's text
    if (isText(value)) {
      return new Cell(new TextEntity(value.stripPrefix("\"").stripSuffix("\"")))
    }

    // If it's neither a number nor text, throw an exception
    throw new IllegalArgumentException(s"Invalid token encountered: $value")
  }

  private def isText(value: String): Boolean = {
    value.startsWith("\"") && value.endsWith("\"")
  }

  private def isDigit(value: String): Boolean = {
    try {
      value.toDouble
      true
    } catch {
      case _: NumberFormatException => false
    }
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
