package TableManager

object InputValidator {

  private val commandList: List[CommandType] = List(
    CreateTable,
    RemoveCell,
    PrintTable,
    AddCellCommand,
    FilterWithOperatorCommand,
    FilterIsEmptyCommand,
    FilterIsNotEmptyCommand,
    Exit,
    Help,
    Import
  )

  def determineCommand(input: String): Option[(CommandType, List[String])] = {
    commandList.flatMap { cmd =>
      cmd.pattern.findFirstMatchIn(input).map { m =>
        val params = (1 until m.groupCount + 1).map(m.group).filter(_ != null).toList
        (cmd, params)
      }
    }.headOption
  }
}
