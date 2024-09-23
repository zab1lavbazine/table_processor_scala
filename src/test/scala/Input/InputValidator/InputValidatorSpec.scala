package Input.InputValidator

import TableManager.{AddCellCommand, CreateTable, FilterWithOperatorCommand, InputValidator, PrintTable, RemoveCell}
import org.scalacheck.Properties

case object InputValidatorSpec extends Properties("InputValidator") {


  property("determine command with input") = {
    val input = "--print-table"
    val commandType = InputValidator.determineCommand(input)
    commandType.get._1.name == PrintTable.name
    val input1 = "--print-table --md"
    val commandType1 = InputValidator.determineCommand(input1)
    commandType1.get._1.name == PrintTable.name
    val input2 = "--create-table 3 3"
    val commandType2 = InputValidator.determineCommand(input2)
    commandType2.get._1.name == CreateTable.name
    val input3 = "--remove-cell A2"
    val commandType3 = InputValidator.determineCommand(input3)
    commandType3.get._1.name == RemoveCell.name
    val input4 = "--add-cell A2 = 3"
    val commandType4 = InputValidator.determineCommand(input4)
    commandType4.get._1.name == AddCellCommand.name
    val input5 = "--filter A == 3"
    val commandType5 = InputValidator.determineCommand(input5)
    commandType5.get._1.name == FilterWithOperatorCommand.name
  }


  property("get invalid input") = {
    val input = "create-table"
    val commandType = InputValidator.determineCommand(input)
    commandType.isEmpty
    val input1 = "add cell"
    val commandType1 = InputValidator.determineCommand(input1)
    commandType1.isEmpty
    val input2 = "--create table 2"
    val commandType2 = InputValidator.determineCommand(input2)
    commandType2.isEmpty
  }
}
