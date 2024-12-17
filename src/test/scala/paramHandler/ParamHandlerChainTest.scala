package paramHandler

import config.{Config, OutputFormat}
import filters.{EmptyFilter, ValueFilter}
import models.operator.OperatorError
import org.scalatest.funsuite.AnyFunSuite
import paramHandlers.BParameterHandlerChain
import paramHandlers.handlers.{FilterHandler, HeaderHandler, InputFileHandler, InputSeparatorHandler, OutputFileHandler, OutputFormatHandler, OutputSeparatorHandler, RangeHandler, StdoutHandler}

import scala.reflect.runtime.universe.Try

class ParamHandlerChainTest extends AnyFunSuite {


  test("BParameterHandlerChain processes all handlers correctly including new ones") {
    // Arrange
    val inputArgs = List(
      "--input-file", "input.csv",
      "--input-separator", ";",
      "--output-file", "output.md",
      "--output-format", "csv",
      "--output-separator", "|",
      "--header",
      "--range", "A1", "B20",
      "--stdout"
    )

    val initialConfig = Config()

    val handlerChain = new BParameterHandlerChain(
      List(
        new InputFileHandler(),
        new InputSeparatorHandler(),
        new OutputFileHandler(),
        new OutputFormatHandler(),
        new OutputSeparatorHandler(),
        new HeaderHandler(),
        new RangeHandler(),
        new StdoutHandler()
      )
    )

    // Act
    val (finalConfig, remainingArgs) = handlerChain.getHandlers.foldLeft((initialConfig, inputArgs)) {
      case ((currentConfig, args), handler) => handler.handle(args, currentConfig)
    }

    // Assert
    assert(finalConfig.inputFile.contains("input.csv"))        // InputFileHandler
    assert(finalConfig.inSeparator == ";")                    // InputSeparatorHandler
    assert(finalConfig.outputFile.contains("output.md"))      // OutputFileHandler
    assert(finalConfig.outputFormat == OutputFormat.CSV)      // OutputFormatHandler
    assert(finalConfig.outputSeparator == "|")                // OutputSeparatorHandler
    assert(finalConfig.header)                                // HeaderHandler
    assert(finalConfig.range.contains(("A1", "B20")))          // RangeHandler
    assert(finalConfig.stdout)                                // StdoutHandler
    assert(remainingArgs.isEmpty)                             // All arguments processed
  }

  test("BParameterHandlerChain throws exception for invalid output format") {
    // Arrange
    val inputArgs = List("--output-format", "unknown")
    val initialConfig = Config()

    val handlerChain = new BParameterHandlerChain(
      List(new OutputFormatHandler())
    )

    // Act & Assert
    val exception = intercept[IllegalArgumentException] {
      handlerChain.getHandlers.foldLeft((initialConfig, inputArgs)) {
        case ((currentConfig, args), handler) => handler.handle(args, currentConfig)
      }
    }

    assert(exception.getMessage.contains("Unsupported output format"))
  }

