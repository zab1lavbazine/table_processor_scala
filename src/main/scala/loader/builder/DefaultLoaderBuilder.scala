package loader.builder

import config.Config
import loader.{CSVFileLoader, Loader}
import models.supportModels.CSVSeparator
import serviceBuilder.Service

class DefaultLoaderBuilder extends BLoaderBuilder [Option[String]]{

  override def create[I, O](config: Config): Option[Service[_, _]] = Some(build(config))

  override def build(config: Config): Loader[Option[String]] = {
    validateConfig(config)

    config.inputFile match {
      case Some(fileName) if fileName.endsWith(".csv") =>
        val separator = CSVSeparator(config.inSeparator)
        new CSVFileLoader(separator)
      case Some(fileName) =>
        throw new IllegalArgumentException(s"Unsupported file type: $fileName")

      case None =>
        throw new IllegalArgumentException("No input file specified in the configuration.")
    }
  }
}
