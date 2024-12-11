package paramHandlers.handlers
import config.Config

class InputFileHandler extends BParameterHandler[String](
                optionName = "--input-file",
                description = "Specifies the input file in CSV format to import the table."
) {


  override protected def convertValue(value: String): String = value

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    parseOption(args, config, value => config.copy(inputFile = Some(value)))
  }
}
