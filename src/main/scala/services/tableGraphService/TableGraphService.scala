package services.tableGraphService

import scala.collection.mutable.ArrayBuffer

trait TableGraphService {

  /**
   * Adds a relation between a parent and a child.
   *
   * @param parentId The ID of the parent node.
   * @param childId The ID of the child node.
   * @return True if the relation was successfully added, false if it caused a cycle.
   */
  def addRelation(parentId: String, childId: String): Boolean

  /**
   * Removes a relation between a parent and a child.
   *
   * @param parentId The ID of the parent node.
   * @param childId The ID of the child node.
   */
  def removeRelation(parentId: String, childId: String): Unit

  /**
   * Removes a node and all its relations (parent and child) from the graph.
   *
   * @param cellId The ID of the node to remove.
   */
  def removeCell(cellId: String): Unit

  /**
   * Gets the parent nodes for a given node ID.
   *
   * @param cellId The ID of the node.
   * @return A list of parent node IDs.
   */
  def getParentRelation(cellId: String): ArrayBuffer[String]

  /**
   * Gets the child nodes for a given node ID.
   *
   * @param cellId The ID of the node.
   * @return A list of child node IDs.
   */
  def getChildRelation(cellId: String): ArrayBuffer[String]

  /**
   * Returns a string representation of the graph.
   *
   * @return A string displaying the parent-child and child-parent relations.
   */
  def toString: String
}
