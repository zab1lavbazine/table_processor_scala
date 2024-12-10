package printer

trait Printer {
  def print(table: Table, includeHeaders: Boolean) : String
}
