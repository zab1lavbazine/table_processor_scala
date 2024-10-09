package TableManager

import scala.util.matching.Regex

sealed trait CommandType {
  // List of supported flags for the command
  val supportedFlags: List[CommandFlag] = List()

  def name: String

  def pattern: Regex // for command matching

  def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>

      val params = matched.subgroups

      val flags = extractFlags(input)

      params ++ flags

    }
  }

  protected def extractFlags(input: String): List[String] = {
    Flags.flagList.flatMap { flag =>
      flag.pattern.findFirstMatchIn(input).map(_ => flag.name)
    }
  }
}

sealed trait CommandFlag {
  // name of the flag
  def name: String

  // regex pattern for the flag
  def pattern: Regex
}

object Flags {
  val flagList: List[CommandFlag] = List(
    MarkdownFlag,
    CsvFlag,
    HeaderFlag,
    SeparatorFlag,
    FilterOperators
  )
}

object Commands {
  val commandList: List[CommandType] = List(
    CreateTable,
    RemoveCell,
    PrintTable,
    AddCellCommand,
    FilterWithOperatorCommand,
    FilterIsEmptyCommand,
    FilterIsNotEmptyCommand,
    Import,
    Export,
    Exit,
    Help
  )

  def getCommandDescription: String = {
    val commandDescriptions = commandList.map { command =>
      (command.name, getPatternDescription(command))
    }

    val maxCommandLength = commandDescriptions.map(_._1.length).max
    val maxDescriptionLength = commandDescriptions.map(_._2.length).max

    // Create table headers
    val header = s"| Command${" " * (maxCommandLength - 7)} | Description${" " * (maxDescriptionLength - 11)} |"
    val separator = s"|${"-" * (maxCommandLength + 2)}|${"-" * (maxDescriptionLength + 2)}|"

    // Generate table rows
    val rows = commandDescriptions.map { case (name, description) =>
      s"| ${name.padTo(maxCommandLength, ' ')} | ${description.padTo(maxDescriptionLength, ' ')} |"
    }.mkString("\n")

    // Return the complete table
    s"$header\n$separator\n$rows"
  }

  // This helper function can describe the command pattern or usage
  private def getPatternDescription(command: CommandType): String = {
    command match {
      case CreateTable => "Creates a new table with <rows> and <columns>. Usage: --create-table <rows> <columns>"
      case RemoveCell => "Removes a cell at the given <position>. Usage: --remove-cell <position>"
      case PrintTable => "Prints the table in Markdown or CSV format. Usage: --print-table [--md|--csv]"
      case AddCellCommand => "Adds a cell with <formula> at <position>. Usage: --add-cell <position> = <formula>"
      case FilterWithOperatorCommand => "Filters rows by <column>, <operator>, and <value>. Usage: --filter <column> <operator> <value>"
      case FilterIsEmptyCommand => "Filters rows where <column> is empty. Usage: --filter-is-empty <column>"
      case FilterIsNotEmptyCommand => "Filters rows where <column> is not empty. Usage: --filter-is-not-empty <column>"
      case Exit => "Exits the program. Usage: --exit"
      case Help => "Displays the help message. Usage: --help"
      case Import => "Imports a table from a file. Usage: --input-file [--separator <separator>] <filename>"
      case Export => "Exports the table to a file. Usage: --export <filename> [--md|--csv]"
    }
  }
}

// Command Types------------------------------------------------------------


case object CreateTable extends CommandType {
  val name = "--create-table"
  val pattern: Regex = """--create-table\s+(?<rows>\d+)\s+(?<columns>\d+)""".r
}

case object RemoveCell extends CommandType {
  val name = "--remove-cell"
  val pattern: Regex = """--remove-cell\s+(?<position>[A-Z]+\d+)""".r
}


