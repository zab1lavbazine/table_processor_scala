package transformer.builder

import config.Config

abstract class BTransformerBuilder[T] extends TransformerBuilder[T] {

  private val invalidFileNamePattern = """[<>:"/\\|?*@!]""".r


  override def validateConfig(config: Config): Unit = {
    if (config.inputFile.isEmpty || config.inputFile.get.isBlank) {
      throw new IllegalArgumentException("Input file is required for the configuration.")
    }

    val fileName = config.inputFile.get

    if (invalidFileNamePattern.findFirstIn(fileName).isDefined) {
      throw new IllegalArgumentException(
        s"Input file name contains unsupported characters: $fileName"
      )
    }
  }

}
