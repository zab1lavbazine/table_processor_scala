package paramHandlers.handlers

import config.Config
import config.visitor.ConfigVisitor

abstract class BParameterHandler[T](val optionName: String, val description: String) extends ParameterHandler {

  protected def parseOption(args:List[String], config: Config, updateConfig: T => Config ): (Config, List[String]) = {
    args match {
      case `optionName` :: value :: tail =>
        (updateConfig(convertValue(value)), tail) // Update config with parsed value
      case _ =>
        (config, args) // No match, return the original config and args
    }
  }

  protected def parseFlag(args: List[String], config: Config, updateConfig: Boolean => Config): (Config, List[String]) = {
    args match {
      case `optionName` :: tail =>
        (updateConfig(true), tail) // Update config to indicate the flag is set
      case _ =>
        (config, args) // No match, return the original config and args
    }
  }


  protected def convertValue(value: String): T

  override def accept(visitor: ConfigVisitor): Unit = visitor.visit(this, optionName, description)

}
