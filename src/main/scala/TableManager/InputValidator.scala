package TableManager

object InputValidator {

  private val commandList: List[CommandType] = List(CreateTable, AddCellCommand, FilterCommand, FilterIsEmptyCommand, FilterIsNotEmptyCommand, PrintTable)

  def determineCommand(input: String): Option[(CommandType, List[String])] = {
    commandList.flatMap { cmd =>
      cmd.pattern.findFirstMatchIn(input).map { m =>
        val params = (1 until m.groupCount + 1).map(m.group).toList
        (cmd, params)
      }
    }.headOption
  }
}
