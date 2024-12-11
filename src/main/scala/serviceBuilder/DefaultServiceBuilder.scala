package serviceBuilder

import config.Config
import facade.builder.{DefaultTableProcessorBuilder, TableProcessorBuilder}
import models.cell.Cell
import models.table.Table
import printer.builder.{DefaultPrinterBuilder, PrinterBuilder}
import reader.builder.{DefaultReaderBuilder, ReaderBuilder}
import serviceBuilder.chain.{DefaultSequenceChain, ServiceChain}

class DefaultServiceBuilder(
                             readerBuilder: DefaultReaderBuilder,
                             printerBuilder: DefaultPrinterBuilder,
                             tableProcessorBuilder: DefaultTableProcessorBuilder
                           ) extends BServiceBuilder {
  override def build(config: Config): ServiceChain = {
    val services = List.newBuilder[Service[_, _]]

    // Add the reader service
    readerBuilder.create(config).foreach(services += _)
//
//    // Add the table processor service
//    tableProcessorBuilder.create(config).foreach(services += _)
//
//    // Add the printer service
//    printerBuilder.create(config).foreach(services += _)

    // Return the constructed service chain
    new DefaultSequenceChain(config, services.result())
  }
}
