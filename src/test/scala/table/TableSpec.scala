package table

import models.cell.Cell
import models.cellEntity.{EmptyEntity, NumberEntity, TextEntity}
import models.table.Table
import org.scalacheck.Properties

class TableSpec extends Properties("table") {


  property("create table and insert cell") = {
    val table = new Table()
    val cell1 = new Cell(new NumberEntity(10))
    table.setCell(cell1, "A1")
    table.getCell("A1").toString == "10"
  }

  property("delete cell from table") = {
    val table = new Table()
    val cell = new Cell(new NumberEntity(10))
    table.setCell(cell, "A1")
    table.removeCell("A1")
    table.getCell("A1").toString == ""
  }

  property("initialize table with header and rows") = {
    val table = new Table()
    val header = Array("Name", "Age")
    val rows = scala.collection.mutable.Map(
      1 -> List("Alice", "25"),
      2 -> List("Bob", "30")
    )
    table.createTableWithHeaderAndRows(header, rows)
    table.getCell("A1").toString == "Alice" &&
      table.getCell("B1").toString == "25" &&
      table.getCell("A2").toString == "Bob" &&
      table.getCell("B2").toString == "30"
  }

  property("verify exception for inconsistent row sizes") = {
    val table = new Table()
    val header = Array("Name", "Age")
    val rows = scala.collection.mutable.Map(
      1 -> List("Alice", "25"),
      2 -> List("Bob") // Inconsistent row
    )
    try {
      table.createTableWithHeaderAndRows(header, rows)
      false // Should not reach here
    } catch {
      case _: IllegalArgumentException => true
      case _:Exception => false
    }
  }

  property("verify set cell using position object") = {
    val table = new Table()
    val cell = new Cell(new TextEntity("PositionTest"))
    table.setCell(cell, "A1")
    table.getCell("A1").toString == "PositionTest"
  }

  property("verify cell content after multiple updates") = {
    val table = new Table()
    val cell1 = new Cell(new NumberEntity(42))
    val cell2 = new Cell(new TextEntity("Updated"))
    table.setCell(cell1, "C1")
    table.getCell("C1").toString == "42" &&
      {
        table.setCell(cell2, "C1")
        table.getCell("C1").toString == "Updated"
      }
  }

  property("verify empty cell behavior") = {
    val table = new Table()
    table.getCell("A1").toString == "" &&
      {
        val cell = new Cell(new EmptyEntity())
        table.setCell(cell, "A1")
        table.getCell("A1").toString == ""
      }
  }

}
