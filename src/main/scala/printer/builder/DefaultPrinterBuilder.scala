package printer.builder
import config.{Config, OutputFormat}
import models.cell.Cell
import models.supportModels.CSVSeparator
import printer.{CSVPrinter, MarkdownPrinter, Printer}
import serviceBuilder.Service

class DefaultPrinterBuilder extends BPrinterBuilder[Cell]{

  override def build(config: Config): Printer[Cell] = {
    validateConfig(config)
    config.outputFormat match {
      case OutputFormat.CSV =>
        val separator = CSVSeparator(config.outputSeparator)
        new CSVPrinter(separator, config.header)

      case OutputFormat.MD =>
        new MarkdownPrinter(config.header)

      case _ =>
        throw new IllegalArgumentException(s"Unsupported output format: ${config.outputFormat}")
    }
  }

  override def create[I, O](config: Config): Option[Service[_, _]] = {
    Some(build(config))
  }

}
