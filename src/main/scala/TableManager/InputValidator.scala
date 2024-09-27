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
    println(s"Raw input: $input") // debug print
    commandList.collectFirst{ case cmd if cmd.extractParams(input).isDefined =>
      val params = cmd.extractParams(input).getOrElse(Nil)
      (cmd, params)
    }
  }
}
