package TableManager

import scala.util.matching.Regex

sealed trait CommandType {
  def name: String

  def pattern: Regex // for command matching

  def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map {
      matched => matched.subgroups
    }
  }
}


case object CreateTable extends CommandType {
  val name = "create_table"
  val pattern: Regex = """--create-table\s+(\d+)\s+(\d+)""".r
}

case object RemoveCell extends CommandType {
  val name = "remove_cell"
  val pattern: Regex = """--remove-cell\s+([A-Z]+\d+)""".r
}

case object PrintTable extends CommandType {
  val name = "print_table"
  val pattern: Regex = """--print-table(?:\s+--(md|csv))?""".r
}

case object AddCellCommand extends CommandType {
  val name = "add_cell"
  val pattern: Regex = """--add-cell\s+([A-Z]+\d+)\s*=\s*(.*)""".r
}

case object FilterCommand extends CommandType {
  override val name: String = "Filter"
  override val pattern: Regex = """--filter\s+([A-Z])\s*(==|!=|>|<|>=|<=)\s*(\d+|\w+)""".r
}

case object FilterIsEmptyCommand extends CommandType {
  override val name: String = "FilterIsEmpty"
  override val pattern: Regex = """--filter-is-empty\s+([A-Z])""".r
}

case object FilterIsNotEmptyCommand extends CommandType {
  override val name: String = "FilterIsNotEmpty"
  override val pattern: Regex = """--filter-is-not-empty\s+([A-Z])""".r
}







