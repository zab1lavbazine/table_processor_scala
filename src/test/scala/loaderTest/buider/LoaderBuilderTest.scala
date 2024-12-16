package loaderTest.builder

import config.Config
import loader.CSVFileLoader
import loader.builder.DefaultLoaderBuilder
import org.scalatest.funsuite.AnyFunSuite

class LoaderBuilderTest extends AnyFunSuite {

  val builder = new DefaultLoaderBuilder()

  // Positive Tests

  test("build should return a CSVFileLoader for a valid CSV file configuration") {
    val config = Config(inputFile = Some("test.csv"))
    val loader = builder.build(config)

    assert(loader.isInstanceOf[CSVFileLoader])
  }

  test("create should return a Service containing a CSVFileLoader for a valid CSV file configuration") {
    val config = Config(inputFile = Some("test.csv"))
    val service = builder.create(config)

    assert(service.isDefined)
    assert(service.get.isInstanceOf[CSVFileLoader])
  }

  // Negative Tests

  test("build should throw an exception for unsupported file types") {
    val config = Config(inputFile = Some("test.txt"))

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }

    assert(exception.getMessage.contains("Unsupported file type"))
  }

  test("build should throw an exception when no input file is specified") {
    val config = Config(inputFile = None)

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }

    assert(exception.getMessage.contains("Input file is required for the configuration."))
  }

  test("build should throw an exception for missing separator in the configuration") {
    val config = Config(inputFile = Some("test.csv"), inSeparator = "")

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }

    assert(exception.getMessage.contains("CSV separator cannot be empty."))
  }
}
