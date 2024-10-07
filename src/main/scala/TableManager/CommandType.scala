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


sealed trait CommandFlag {
  def name: String

  def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map {
      matched => matched.subgroups
    }
  }

  def pattern: Regex = s"\\s*($name)".r
}

object Flags {
  val flagList: List[CommandFlag] = List(
    MarkdownFlag,
    CsvFlag,
    HeaderFlag,
    SeparatorFlag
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
  val pattern: Regex = """--create-table\s+(\d+)\s+(\d+)""".r
}

case object RemoveCell extends CommandType {
  val name = "--remove-cell"
  val pattern: Regex = """--remove-cell\s+([A-Z]+\d+)""".r
}

case object PrintTable extends CommandType {
  val name = "--print-table"
  val pattern: Regex = """--print-table.*""".r // match for the basic command


  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>
      // Extract flags separately
      val flags = Flags.flagList.flatMap { flag =>
        if (input.contains(flag.name)) Some(flag.name) else None
      }
      flags
    }
  }

}


case object Export extends CommandType {
  val name = "--export"
  val pattern: Regex = """--export\s+([^\s]+)\s*(.*)""".r

  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>
      val filename = matched.group(1)
      val restOfInput = matched.group(2)

      // Extract any flags present in the rest of the input
      val flags = Flags.flagList.flatMap { flag =>
        if (restOfInput.contains(flag.name)) Some(flag.name) else None
      }

      // Return the filename along with any flags
      List(filename) ++ flags
    }
  }
}


case object AddCellCommand extends CommandType {
  val name = "--add-cell"
  val pattern: Regex = """--add-cell\s+([A-Z]+\d+)\s*=\s*(.*)""".r
}

case object FilterWithOperatorCommand extends CommandType {
  override val name: String = "--filter"
  override val pattern: Regex = """--filter\s+([A-Z])\s*(==|!=|>|<|>=|<=)\s*(.*).*""".r


  override def extractParams(input: String): Option[List[String]] = {
    // First, match the command itself
    pattern.findFirstMatchIn(input).map { matched =>
      // Extract the basic parameters
      val column = matched.group(1)
      val operator = matched.group(2)
      val value = matched.group(3)

      // Extract flags separately
      val flags = Flags.flagList.flatMap { flag =>
        if (input.contains(flag.name)) Some(flag.name) else None
      }

      // Return the basic parameters along with any flags
      List(column, operator, value) ++ flags
    }
  }

}

case object FilterIsEmptyCommand extends CommandType {
  override val name: String = "--filter-is-empty"
  override val pattern: Regex = """--filter-is-empty\s+([A-Z])""".r

  override def extractParams(input: String): Option[List[String]] = {
    // First, match the command itself
    pattern.findFirstMatchIn(input).map { matched =>
      // Extract the basic parameter (column)
      val column = matched.group(1)

      // Extract flags separately
      val flags = Flags.flagList.flatMap { flag =>
        if (input.contains(flag.name)) Some(flag.name) else None
      }

      // Return the column along with any flags
      List(column) ++ flags
    }
  }

}

case object FilterIsNotEmptyCommand extends CommandType {
  override val name: String = "--filter-is-not-empty"
  override val pattern: Regex = """--filter-is-not-empty\s+([A-Z])""".r

  override def extractParams(input: String): Option[List[String]] = {
    // First, match the command itself
    pattern.findFirstMatchIn(input).map { matched =>
      // Extract the basic parameter (column)
      val column = matched.group(1)

      // Extract flags separately
      val flags = Flags.flagList.flatMap { flag =>
        if (input.contains(flag.name)) Some(flag.name) else None
      }

      // Return the column along with any flags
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
  override val pattern: Regex = """--input-file\s+(.+)""".r

  override def extractParams(input: String): Option[List[String]] = {
    pattern.findFirstMatchIn(input).map { matched =>
      // Extract the filename
      val filename = matched.group(1)

      // Extract flags separately
      val flags = Flags.flagList.flatMap { flag =>
        if (input.contains(flag.name)) Some(flag.name) else None
      }

      // Return the filename along with any flags
      List(filename) ++ flags
    }
  }
}

// Flags------------------------------------------------------------

case object MarkdownFlag extends CommandFlag {
  val name = "--md"
}


case object SeparatorFlag extends CommandFlag {
  val name = "--separator"
}

case object CsvFlag extends CommandFlag {
  val name = "--csv"
}

case object HeaderFlag extends CommandFlag {
  val name = "--header"
}



