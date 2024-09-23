package Input.InputManager

import TableManager.{InputManager, PrintTable}
import org.scalacheck.Properties

case object InputManagerSpec extends Properties("InputManager") {

  //  property("get valid command") = {
  //    val inputManager = new InputManager()
  //    val input = "--print-table"
  //    val commandType = inputManager.readInput()
  //    commandType.get._1.name == PrintTable.name
  //  }

}
