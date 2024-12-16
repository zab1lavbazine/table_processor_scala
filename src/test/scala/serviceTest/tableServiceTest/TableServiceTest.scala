package serviceTest.tableServiceTest

import mock.{MockCell, MockTable}
import models.cellEntity.{EmptyEntity, NumberEntity, TextEntity}
import models.position.{PointsPosition, StringPosition}
import org.scalatest.funsuite.AnyFunSuite
import services.positionService.PositionService
import services.tableService.TableServiceImpl

class TableServiceTest extends AnyFunSuite {

  // Mock implementation of PositionService
  class MockPositionService extends PositionService {
    override def getPosition(position: models.position.Position): (Int, Int) = position match {
      case PointsPosition(x, y) => (x, y)
      case StringPosition(pos) =>
        val col = pos.charAt(0).toUpper - 'A'
        val row = pos.substring(1).toInt - 1
        (row, col)
    }

    def getColumnIndex(column: String): Int = column.charAt(0).toUpper - 'A'
  }

  test("setCell should correctly update the cell at the given PointsPosition") {
    val initialTable = MockTable(Seq.fill(3, 3)(MockCell(null)))
    val positionService = new MockPositionService()
    val tableService = new TableServiceImpl(positionService, initialTable)

    val newCell = MockCell("Updated")
    tableService.setCell(newCell, PointsPosition(1, 1))

    val updatedCell = tableService.getCell(PointsPosition(1, 1))
    assert(updatedCell.content.isInstanceOf[TextEntity])
    assert(updatedCell.content.getContent == "Updated")
  }

  test("setCell should correctly update the cell at the given StringPosition") {
    val initialTable = MockTable(Seq.fill(3, 3)(MockCell(null)))
    val positionService = new MockPositionService()
    val tableService = new TableServiceImpl(positionService, initialTable)

    val newCell = MockCell("Updated")
    tableService.setCell(newCell, StringPosition("B2"))

    val updatedCell = tableService.getCell(StringPosition("B2"))
    assert(updatedCell.content.isInstanceOf[TextEntity])
    assert(updatedCell.content.getContent == "Updated")
  }

  test("getCell should correctly retrieve the cell at the given PointsPosition") {
    val initialTable = MockTable(Seq.fill(3, 3)(MockCell(null)))
    val targetCell = MockCell("Target")
    initialTable.getTable(1)(1) = targetCell

    val positionService = new MockPositionService()
    val tableService = new TableServiceImpl(positionService, initialTable)

    val cell = tableService.getCell(PointsPosition(1, 1))
    assert(cell == targetCell)
    assert(cell.content.isInstanceOf[TextEntity])
    assert(cell.content.getContent == "Target")
  }

  test("getCell should correctly retrieve the cell at the given StringPosition") {
    val initialTable = MockTable(Seq.fill(3, 3)(MockCell(null)))
    val targetCell = MockCell("Target")
    initialTable.getTable(1)(1) = targetCell

    val positionService = new MockPositionService()
    val tableService = new TableServiceImpl(positionService, initialTable)

    val cell = tableService.getCell(StringPosition("B2"))
    assert(cell == targetCell)
    assert(cell.content.isInstanceOf[TextEntity])
    assert(cell.content.getContent == "Target")
  }


  test("initializeTable should fill the table with EmptyEntity cells") {
    val initialTable = MockTable(Seq.fill(3, 3)(MockCell(null)))
    val positionService = new MockPositionService()
    val tableService = new TableServiceImpl(positionService, initialTable)

    tableService.initializeTable()

    val resultTable = tableService.getTable.getTable
    assert(resultTable.forall(row => row.forall(_.content.isInstanceOf[EmptyEntity])))
  }
}
