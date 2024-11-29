package Input.InputValidator


import commands._
import inputValidator.InputValidator
import org.scalacheck.Properties

class InputValidatorSpec extends Properties("inputValidator") {

  val inputValidator: InputValidator.type = InputValidator

  // Helper function for valid commands
  private def testValidCommand(input: String, expectedCommand: CommandType): Boolean = {
    val commandType = inputValidator.determineCommand(input)
    assert(commandType.isDefined, s"Command '$input' should be valid")
    assert(commandType.get._1 == expectedCommand, s"Expected '${expectedCommand.name}' but got '${commandType.get._1.name}'")
    true
  }

  // Helper function for invalid commands
  private def testInvalidCommand(input: String): Boolean = {
    val commandType = inputValidator.determineCommand(input)
    assert(commandType.isEmpty, s"Command '$input' should be invalid")
    true
  }

  property("valid commands are correctly identified") = {
    testValidCommand("--print-table", PrintTable) &&
      testValidCommand("--print-table --md", PrintTable) &&
      testValidCommand("--create-table 3 3", CreateTable) &&
      testValidCommand("--remove-cell A2", RemoveCell) &&
      testValidCommand("--add-cell A2 = 3", AddCellCommand) &&
      testValidCommand("--filter A == 3", FilterWithOperatorCommand)
  }

  property("invalid commands are correctly rejected") = {
    testInvalidCommand("create-table") &&
      testInvalidCommand("add cell") &&
      testInvalidCommand("--create table 2") &&
      testInvalidCommand("--remove-cell") && // Missing position
      testInvalidCommand("--add-cell A2") && // Missing formula
      testInvalidCommand("--filter") && // Incomplete filter
      testInvalidCommand("--filter A ==") // Missing value in filter
  }


  property("commands with valid flags are correctly identified") = {
    testValidCommand("--print-table --md", PrintTable) &&
      testValidCommand("--print-table --csv", PrintTable) &&
      testValidCommand("--export table.md --md", Export) &&
      testValidCommand("--input-file table.csv --separator ,", Import)
  }

}
