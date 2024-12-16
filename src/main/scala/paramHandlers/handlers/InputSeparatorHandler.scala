package paramHandlers.handlers
import config.Config

class InputSeparatorHandler extends BParameterHandler [String](
  optionName = "--input-separator",
  description = "--input-separator [String]. Specifies the input separator (optional, default ',')"
) {

  override protected def convertValue(value: String): String = value

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    parseOption(args, config, separator => config.copy(inSeparator = separator))
  }
}
