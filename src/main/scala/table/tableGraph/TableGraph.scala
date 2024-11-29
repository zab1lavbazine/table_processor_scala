package table.tableGraph

import scala.collection.mutable
import scala.collection.mutable.{ArrayBuffer, HashMap}

class TableGraph {

  // Use HashMap with String keys and values representing cell IDs
  private val graphChild: mutable.HashMap[String, ArrayBuffer[String]] = mutable.HashMap()
  private val graphParent: mutable.HashMap[String, ArrayBuffer[String]] = mutable.HashMap()

  // Add relation between parent and child (using IDs)
  def addRelation(parentId: String, childId: String): Boolean = {
    // check if already exists
    if (checkRelationsBeforeForDuplicates(parentId, childId)) {
      return true
    }

    // Temporarily add the relation
    val initialChildren = graphChild.getOrElseUpdate(parentId, ArrayBuffer())
    val initialParents = graphParent.getOrElseUpdate(childId, ArrayBuffer())
    initialChildren += childId
    initialParents += parentId

    // Check for cycles

    if (detectLoops(parentId)) {
      // Remove only the relation that caused the cycle
      removeRelation(parentId, childId)
      return false
    }
    true
  }

  private def checkRelationsBeforeForDuplicates(parentId: String, childId: String): Boolean = {
    if (graphChild.contains(parentId) && graphChild(parentId).contains(childId)) {
      return true
    }
    false
  }

  // Detect cycles in the graph starting from a given cell ID
  private def detectLoops(startCellId: String): Boolean = {
    val visited = mutable.HashSet[String]() // Tracks all visited nodes
    val recursionStack = mutable.HashSet[String]() // Tracks nodes in the current DFS path

    def dfs(currentCellId: String): Boolean = {
      visited += currentCellId
      recursionStack += currentCellId

      val children = graphChild.getOrElse(currentCellId, ArrayBuffer())

      for (child <- children) {
        if (!visited.contains(child)) {
          // If the child hasn't been visited, continue the DFS
          if (dfs(child)) return true
        } else if (recursionStack.contains(child)) {
          // If the child is part of the current recursion path, a cycle is detected
          return true
        }
      }

      // Remove the current node from the recursion stack when done
      recursionStack -= currentCellId
      false
    }

    // Start DFS from the provided start cell ID
    dfs(startCellId)
  }

  // Remove a cell completely from the graph
  def removeCell(cellId: String): Unit = {

    val parents = graphParent.getOrElse(cellId, ArrayBuffer()).clone()
    for (parent <- parents) {
      removeRelation(parent, cellId)
    }

    val children = graphChild.getOrElse(cellId, ArrayBuffer()).clone()
    for (child <- children) {
      removeRelation(cellId, child)
    }

    // Remove the cell from the graph
    graphParent -= cellId
    graphChild -= cellId

  }

  // Remove relation between parent and child
  def removeRelation(parentId: String, childId: String): Unit = {
    // Remove the child from the parent's list of children
    graphChild.get(parentId) match {
      case Some(children) =>
        children -= childId
        // Remove the parent if it has no more children
        if (children.isEmpty) graphChild -= parentId
      case None => // Parent not found, do nothing
    }

    // Remove the parent from the child's list of parents
    graphParent.get(childId) match {
      case Some(parents) =>
        parents -= parentId
        // Remove the child if it has no more parents
        if (parents.isEmpty) graphParent -= childId
      case None => // Child not found, do nothing
    }
  }

  def removeParentRelation(child: String): Unit = {
    val parents = graphParent.getOrElse(child, ArrayBuffer()).clone()
    if (parents.isEmpty) return // skip if no parents
    for (parent <- parents) {
      removeRelation(parent, child)
    }
  }

  // Get parent relations for a given cell ID
  def getParentRelation(cellId: String): ArrayBuffer[String] = {
    graphParent.getOrElse(cellId, ArrayBuffer()) // Correct, this gets the parents of a cell
  }

  // Get child relations for a given cell ID
  def getChildRelation(cellId: String): ArrayBuffer[String] = {
    graphChild.getOrElse(cellId, ArrayBuffer()) // Correct, this gets the children of a cell
  }

  // Override toString to display the graph relations
  override def toString: String = {
    val childRelations = graphChild.map { case (parentId, childrenIds) =>
      s"Parent: $parentId -> Children: [${childrenIds.mkString(", ")}]"
    }.mkString("\n")

    val parentRelations = graphParent.map { case (childId, parentIds) =>
      s"Child: $childId <- Parents: [${parentIds.mkString(", ")}]"
    }.mkString("\n")

    s"Child Relations:\n$childRelations\n\nParent Relations:\n$parentRelations"
  }
}
