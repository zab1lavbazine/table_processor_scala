package transformer.builder

import config.Config
import models.cell.Cell
import transformer.{ DefaultTableTransformer, TableTransformer}
import serviceBuilder.Service



class DefaultTransformerBuilder extends BTransformerBuilder [Cell] {

  override def create[I, O](config: Config): Option[Service[_,_]] = {
    Some(build(config)) // build reader service for the service chain
  }

  override def build(config: Config): TableTransformer[Cell] = {
    validateConfig(config)

    config.inputFile match {
      case Some(fileName) if fileName.endsWith(".csv") =>
        new DefaultTableTransformer
      case Some(fileName) =>
        throw new IllegalArgumentException(s"Unsupported file type: $fileName")

      case None =>
        throw new IllegalArgumentException("No input file specified in the configuration.")
    }
  }
}
