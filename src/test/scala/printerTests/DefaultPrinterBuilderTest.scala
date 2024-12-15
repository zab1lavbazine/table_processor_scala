package printerTests

import config.{Config, OutputFormat}
import config.OutputFormat.OutputFormat
import models.supportModels.CSVSeparator
import org.scalatest.funsuite.AnyFunSuite
import printer.{CSVPrinter, MarkdownPrinter}
import printer.builder.DefaultPrinterBuilder

class DefaultPrinterBuilderTest extends AnyFunSuite {
  // Helper method to create a Config object
  def mockConfig(outputFormat: OutputFormat, separator: Option[String] = None): Config = {
    new Config(
      outputFormat = outputFormat,
      outputSeparator = separator.getOrElse(",")
    )
  }

  test("build should return CSVPrinter for OutputFormat.CSV") {
    val builder = new DefaultPrinterBuilder
    val config = mockConfig(OutputFormat.CSV, Some(";"))

    val printer = builder.build(config)

    assert(printer.isInstanceOf[CSVPrinter])
  }

  test("build should return MarkdownPrinter for OutputFormat.MD") {
    val builder = new DefaultPrinterBuilder
    val config = mockConfig(OutputFormat.MD)

    val printer = builder.build(config)

    assert(printer.isInstanceOf[MarkdownPrinter])
  }

  test("build should throw IllegalArgumentException for unsupported OutputFormat") {
    val builder = new DefaultPrinterBuilder
    val config = mockConfig(OutputFormat.Unknown)

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }
    assert(exception.getMessage.contains("Unsupported output format"))
  }

  test("create should return Some(Printer) for valid config") {
    val builder = new DefaultPrinterBuilder
    val config = mockConfig(OutputFormat.CSV)

    val service = builder.create(config)

    assert(service.isDefined)
    assert(service.get.isInstanceOf[CSVPrinter])
  }

}
