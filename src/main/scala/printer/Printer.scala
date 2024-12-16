package printer

import models.table.Table
import serviceBuilder.Service

trait Printer[T] extends Service[Table[T], String] {
  def print(table: Table[T]) : String
}
