package filters

import models.cell.Cell

import scala.collection.mutable.ArrayBuffer

case class FilterChain(filterList: List[Filter]) extends Filter {
    override def matches(row: ArrayBuffer[Cell]): Boolean = {
        filterList.forall(_.matches(row))
    }
}
