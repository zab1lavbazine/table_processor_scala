package paramHandlers.handlers

import config.Config
import config.visitor.ConfigVisitor
import filters.FilterError

abstract class BParameterHandler[T](val optionName: String, val description: String) extends ParameterHandler {

  protected def parseOption(args:List[String], config: Config, updateConfig: T => Config ): (Config, List[String]) = {
    args match {
      case `optionName` :: value :: tail =>
        (updateConfig(convertValue(value)), tail) // Update config with parsed value
      case _ =>
        (config, args) // No match, return the original config and args
    }
  }

  protected def parseFlag(args: List[String], config: Config, updateConfig: Boolean => Config): (Config, List[String]) = {
    args match {
      case `optionName` :: tail =>
        (updateConfig(true), tail) // Update config to indicate the flag is set
      case _ =>
        (config, args) // No match, return the original config and args
    }
  }


  protected def convertValue(value: String): T

  override def accept(visitor: ConfigVisitor): Unit = visitor.visit(this, optionName, description)

  protected def getColumnIndex(column: String): Int = {
    // Check if the column is a valid letter or sequence of letters
    if (column.matches("^[A-Za-z]+$")) {
      // Convert the column letters to a numeric index (e.g., A -> 0, B -> 1, ..., Z -> 25, AA -> 26, etc.)
      column.toUpperCase.foldLeft(0)((index, char) => index * 26 + (char - 'A' + 1)) - 1
    } else {
      throw new FilterError(s"Invalid column name: $column. Expected a valid column letter.")
    }
  }
}
