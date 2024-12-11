package reader.builder

import config.Config
import models.cell.Cell
import models.supportModels.CSVSeparator
import reader.{CSVReader, Reader}
import serviceBuilder.Service



class DefaultReaderBuilder extends BReaderBuilder [Cell] {

  override def create[I, O](config: Config): Option[Service[_,_]] = {
    Some(build(config)) // build reader service for the service chain
  }

  override def build(config: Config): Reader[Cell] = {
    validateConfig(config)

    config.inputFile match {
      case Some(fileName) if fileName.endsWith(".csv") =>
        val separator = CSVSeparator(config.inSeparator)
        new CSVReader(separator)
      case Some(fileName) =>
        throw new IllegalArgumentException(s"Unsupported file type: $fileName")

      case None =>
        throw new IllegalArgumentException("No input file specified in the configuration.")
    }
  }
}
