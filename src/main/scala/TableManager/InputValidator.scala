package TableManager

object InputValidator {

  private val commandList: List[CommandType] = List(
    // operations with table
    CreateTable,
    RemoveCell,
    PrintTable,
    AddCellCommand,
    // filters command
    FilterWithOperatorCommand,
    FilterIsEmptyCommand,
    FilterIsNotEmptyCommand,
    // managing commands
    Exit,
    Help,
    Import
  )

def determineCommand(input: String): Option[(CommandType, List[String])] = {
  commandList.collectFirst {
    case cmd if cmd.extractParams(input).flatMap(params => Some(params)).nonEmpty =>
      val params = cmd.extractParams(input).getOrElse(Nil)
      (cmd, params)
  }
}

}
