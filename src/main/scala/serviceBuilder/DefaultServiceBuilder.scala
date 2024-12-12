package serviceBuilder

import config.Config
import facade.builder.{DefaultTableProcessorBuilder, TableProcessorBuilder}
import outputHandler.builder.OutputBuilder
import printer.builder.{DefaultPrinterBuilder, PrinterBuilder}
import reader.builder.{DefaultReaderBuilder, ReaderBuilder}
import serviceBuilder.chain.{DefaultSequenceChain, ServiceChain}
import stdout.builder.{DefaultStdoutBuilder, StdoutBuilder}

class DefaultServiceBuilder[
  R <: ReaderBuilder[_],
  P <: PrinterBuilder[_],
  T <: TableProcessorBuilder[_],
  S <: StdoutBuilder[_],
  O <: OutputBuilder
](
                             readerBuilder: R,
                             printerBuilder: P,
                             tableProcessorBuilder: T,
                             stdoutBuilder: S,
                             outputBuilder: O
                           ) extends BServiceBuilder {
  override def build(config: Config): ServiceChain = {
    val services = List.newBuilder[Service[_, _]]

    // Add the reader service
    readerBuilder.create(config).foreach(services += _)

    // Add the table processor service
    tableProcessorBuilder.create(config).foreach(services += _)

    // Add the printer service
    printerBuilder.create(config).foreach(services += _)

    // Add output file service
    outputBuilder.create(config).foreach(services += _)

    stdoutBuilder.create(config).foreach(services += _)

    // Return the constructed service chain
    new DefaultSequenceChain(config, services.result())
  }
}
