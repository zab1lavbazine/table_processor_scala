package tableProcessorTest

import facade.DefaultTableProcessor
import models.cell.Cell
import models.cellEntity.{NumberEntity, TextEntity}
import models.pnode.PNode
import models.position.{PointsPosition, Position, StringPosition}
import models.table.Table
import org.scalatest.funsuite.AnyFunSuite
import services.evaluatorService.EvaluatorService
import services.formulaParserService.FormulaParserService
import services.tableGraphService.TableGraphService
import services.tableService.TableService

import scala.collection.mutable.ArrayBuffer

class DefaultTableProcessorTest extends AnyFunSuite {

  // Mock dependencies
  val tableService = new MockTableService()
  val tableGraphService = new MockTableGraphService()
  val evaluatorService = new MockEvaluatorService()
  val formulaParserService = new MockFormulaParserService()

  val tableProcessor = new DefaultTableProcessor(
    tableService,
    tableGraphService,
    evaluatorService,
    formulaParserService
  )

  test("execute should process formulas and update the table correctly") {
    // Arrange
    val table = new Table[Cell](2, 2)
    table.setTable(Array(
      Array(Cell(new TextEntity("A1+B1"), id = Some("C1")), Cell(new NumberEntity(5.0), id = Some("B1"))),
      Array(Cell(new TextEntity("42"), id = Some("A2")), Cell(new NumberEntity(10.0), id = Some("B2")))
    ))

    tableService.setTable(table)
    evaluatorService.setRelations(Seq("B1"))

    // Act
    val updatedTable = tableProcessor.execute(table)

    println(table.toString)

    // Assert
    val updatedCell = updatedTable.getTable(0)(0) // Cell "C1" should be updated
    assert(updatedCell.content.isInstanceOf[NumberEntity])
    assert(updatedCell.content.getContent == 42.0)

    val relations = tableGraphService.relations
    assert(relations.contains(("B1", "C1")))
  }

  test("execute should handle non-formula cells without errors") {
    // Arrange
    val table = new Table[Cell](1, 1)
    table.setTable(Array(Array(Cell(new TextEntity("PlainText"), Some("A1")))))
    tableService.setTable(table)

    // Act
    val updatedTable = tableProcessor.execute(table)

    // Assert
    val cell = updatedTable.getTable(0)(0)
    assert(cell.content.isInstanceOf[TextEntity])
    assert(cell.content.getContent == "PlainText")
  }
  
}



class MockTableService extends TableService[Cell] {
  private var table: Table[Cell] = _

  // Set the table
  override def setTable(newTable: Table[Cell]): Unit = table = newTable
  override def getTable: Table[Cell] = table

  // Set a cell at a specific position
  override def setCell(cell: Cell, position: Position): Unit = position match {
    case PointsPosition(x, y) =>
      table.getTable(x)(y) = cell
    case StringPosition(pos) =>
      val (row, col) = convertStringPosition(pos)
      table.getTable(row)(col) = cell
  }

  // Get a cell at a specific position
  override def getCell(position: Position): Cell = position match {
    case PointsPosition(x, y) =>
      table.getTable(x)(y)
    case StringPosition(pos) =>
      val (row, col) = convertStringPosition(pos)
      table.getTable(row)(col)
  }

  // Helper method to convert StringPosition to (row, col) indices
  private def convertStringPosition(pos: String): (Int, Int) = {
    val columnLetters = pos.takeWhile(_.isLetter).toUpperCase
    val rowNumber = pos.dropWhile(_.isLetter).toInt - 1

    val colIndex = columnLetters.foldLeft(0)((acc, char) => acc * 26 + (char - 'A'))
    println(s"Position ${pos}, colindex: ${colIndex}, rowindex: ${rowNumber}")
    (rowNumber, colIndex)
  }


  // Unused methods for now
  override def initializeTable(): Unit = ???
  override def resizeTable(newRows: Int, newCols: Int): Unit = ???
  override def tableToString(): String = ???
}


// Mock TableGraphService
class MockTableGraphService extends TableGraphService {
  val relations = scala.collection.mutable.ListBuffer[(String, String)]()

  override def addRelation(parentId: String, childId: String): Boolean = {
    if (relations.exists { case (p, c) => p == childId && c == parentId }) false // Cycle detection
    else {
      relations += ((parentId, childId))
      true
    }
  }
  override def removeRelation(parentId: String, childId: String): Unit = ???
  override def removeCell(cellId: String): Unit = ???
  override def getParentRelation(cellId: String): ArrayBuffer[String] = ???
  override def getChildRelation(cellId: String): ArrayBuffer[String] = ???
}

// Mock EvaluatorService
class MockEvaluatorService extends EvaluatorService {
  private var relations = Seq.empty[String]

  override def evaluate(node: PNode): Cell = new Cell(new NumberEntity(42)) // Return dummy result
  override def getRelations: Seq[String] = relations
  def setRelations(newRelations: Seq[String]): Unit = relations = newRelations
}

// Mock FormulaParserService
class MockFormulaParserService extends FormulaParserService {
  override def buildParseTree(formula: String): PNode = PNode(value = "42") // Dummy parse tree
}
