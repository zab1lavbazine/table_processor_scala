package paramHandlers.handlers
import config.Config

class HeaderHandler extends BParameterHandler[Boolean] (
    optionName = "--header",
  description = "Printing of headers (optional, default is false)."
){

  override protected def convertValue(value: String): Boolean = true

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    parseFlag(args, config, headers => config.copy(header = headers))
  }
}
