import models.TableGraph.TableGraph
import models.cell.Cell
import models.cellEntity.{NumberEntity, TextEntity}
import models.position.Position
import models.table.Table
import services.cellService.CellServiceImpl
import services.positionService.PositionServiceImpl
import services.tableGraphService.{TableGraphService, TableGraphServiceImpl}
import services.tableService.TableServiceImpl


object Main extends App {
  //  val tableManager = new TableManager
  //   tableManager.start()


  val positionService = new PositionServiceImpl()
  private val tableService = new TableServiceImpl(positionService)

  val table = new Table(2, 2)

  tableService.initializeTable(table)

  tableService.setCell(table, Cell(new TextEntity("Hello")), Position(0, 0))
  tableService.setCellByString(table, new Cell(new TextEntity("World")), "B2")

  val cell1 = new Cell(new NumberEntity(10))
  val cell2 = Cell(NumberEntity(12))
  val cellService = new CellServiceImpl
  val cell3 = cellService.multiply(cell1, cell2)
  println(s"Cell3 $cell3")


  println(tableService.tableToString(table))

  println(tableService.getCell(table = table, position = Position(0, 0)).toString)



}





