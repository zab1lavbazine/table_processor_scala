package services.tableGraphService

import models.TableGraph.TableGraph

import scala.collection.mutable.ArrayBuffer


class TableGraphServiceImpl(private val graph: TableGraph) extends TableGraphService {

  // Add relation between parent and child (using IDs)
  def addRelation(parentId: String, childId: String): Boolean = {
    if (relationExists(parentId, childId)) return true

    val graphChild = graph.getGraphChild
    val graphParent = graph.getGraphParent

    // Add relation
    val initialChildren = graphChild.getOrElseUpdate(parentId, ArrayBuffer())
    val initialParents = graphParent.getOrElseUpdate(childId, ArrayBuffer())
    initialChildren += childId
    initialParents += parentId

    // Check for cycles
    if (detectLoops(parentId)) {
      removeRelation(parentId, childId)
      return false
    }
    true
  }

  // Check if a relation already exists
  private def relationExists(parentId: String, childId: String): Boolean = {
    graph.getGraphChild.get(parentId).exists(_.contains(childId))
  }

  // Detect cycles in the graph
  private def detectLoops(startCellId: String): Boolean = {
    val visited = scala.collection.mutable.HashSet[String]()
    val recursionStack = scala.collection.mutable.HashSet[String]()

    def dfs(currentCellId: String): Boolean = {
      visited += currentCellId
      recursionStack += currentCellId

      val children = graph.getGraphChild.getOrElse(currentCellId, ArrayBuffer())

      for (child <- children) {
        if (!visited.contains(child)) {
          if (dfs(child)) return true
        } else if (recursionStack.contains(child)) {
          return true
        }
      }

      recursionStack -= currentCellId
      false
    }

    dfs(startCellId)
  }

  // Remove a relation
  def removeRelation(parentId: String, childId: String): Unit = {
    val graphChild = graph.getGraphChild
    val graphParent = graph.getGraphParent

    graphChild.get(parentId).foreach { children =>
      children -= childId
      if (children.isEmpty) graphChild -= parentId
    }

    graphParent.get(childId).foreach { parents =>
      parents -= parentId
      if (parents.isEmpty) graphParent -= childId
    }
  }

  // Remove a cell and all its relations
  def removeCell(cellId: String): Unit = {
    val graphChild = graph.getGraphChild
    val graphParent = graph.getGraphParent

    // Remove parent and child relations
    graphParent.get(cellId).foreach(_.clone().foreach(removeRelation(_, cellId)))
    graphChild.get(cellId).foreach(_.clone().foreach(removeRelation(cellId, _)))

    // Remove the cell
    graphParent -= cellId
    graphChild -= cellId
  }

  // Get parent relations for a given cell ID
  def getParentRelation(cellId: String): ArrayBuffer[String] = {
    graph.getGraphParent.getOrElse(cellId, ArrayBuffer())
  }

  // Get child relations for a given cell ID
  def getChildRelation(cellId: String): ArrayBuffer[String] = {
    graph.getGraphChild.getOrElse(cellId, ArrayBuffer())
  }

  // Override toString to display the graph relations
  override def toString: String = {
    val childRelations = graph.getGraphChild.map { case (parentId, childrenIds) =>
      s"Parent: $parentId -> Children: [${childrenIds.mkString(", ")}]"
    }.mkString("\n")

    val parentRelations = graph.getGraphParent.map { case (childId, parentIds) =>
      s"Child: $childId <- Parents: [${parentIds.mkString(", ")}]"
    }.mkString("\n")

    s"Child Relations:\n$childRelations\n\nParent Relations:\n$parentRelations"
  }
}
