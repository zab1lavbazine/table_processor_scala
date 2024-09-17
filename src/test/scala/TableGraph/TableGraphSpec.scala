package TableGraph

import Table.TableGraph.TableGraph
import org.scalacheck.Prop.forAll
import org.scalacheck.Properties

object TableGraphSpec extends Properties("TableGraph") {

  object IdFactory {
    private var counter = 0

    def nextParentId() : String = {
      counter += 1
      "Parent" + counter
    }

    def childId() : String = {
      "Child" + counter
    }

    def parentId() : String = {
      "Parent" + counter
    }

    def nextChildId() : String = {
      counter += 1
      "Child" + counter
    }
  }


  property("adding new relations") = {
    val tableGraph = new TableGraph()
    val childId = IdFactory.childId()
    val parentId = IdFactory.parentId()
    // adding new relations
    tableGraph.addRelation(parentId, childId) &&
      tableGraph.getParentRelation(childId).contains(parentId) &&
      tableGraph.getChildRelation(parentId).contains(childId) &&
      tableGraph.getChildRelation(parentId).size == 1 &&
      tableGraph.getParentRelation(childId).size == 1
  }

  property("cycle detection") = {
    val tableGraph = new TableGraph()
    val childId = IdFactory.childId()
    val parentId = IdFactory.parentId()

    tableGraph.addRelation(parentId, childId)
    !tableGraph.addRelation(childId, parentId)
  }

  property("removeCell should remove all relations") = forAll { cellId : String =>
    val tableGraph = new TableGraph()
    val childId = IdFactory.childId()
    val parentId = IdFactory.parentId()

    tableGraph.addRelation(parentId, cellId)
    tableGraph.addRelation(cellId, childId)

    tableGraph.removeCell(cellId)

    tableGraph.getChildRelation(parentId).isEmpty &&
      tableGraph.getParentRelation(childId).isEmpty
  }

  property("remove parent relation") = {
    val tableGraph = new TableGraph()
    val childId = IdFactory.childId()
    val parentId = IdFactory.parentId()

    tableGraph.addRelation(parentId, childId)
    tableGraph.removeParentRelation(childId)

    tableGraph.getParentRelation(childId).isEmpty
  }

  property("remove parent relation that does not exists") = {
    val tableGraph = new TableGraph()
    val childId = IdFactory.childId()
    val parentId = IdFactory.parentId()

    tableGraph.addRelation(parentId, childId)
    tableGraph.removeParentRelation(parentId)

    tableGraph.getParentRelation(childId).size == 1
  }

  property("get parent/child relations") = {
    val tableGraph = new TableGraph()
    val childId = IdFactory.childId()
    val parentId = IdFactory.parentId()

    tableGraph.addRelation(parentId, childId)

    tableGraph.getParentRelation(childId).contains(parentId) &&
      tableGraph.getChildRelation(parentId).contains(childId)
  }

}
