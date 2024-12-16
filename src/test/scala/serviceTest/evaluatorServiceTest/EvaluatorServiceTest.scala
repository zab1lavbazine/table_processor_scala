package serviceTest.evaluatorServiceTest

import models.cell.Cell
import models.cellEntity.{NumberEntity, TextEntity}
import models.pnode.PNode
import models.position.{Position, StringPosition}
import operationVisitors.{AddVisitor, CellEntityVisitor, DivideVisitor, MultiplyVisitor, SubtractionVisitor}
import org.scalatest.funsuite.AnyFunSuite
import services.cellService.CellService
import services.evaluatorService.EvaluatorServiceImpl
import services.tableService.TableService

class EvaluatorServiceTest extends AnyFunSuite {

  // Mock CellService
  class MockCellService extends CellService {
    override def add(cell1: Cell, cell2: Cell): Cell =
      Cell(cell1.content.accept(visitor = new AddVisitor, other = cell2.content))

    override def subtract(cell1: Cell, cell2: Cell): Cell =
      Cell(cell1.content.accept(visitor = new SubtractionVisitor, other = cell2.content))

    override def multiply(cell1: Cell, cell2: Cell): Cell =
      Cell(cell1.content.accept(visitor = new MultiplyVisitor, other = cell2.content))

    override def divide(cell1: Cell, cell2: Cell): Cell =
      Cell(cell1.content.accept(visitor = new DivideVisitor, other = cell2.content))
  }

  // Mock TableService
  class MockTableService extends TableService[Cell] {
    private val mockTable = Map(
      "A1" -> new Cell(new NumberEntity(10)),
      "B2" -> new Cell(new TextEntity("Hello")),
      "C3" -> new Cell(new NumberEntity(20))
    )

    override def getCell(position: Position): Cell = position match {
      case StringPosition(ref) =>
        mockTable.getOrElse(ref, new Cell(new NumberEntity(0)))
      case _ =>
        throw new IllegalArgumentException(s"Unsupported position type: $position")
    }

    override def setCell(cell: Cell, position: Position): Unit = {}

    override def getTable: models.table.Table[Cell] = ???

    override def setTable(table: models.table.Table[Cell]): Unit = {}

    override def initializeTable(): Unit = {}

    override def resizeTable(newRows: Int, newCols: Int): Unit = {}

    override def tableToString(): String = "Mock table representation"
  }

  val cellService = new MockCellService()
  val tableService = new MockTableService()
  val evaluatorService = new EvaluatorServiceImpl(cellService, tableService)

  // Positive Tests

  test("evaluate should return a numeric cell for a single number") {
    val node = PNode(value = "5")
    val result = evaluatorService.evaluate(node)
    assert(result.content.isInstanceOf[NumberEntity])
    assert(result.content.getContent == 5.0)
  }

  test("evaluate should return a text cell for a string") {
    val node = PNode(value = "\"Hello\"")
    val result = evaluatorService.evaluate(node)
    assert(result.content.isInstanceOf[TextEntity])
    assert(result.content.getContent == "Hello")
  }

  test("evaluate should retrieve a cell from the table for a cell reference") {
    val node = PNode(value = "A1")
    val result = evaluatorService.evaluate(node)
    assert(result.content.isInstanceOf[NumberEntity])
    assert(result.content.getContent == 10.0)
  }

  test("evaluate should correctly add two numbers") {
    val node = PNode(value = "+", leftNode = Some(PNode(value = "5")), rightNode = Some(PNode(value = "3")))
    val result = evaluatorService.evaluate(node)
    assert(result.content.isInstanceOf[NumberEntity])
    assert(result.content.getContent == 8.0)
  }

  test("evaluate should correctly multiply two numbers") {
    val node = PNode(value = "*", leftNode = Some(PNode(value = "5")), rightNode = Some(PNode(value = "3")))
    val result = evaluatorService.evaluate(node)
    assert(result.content.isInstanceOf[NumberEntity])
    assert(result.content.getContent == 15.0)
  }

  test("evaluate should correctly handle nested operations") {
    val node = PNode(
      value = "+",
      leftNode = Some(PNode(value = "*", leftNode = Some(PNode(value = "2")), rightNode = Some(PNode(value = "3")))),
      rightNode = Some(PNode(value = "4"))
    )
    val result = evaluatorService.evaluate(node)
    assert(result.content.isInstanceOf[NumberEntity])
    assert(result.content.getContent == 10.0)
  }

  test("evaluate should record cell references in relations") {
    val node = PNode(value = "A1")
    evaluatorService.evaluate(node)
    assert(evaluatorService.getRelations.contains("A1"))
  }

  // Negative Tests

  test("evaluate should throw exception for invalid operations") {
    val node = PNode(value = "invalid", leftNode = Some(PNode(value = "5")), rightNode = Some(PNode(value = "3")))
    val exception = intercept[IllegalArgumentException] {
      evaluatorService.evaluate(node)
    }
    assert(exception.getMessage.contains("Invalid operation"))
  }

  test("evaluate should throw exception for invalid token in leaf node") {
    val node = PNode(value = "invalid")
    val exception = intercept[IllegalArgumentException] {
      evaluatorService.evaluate(node)
    }
    assert(exception.getMessage.contains("Invalid token"))
  }

  test("evaluate should throw exception for null leaf node value") {
    val node = PNode(value = null)
    val exception = intercept[IllegalArgumentException] {
      evaluatorService.evaluate(node)
    }
    assert(exception.getMessage.contains("Null value encountered in leaf node"))
  }
}
