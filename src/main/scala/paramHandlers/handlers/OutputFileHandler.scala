package paramHandlers.handlers
import config.Config

class OutputFileHandler extends BParameterHandler [String](
  optionName = "--output-file",
  description = "--output-file [FILE]. Specifies the output file (optional, default stdout in terminal)"
){


  override protected def convertValue(value: String): String = value

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    parseOption(args, config, filename => config.copy(outputFile = Some(filename)))
  }
}


