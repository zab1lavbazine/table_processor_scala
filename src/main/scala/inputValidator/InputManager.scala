package inputValidator

import commands.CommandType


class InputManager {

  private val inputValidator = InputValidator

  def readInput(): Option[(
    CommandType, List[String])] = {
    val input = scala.io.StdIn.readLine()
    val commandType = inputValidator.determineCommand(input)
    // if some return them, if none throw error
    commandType match {
      case Some(value) => Some(value)
      case None => throw new Exception("Invalid command type: " + input)
    }
  }
}
