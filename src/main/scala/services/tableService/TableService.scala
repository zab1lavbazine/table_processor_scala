package services.tableService
import models.cell.Cell
import models.position.Position
import models.table.Table

import scala.collection.mutable

trait TableService[T] {

  def initializeTable(): Unit


  def setTable(table: Table[T]): Unit

  def getTable: Table[T]


  def resizeTable( newRows: Int, newCols: Int): Unit


  def setCell( cell: Cell, position: Position): Unit


  def getCell( position: Position): Cell

  def tableToString(): String
}
