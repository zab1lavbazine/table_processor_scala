package transformerTests.builder

import config.Config
import org.scalatest.funsuite.AnyFunSuite
import transformer.DefaultTableTransformer
import transformer.builder.DefaultTransformerBuilder

class TransformerBuilderTest extends AnyFunSuite {

  val builder = new DefaultTransformerBuilder()

  // Positive Tests

  test("build should return a DefaultTableTransformer for a valid CSV file configuration") {
    val config = Config(inputFile = Some("data.csv"))

    val transformer = builder.build(config)

    assert(transformer.isInstanceOf[DefaultTableTransformer])
  }

  test("create should return a Service containing a DefaultTableTransformer for a valid CSV file configuration") {
    val config = Config(inputFile = Some("data.csv"))

    val service = builder.create(config)

    assert(service.isDefined)
    assert(service.get.isInstanceOf[DefaultTableTransformer])
  }


  test("build should throw an exception when no input file is specified") {
    val config = Config(inputFile = None)

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }

    assert(exception.getMessage.contains("Input file is required for the configuration."))
  }


  test("build should throw an exception for unsupported file types") {
    val config = Config(inputFile = Some("data.txt"))

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }

    assert(exception.getMessage.contains("Unsupported file type"))
  }



  test("build should throw an exception when the input file has no extension") {
    val config = Config(inputFile = Some("data"))

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }

    assert(exception.getMessage.contains("Unsupported file type"))
  }

  test("create should throw an exception when input file is empty") {
    val config = Config(inputFile = Some(""))

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }

    assert(exception.getMessage.contains("Input file is required for the configuration."))
  }


  test("build should throw an exception for a file with unsupported characters in the name") {
    val config = Config(inputFile = Some("data@!.csv"))

    val exception = intercept[IllegalArgumentException] {
      builder.build(config)
    }

    assert(exception.getMessage.contains("Input file name contains unsupported characters: data@!.csv"))
  }

  test("create should return None when config has invalid settings") {
    val config = Config(inputFile = None) // Invalid configuration

    val exception = intercept[IllegalArgumentException] {
      builder.create(config)
    }

    assert(exception.getMessage.contains("Input file is required for the configuration."))
  }

}
