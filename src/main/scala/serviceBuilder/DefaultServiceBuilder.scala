package serviceBuilder

import config.Config
import facade.builder.{DefaultTableProcessorBuilder, TableProcessorBuilder}
import outputHandler.builder.OutputBuilder
import printer.builder.{DefaultPrinterBuilder, PrinterBuilder}
import reader.builder.{DefaultReaderBuilder, ReaderBuilder}
import serviceBuilder.chain.{DefaultSequenceChain, EmptyServiceChain, ServiceChain}
import stdout.builder.{DefaultStdoutBuilder, StdoutBuilder}

class DefaultServiceBuilder[
  R <: ReaderBuilder[_],
  P <: PrinterBuilder[_],
  T <: TableProcessorBuilder[_],
  S <: StdoutBuilder[_],
  O <: OutputBuilder[_, _]
](
                             readerBuilder: R,
                             printerBuilder: P,
                             tableProcessorBuilder: T,
                             stdoutBuilder: S,
                             outputBuilder: O
                           ) extends BServiceBuilder {
  override def build(config: Option[Config]): ServiceChain = {
    if (config.isEmpty) return new EmptyServiceChain
    val services = List.newBuilder[Service[_, _]]
    val locConfig = config.get

    // Add the reader service
    readerBuilder.create(locConfig).foreach(services += _)

    // Add the table processor service
    tableProcessorBuilder.create(locConfig).foreach(services += _)

    // Add the printer service
    printerBuilder.create(locConfig).foreach(services += _)

    // Add output file service
    outputBuilder.create(locConfig).foreach(services += _)

    stdoutBuilder.create(locConfig).foreach(services += _)

    // Return the constructed service chain
    new DefaultSequenceChain(locConfig, services.result())
  }
}
