package inputValidator

import commands.CommandType


//class InputManager( private val inputValidator: InputValidator) {
//
//
//  /**
//   * Reads input from the user and validates it.
//   * @return An optional tuple containing the command type and arguments.
//   * @throws Exception if the command type is invalid.
//   */
//  def readInput(): Option[(CommandType, List[String])] = {
//    val input = scala.io.StdIn.readLine()
//    inputValidator.determineCommand(input) match {
//      case Some(value) => Some(value)
//      case None => throw new Exception(s"Invalid command type: $input")
//    }
//  }
//}
