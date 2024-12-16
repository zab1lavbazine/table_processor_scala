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
        checkCSVSeparator(config.inSeparator)
        val separator = CSVSeparator(config.inSeparator)
        new CSVFileLoader(separator)
      case Some(fileName) =>
        throw new IllegalArgumentException(s"Unsupported file type: $fileName")

      case None =>
        throw new IllegalArgumentException("No input file specified in the configuration.")
    }
  }


  private def checkCSVSeparator(separator: String): Unit = {
    if (separator.isEmpty) {
      throw new IllegalArgumentException("CSV separator cannot be empty.")
    }

    if (separator.length > 1 && separator != "\t") {
      throw new IllegalArgumentException(s"CSV separator must be a single character or tab, but got: '$separator'")
    }

    // Optionally, restrict allowed separators
    val allowedSeparators = Set(',', ';', '|')
    if (!allowedSeparators.contains(separator.head)) {
      throw new IllegalArgumentException(s"Invalid CSV separator: '$separator'. Allowed separators are: ${allowedSeparators.mkString(", ")}")
    }
  }

}
