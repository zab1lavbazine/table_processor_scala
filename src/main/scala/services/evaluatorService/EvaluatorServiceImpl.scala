package services.evaluatorService

import models.cell.Cell
import models.cellEntity.{NumberEntity, TextEntity}
import models.pnode.PNode
import services.cellService.CellService

import scala.collection.mutable.ArrayBuffer

class EvaluatorServiceImpl(cellService: CellService) extends EvaluatorService {

  private val relations = ArrayBuffer[String]()
  private var cellRetriever: Option[String => Cell] = None

  // Set the cell retriever function
  override def setCellRetriever(retriever: String => Cell): Unit = {
    cellRetriever = Some(retriever)
  }

  // Get and clear relations
  override def getRelations: Seq[String] = {
    val rel = relations.clone().toSeq
    relations.clear()
    rel
  }

  // Evaluate a formula represented as a PNode
  override def evaluate(node: PNode): Cell = {
    if (node == null) return new Cell(new NumberEntity(0)) // Default to 0 if the node is null

    // Evaluate leaf nodes
    if (node.leftNode.isEmpty && node.rightNode.isEmpty) {
      return evaluateLeafNode(node)
    }

    // Recursively evaluate left and right subtrees
    val left = node.leftNode.map(evaluate).getOrElse(new Cell(new NumberEntity(0)))
    val right = node.rightNode.map(evaluate).getOrElse(new Cell(new NumberEntity(0)))

    // Evaluate the operation
    evaluateOperation(node.value, left, right)
  }

  private def evaluateLeafNode(node: PNode): Cell = {
    if (node.value == null) {
      throw new IllegalArgumentException("Null value encountered in leaf node.")
    }

    node.value match {
      case value if checkIfNumber(value) =>
        new Cell(new NumberEntity(value.toDouble))

      case value if checkIfCell(value) =>
        getCellFromTable(value)

      case value if isText(value) =>
        new Cell(new TextEntity(value.stripPrefix("\"").stripSuffix("\"")))

      case _ =>
        throw new IllegalArgumentException(s"Invalid token encountered: ${node.value}")
    }
  }

  private def isText(value: String): Boolean = {
    value.startsWith("\"") && value.endsWith("\"")
  }

  private def getCellFromTable(cellReference: String): Cell = {
    val cellFromTable = cellRetriever.get(cellReference)
    relations += cellReference
    cellFromTable
  }

  private def checkIfCell(value: String): Boolean = {
    val cellPattern = """^[A-Z]+[0-9]+$""".r
    cellPattern.matches(value)
  }

  private def checkIfNumber(value: String): Boolean = {
    value.forall(c => c.isDigit || c == '.')
  }

  private def evaluateOperation(operation: String, left: Cell, right: Cell): Cell = {
    operation match {
      case "+" => cellService.add(left, right)
      case "-" => cellService.subtract(left, right)
      case "*" => cellService.multiply(left, right)
      case "/" => cellService.divide(left, right)
      case _   => throw new IllegalArgumentException(s"Invalid operation: $operation")
    }
  }
}