  test("InputFileHandler processes --input-file correctly") {
    val handler = new InputFileHandler()
    val args = List("--input-file", "input.csv")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.inputFile.contains("input.csv"))
    assert(remainingArgs.isEmpty)
  }

  test("InputFileHandler handles missing file argument") {
    val handler = new InputFileHandler()
    val args = List("--input-file")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.inputFile.isEmpty)
    assert(remainingArgs == args) // Argument remains unprocessed
  }

  test("InputSeparatorHandler processes --input-separator correctly") {
    val handler = new InputSeparatorHandler()
    val args = List("--input-separator", ";")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.inSeparator == ";")
    assert(remainingArgs.isEmpty)
  }

  test("InputSeparatorHandler handles missing separator argument") {
    val handler = new InputSeparatorHandler()
    val args = List("--input-separator")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.inSeparator == ",") // Default remains unchanged
    assert(remainingArgs == args)
  }

  test("OutputFileHandler processes --output-file correctly") {
    val handler = new OutputFileHandler()
    val args = List("--output-file", "output.md")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.outputFile.contains("output.md"))
    assert(remainingArgs.isEmpty)
  }

  test("OutputFileHandler handles missing file argument") {
    val handler = new OutputFileHandler()
    val args = List("--output-file")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.outputFile.isEmpty)
    assert(remainingArgs == args)
  }

  test("OutputFormatHandler processes --output-format with valid formats") {
    val handler = new OutputFormatHandler()

    val argsMD = List("--output-format", "md")
    val (configMD, _) = handler.handle(argsMD, Config())
    assert(configMD.outputFormat == OutputFormat.MD)

    val argsCSV = List("--output-format", "csv")
    val (configCSV, _) = handler.handle(argsCSV, Config())
    assert(configCSV.outputFormat == OutputFormat.CSV)
  }

  test("OutputFormatHandler throws exception for unsupported format") {
    val handler = new OutputFormatHandler()
    val args = List("--output-format", "invalid")

    val exception = intercept[IllegalArgumentException] {
      handler.handle(args, Config())
    }
    assert(exception.getMessage.contains("Unsupported output format"))
  }

  test("OutputSeparatorHandler processes --output-separator correctly") {
    val handler = new OutputSeparatorHandler()
    val args = List("--output-separator", "|")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.outputSeparator == "|")
    assert(remainingArgs.isEmpty)
  }

  test("RangeHandler processes --range with valid arguments") {
    val handler = new RangeHandler()
    val args = List("--range", "A10", "B20")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.range.contains(("A10", "B20")))
    assert(remainingArgs.isEmpty)
  }

  test("RangeHandler handles missing range arguments") {
    val handler = new RangeHandler()
    val args = List("--range", "10")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.range.isEmpty) // Range remains empty
    assert(remainingArgs == args)
  }

  test("StdoutHandler processes --stdout correctly") {
    val handler = new StdoutHandler()
    val args = List("--stdout")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.stdout)
    assert(remainingArgs.isEmpty)
  }

  test("FilterHandler processes --filter correctly") {
    val handler = new FilterHandler()
    val args = List("--filter", "A", ">", "10")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.filters.filterList.nonEmpty)
    assert(updatedConfig.filters.filterList.head.isInstanceOf[ValueFilter[Double]])
    assert(remainingArgs.isEmpty)
  }

  test("FilterHandler handles invalid filter value") {
    val handler = new FilterHandler()
    val args = List("--filter", "1", ">", "invalid")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.filters.filterList.isEmpty) // No filter added
    assert(remainingArgs == args)         // Arguments remain unchanged
  }

  test("FilterHandler processes --filter-is-empty and --filter-is-not-empty correctly") {
    val handler = new FilterHandler()
    val args = List("--filter-is-empty", "A", "--filter-is-not-empty", "B")
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    println(updatedConfig.toString)
    println(s"Filters ${updatedConfig.filters.filterList}")
    println(s"Size of the filter list ${updatedConfig.filters.filterList.size}")

    assert(updatedConfig.filters.filterList.size == 2)
    assert(updatedConfig.filters.filterList.head.isInstanceOf[EmptyFilter])
    assert(remainingArgs.isEmpty)
  }


  test("OutputFileHandler handles invalid file argument gracefully") {
    val handler = new OutputFileHandler()
    val args = List("--output-file") // Missing value
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.outputFile.isEmpty) // No file should be set
    assert(remainingArgs == args) // Arguments remain unchanged
  }

  test("OutputFormatHandler throws exception for unsupported format 2") {
    val handler = new OutputFormatHandler()
    val args = List("--output-format", "unknown") // Unsupported format
    val config = Config()

    val exception = intercept[IllegalArgumentException] {
      handler.handle(args, config)
    }

    assert(exception.getMessage.contains("Unsupported output format"))
  }

  test("RangeHandler throws exception for invalid range format") {
    val handler = new RangeHandler()
    val args = List("--range", "InvalidRange") // Missing second range value
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.range.isEmpty) // Range remains empty
    assert(remainingArgs == args) // Arguments remain unchanged
  }

  test("FilterHandler throws exception for invalid filter syntax") {
    val handler = new FilterHandler()
    val args = List("--filter", "A", "INVALID_OPERATOR", "10") // Invalid operator
    val config = Config()

    val exception = intercept[OperatorError] {
      handler.handle(args, config)
    }

    assert(exception.getMessage.contains("Unsupported filtering operator: INVALID_OPERATOR"))
  }

  test("FilterHandler ignores invalid filter value") {
    val handler = new FilterHandler()
    val args = List("--filter", "A", ">", "not-a-number") // Invalid value for numeric filter
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.filters.filterList.isEmpty) // No filter added
    assert(remainingArgs == args) // Arguments remain unchanged
  }

  test("StdoutHandler handles additional arguments gracefully") {
    val handler = new StdoutHandler()
    val args = List("--stdout", "extra-argument") // Unexpected argument
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(updatedConfig.stdout) // Stdout should still be enabled
    assert(remainingArgs == List("extra-argument")) // Extra argument remains unprocessed
  }

  test("HeaderHandler ignores invalid syntax") {
    val handler = new HeaderHandler()
    val args = List("--header-invalid") // Invalid argument
    val config = Config()

    val (updatedConfig, remainingArgs) = handler.handle(args, config)

    assert(!updatedConfig.header) // Header should not be enabled
    assert(remainingArgs == args) // Arguments remain unchanged
  }


}
