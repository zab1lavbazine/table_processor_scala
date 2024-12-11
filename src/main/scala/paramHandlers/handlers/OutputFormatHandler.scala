package paramHandlers.handlers

import config.{Config, OutputFormat}
import config.OutputFormat.OutputFormat

class OutputFormatHandler extends BParameterHandler [String](
  optionName = "--output-format",
  description = "--output-format [String]. Specifies the output format (csv or md).(optional, default md)"
){

  override protected def convertValue(value: String): String = value

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    parseOption(args, config, format => config.copy(outputFormat = convertToFormat(format)))
  }

  private def convertToFormat(format: String): OutputFormat = {
    format.toLowerCase match {
      case "md"  => OutputFormat.MD
      case "csv" => OutputFormat.CSV
      case _     => throw new IllegalArgumentException(s"Unsupported output format: $format")
    }
  }
}
