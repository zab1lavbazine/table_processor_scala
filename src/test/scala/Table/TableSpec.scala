package Table

import Cell.Cell
import CellEntity.NumberEntity
import org.scalacheck.Properties

case object TableSpec extends Properties("Table") {


  property("create table and insert cell") = {
    val table = new Table()
    // set cell with string index
    val cell1 = new Cell(new NumberEntity(10))
    table.setCell(cell1, "A1")
    // check
    table.getCell("A1").toString == "10"
  }

  property("delete cell from table") = {
    val table = new Table()
    val cell = new Cell(new NumberEntity(10))
    table.setCell(cell, "A1")
    table.removeCell("A1")
    table.getCell("A1").toString == "EMPTY"
  }

}
