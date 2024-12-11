package filters

import models.cell.Cell

import scala.collection.mutable.ArrayBuffer

trait Filter {
  def matches(row: ArrayBuffer[Cell]): Boolean
}
