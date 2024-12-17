package builder

import config.Config
import facade.TableProcessor
import loader.Loader
import org.scalatest.funsuite.AnyFunSuite
import outputHandler.OutputHandler
import printer.Printer
import serviceBuilder.chain.{DefaultSequenceChain, EmptyServiceChain}
import serviceBuilder.{DefaultServiceBuilder, Service}
import stdout.Stdout
import transformer.TableTransformer

class DefaultServiceBuilderTest extends AnyFunSuite {

  // Instantiate Mock Builders
  val loaderBuilder = new MockLoaderBuilder()
  val transformerBuilder = new MockTransformerBuilder()
  val printerBuilder = new MockPrinterBuilder()
  val tableProcessorBuilder = new MockTableProcessorBuilder()
  val stdoutBuilder = new MockStdoutBuilder()
  val outputBuilder = new MockOutputBuilder()

  // Instantiate the builder under test
  val serviceBuilder = new DefaultServiceBuilder(
    loaderBuilder,
    transformerBuilder,
    printerBuilder,
    tableProcessorBuilder,
    stdoutBuilder,
    outputBuilder
  )

  // Positive Tests
  test("build should return a DefaultSequenceChain with all services when config is valid") {
    val config = Some(Config(
      inputFile = Some("input.csv"),
      stdout = true
    ))

    val serviceChain = serviceBuilder.build(config)

    assert(serviceChain.isInstanceOf[DefaultSequenceChain])
    val defaultSequenceChain = serviceChain.asInstanceOf[DefaultSequenceChain]

    assert(defaultSequenceChain.getServices.nonEmpty)
    assert(defaultSequenceChain.getServices.map(_.toString) == List(
      "MockService(Loader)",
      "MockService(Transformer)",
      "MockService(TableProcessor)",
      "MockService(Printer)",
      "MockService(Output)",
      "MockService(Stdout)"
    ))
  }

  test("build should return an EmptyServiceChain when config is None") {
    val serviceChain = serviceBuilder.build(None)

    assert(serviceChain.isInstanceOf[EmptyServiceChain])
  }

  test("build should exclude services that are not created") {
    val config = Some(Config(
      inputFile = None, // Loader won't be created
      stdout = false    // Stdout won't be created
    ))

    val serviceChain = serviceBuilder.build(config)

    assert(serviceChain.isInstanceOf[DefaultSequenceChain])
    val defaultSequenceChain = serviceChain.asInstanceOf[DefaultSequenceChain]

    assert(defaultSequenceChain.getServices.map(_.toString) == List(
      "MockService(Transformer)",
      "MockService(TableProcessor)",
      "MockService(Printer)",
      "MockService(Output)"
    ))
  }

  // Negative Tests
  test("build should handle invalid configurations gracefully") {
    val config = Some(Config(inputFile = None))

    val serviceChain = serviceBuilder.build(config)

    assert(serviceChain.isInstanceOf[DefaultSequenceChain])
    val defaultSequenceChain = serviceChain.asInstanceOf[DefaultSequenceChain]

    // Only the services that do not depend on inputFile are included
    assert(defaultSequenceChain.getServices.map(_.toString) == List(
      "MockService(Transformer)",
      "MockService(TableProcessor)",
      "MockService(Printer)",
      "MockService(Output)"
    ))
  }

  test("build should throw an exception if a builder fails") {
    val faultyLoaderBuilder = new MockLoaderBuilder {
      override def create[I, O](config: Config): Option[Service[_, _]] =
        throw new RuntimeException("LoaderBuilder failed")
    }

    val serviceBuilderWithFault = new DefaultServiceBuilder(
      faultyLoaderBuilder,
      transformerBuilder,
      printerBuilder,
      tableProcessorBuilder,
      stdoutBuilder,
      outputBuilder
    )

    val config = Some(Config(inputFile = Some("input.csv")))

    val exception = intercept[RuntimeException] {
      serviceBuilderWithFault.build(config)
    }

    assert(exception.getMessage.contains("LoaderBuilder failed"))
  }
}



class MockLoaderBuilder extends loader.builder.LoaderBuilder[Option[String], List[List[String]]] {
  override def create[I, O](config: Config): Option[Service[_, _]] =
    if (config.inputFile.isDefined) Some(new MockService("Loader")) else None

  override def build(config: Config): Loader[Option[String], List[List[String]]] = ???

  override def validateConfig(config: Config): Unit = ???
}

class MockTransformerBuilder extends transformer.builder.TransformerBuilder[Unit] {
  override def create[I, O](config: Config): Option[Service[_, _]] =
    Some(new MockService("Transformer"))

  override def build(config: Config): TableTransformer[Unit] = ???

  override def validateConfig(config: Config): Unit = ???
}

class MockPrinterBuilder extends printer.builder.PrinterBuilder[Unit] {
  override def create[I, O](config: Config): Option[Service[_, _]] =
    Some(new MockService("Printer"))

  override def build(config: Config): Printer[Unit] = ???

  override def validateConfig(config: Config): Unit = ???
}

class MockTableProcessorBuilder extends facade.builder.TableProcessorBuilder[Unit] {
  override def create[I, O](config: Config): Option[Service[_, _]] =
    Some(new MockService("TableProcessor"))

  override def build(): TableProcessor[Unit] = ???

  override def validateConfig(config: Config): Unit = ???
}

class MockStdoutBuilder extends stdout.builder.StdoutBuilder[Unit] {
  override def create[I, O](config: Config): Option[Service[_, _]] =
    if (config.stdout) Some(new MockService("Stdout")) else None

  override def build(): Stdout[Unit] = ???

  override def validateConfig(config: Config): Unit = ???
}

class MockOutputBuilder extends outputHandler.builder.OutputBuilder[Unit, Unit] {
  override def create[I, O](config: Config): Option[Service[_, _]] =
    Some(new MockService("Output"))

  override def build(config: Config): OutputHandler[Unit, Unit] = ???

  override def validateConfig(config: Config): Unit = ???
}

class MockService(name: String) extends Service[Unit, Unit] {
  override def toString: String = s"MockService($name)"

  override def execute(input: Unit): Unit = ???
}
