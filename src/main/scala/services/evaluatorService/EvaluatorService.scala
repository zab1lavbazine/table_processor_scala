package services.evaluatorService

import models.cell.Cell
import models.pnode.PNode

trait EvaluatorService {
  /**
   * Set a function to retrieve cells by their references.
   *
   * @param retriever A function that takes a cell reference as a string and returns a Cell.
   */
  def setCellRetriever(retriever: String => Cell): Unit

  /**
   * Get the relations (cell references) used during the last evaluation.
   *
   * @return A sequence containing the cell references.
   */
  def getRelations: Seq[String]

  /**
   * Evaluate a formula represented as a parse tree (PNode).
   *
   * @param node The root of the parse tree.
   * @return The result of the evaluation as a Cell.
   */
  def evaluate(node: PNode): Cell
}
