package paramHandlers.handlers
import config.Config

class OutputSeparatorHandler extends BParameterHandler [String](
  optionName = "--output-separator",
  description = "--output-separator [String]. Specifies output separator for csv format(optional, default ',')"
){

  override protected def convertValue(value: String): String = value

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    parseOption(args, config, separator => config.copy(outputSeparator = separator))
  }
}