case object PrintTable extends CommandType {
  // list of supported flags for the command
  override val supportedFlags: List[CommandFlag] = List(MarkdownFlag, CsvFlag, HeaderFlag, SeparatorFlag)
  val name = "--print-table"
  val pattern: Regex = """--print-table.*""".r // match for the basic command

  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { _ =>
      extractFlags(input) // Use the helper method to get flags
    }
  }
}


case object Export extends CommandType {
  val name = "--export"
  val pattern: Regex = """--export\s+(?<filename>[^\s]+)\s*(?<flags>.*)""".r

  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>
      val filename = matched.group("filename")
      val flags = extractFlags(matched.group("flags")) // Extract flags from rest of input
      List(filename) ++ flags
    }
  }
}


case object AddCellCommand extends CommandType {
  val name = "--add-cell"
  val pattern: Regex = """--add-cell\s+(?<position>[A-Z]+\d+)\s*=\s*(?<formula>.*)""".r
}


case object FilterWithOperatorCommand extends CommandType {
  override val name: String = "--filter"
  override val pattern: Regex = """--filter\s+(?<column>[A-Z])\s+(?<operator>==|!=|>|<|>=|<=)\s+(?<value>[^\s]+)(.*)""".r

  override val supportedFlags: List[CommandFlag] = List(FilterOperators, HeaderFlag, CsvFlag, MarkdownFlag)

  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>
      val column = matched.group("column")
      val operator = matched.group("operator")
      val value = matched.group("value").trim

      // Make sure flags are not included in the value
      val remainingInput = matched.group(4).trim
      val flags = extractFlags(remainingInput) // Extract flags from remaining input

      List(column, operator, value) ++ flags
    }
  }
}

case object FilterIsEmptyCommand extends CommandType {
  override val name: String = "--filter-is-empty"
  override val pattern: Regex = """--filter-is-empty\s+(?<column>[A-Z])""".r

  override val supportedFlags: List[CommandFlag] = List(HeaderFlag, FilterOperators, CsvFlag, MarkdownFlag)

  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>
      val column = matched.group("column")
      val flags = extractFlags(input)
      List(column) ++ flags
    }
  }
}

case object FilterIsNotEmptyCommand extends CommandType {
  override val name: String = "--filter-is-not-empty"
  override val pattern: Regex = """--filter-is-not-empty\s+(?<column>[A-Z])""".r

  override val supportedFlags: List[CommandFlag] = List(HeaderFlag, FilterOperators, CsvFlag, MarkdownFlag)

  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>
      val column = matched.group("column")
      val flags = extractFlags(input)
      List(column) ++ flags
    }
  }
}

case object Exit extends CommandType {
  override val name: String = "--exit"
  override val pattern: Regex = """--exit""".r
}

case object Help extends CommandType {
  override val name: String = "--help"
  override val pattern: Regex = """--help""".r
}

case object Import extends CommandType {
  override val name: String = "--input-file"
  override val pattern: Regex = """--input-file\s+(?<filename>.+)""".r

  override val supportedFlags: List[CommandFlag] = List(SeparatorFlag, CsvFlag, HeaderFlag, MarkdownFlag)

  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>
      val filename = matched.group("filename")
      val flags = extractFlags(input)
      List(filename) ++ flags
    }
  }
}



// Flags------------------------------------------------------------

case object MarkdownFlag extends CommandFlag {
  val name = "--md"
  val pattern: Regex = s"\\s*($name)".r
}

case object FilterOperators extends CommandFlag {
  val name = "--filter-operators"
  val pattern: Regex = """\s*(==|!=|>=|<=|>|<)\s*""".r
}

case object SeparatorFlag extends CommandFlag {
  val name = "--separator"
  val pattern: Regex = s"\\s*($name)\\s+(\\S+)".r
}

case object CsvFlag extends CommandFlag {
  val name = "--csv"
  val pattern: Regex = s"\\s*($name)".r
}

case object HeaderFlag extends CommandFlag {
  val name = "--header"
  val pattern: Regex = s"\\s*($name)".r
}



